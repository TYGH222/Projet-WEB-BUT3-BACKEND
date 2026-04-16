package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.entities.Service;
import fr.iutparis.solidaire_api.entities.ServiceEmbedding;
import fr.iutparis.solidaire_api.repository.ServiceRepository;
import fr.iutparis.solidaire_api.repository.ServiceEmbeddingRepository;
import fr.iutparis.solidaire_api.repository.PgvectorEmbeddingDao;
import jakarta.annotation.PostConstruct;
import java.util.*;
import java.text.Normalizer;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@org.springframework.stereotype.Service
public class SemanticSearchService {
    
    private static final Logger logger = LoggerFactory.getLogger(SemanticSearchService.class);
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Europe/Paris");
    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("H:mm");

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private ServiceRepository serviceRepository;
    
    @Autowired
    private ServiceEmbeddingRepository serviceEmbeddingRepository;
    
    @Autowired(required = false)
    private PgvectorEmbeddingDao pgvectorDao;

    // Cache: Service ID -> Embedding Vector
    private final Map<Long, float[]> serviceEmbeddings = new ConcurrentHashMap<>();

    public int getIndexedCount() {
        return serviceEmbeddings.size();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void indexAllServices() {
        logger.info("Starting indexing of services for AI search...");
        try {
            if (pgvectorDao != null && pgvectorDao.isEnabled()) {
                pgvectorDao.init();
                Map<Long, float[]> pgLoaded = pgvectorDao.loadAll();
                serviceEmbeddings.putAll(pgLoaded);
            }
            List<ServiceEmbedding> existing = serviceEmbeddingRepository.findAll();
            for (ServiceEmbedding rec : existing) {
                float[] vec = parseVector(rec.getVector());
                if (vec != null) {
                    serviceEmbeddings.put(rec.getServiceId(), vec);
                }
            }
            List<Service> services = serviceRepository.findAll();
            for (Service service : services) {
                if (!serviceEmbeddings.containsKey(service.getId())) {
                    indexService(service);
                }
            }
            logger.info("Indexed {} services successfully.", serviceEmbeddings.size());
        } catch (Exception e) {
            logger.error("Error during initial indexing", e);
        }
    }

    public void indexService(Service service) {
        try {
            String textToIndex = buildSearchText(service);
            logger.info("Indexing Service ID: {}, Text: '{}'", service.getId(), textToIndex);
            float[] vector = embeddingService.embed(textToIndex);
            serviceEmbeddings.put(service.getId(), vector);
            String serialized = serializeVector(vector);
            ServiceEmbedding rec = serviceEmbeddingRepository.findByServiceId(service.getId()).orElseGet(ServiceEmbedding::new);
            rec.setServiceId(service.getId());
            rec.setVector(serialized);
            rec.setUpdatedAt(Instant.now());
            serviceEmbeddingRepository.save(rec);
            if (pgvectorDao != null && pgvectorDao.isEnabled()) {
                pgvectorDao.saveEmbedding(service.getId(), vector);
            }
        } catch (Exception e) {
            logger.error("Failed to index service: {}", service.getId(), e);
        }
    }

    private String buildSearchText(Service service) {
        StringBuilder sb = new StringBuilder();
        // Title (High importance)
        if (service.getTitle() != null) sb.append(service.getTitle()).append(" ");
        
        // Description (High importance)
        if (service.getDescription() != null) sb.append(service.getDescription()).append(" ");

        // Category (High importance)
        if (service.getCategory() != null && service.getCategory().getName() != null) {
            sb.append(service.getCategory().getName()).append(" ");
        }
        
        // Association Name (Medium importance)
        if (service.getAssociation() != null && service.getAssociation().getName() != null) {
             sb.append(service.getAssociation().getName()).append(" ");
        }

        // Address (Context)
        if (service.getAddress() != null) sb.append(service.getAddress());
        
        return sb.toString().trim();
    }

    public List<Service> search(String query, Double lat, Double lon, int limit) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }

        try {
            boolean availabilityIntent = hasAvailabilityIntent(query);
            LocalTime now = LocalTime.now(DEFAULT_ZONE);
            if (serviceEmbeddings.isEmpty()) {
                Optional<String> intentCategoryEarly = detectCategoryIntent(query);
                List<Service> all = serviceRepository.findAll();
                if (intentCategoryEarly.isPresent()) {
                    String intentNorm = normalize(intentCategoryEarly.get());
                    all = all.stream()
                        .filter(s -> s.getCategory() != null && s.getCategory().getName() != null)
                        .filter(s -> {
                            String catNorm = normalize(s.getCategory().getName());
                            return catNorm.contains(intentNorm);
                        })
                        .collect(Collectors.toList());
                }
                if (availabilityIntent) {
                    all =
                        all.stream()
                            .filter(s -> isServiceOpenNow(s, now))
                            .collect(Collectors.toList());
                }
                if (lat != null && lon != null) {
                    all.sort(Comparator.comparingDouble(s -> {
                        if (s.getLatitude() == null || s.getLongitude() == null) return Double.POSITIVE_INFINITY;
                        return calculateDistance(lat, lon, s.getLatitude().doubleValue(), s.getLongitude().doubleValue());
                    }));
                }
                return all.stream().limit(limit).collect(Collectors.toList());
            }
            Optional<String> intentCategory = detectCategoryIntent(query);
            if (intentCategory.isPresent()) {
                String intentNorm = normalize(intentCategory.get());
                List<Service> all = serviceRepository.findAll();
                List<Service> filtered = all.stream()
                    .filter(s -> s.getCategory() != null && s.getCategory().getName() != null)
                    .filter(s -> {
                        String catNorm = normalize(s.getCategory().getName());
                        return catNorm.contains(intentNorm);
                    })
                    .collect(Collectors.toList());
                if (availabilityIntent) {
                    filtered =
                        filtered.stream()
                            .filter(s -> isServiceOpenNow(s, now))
                            .collect(Collectors.toList());
                }
                if (lat != null && lon != null) {
                    filtered.sort(Comparator.comparingDouble(s -> {
                        if (s.getLatitude() == null || s.getLongitude() == null) return Double.POSITIVE_INFINITY;
                        return calculateDistance(lat, lon, s.getLatitude().doubleValue(), s.getLongitude().doubleValue());
                    }));
                }
                return filtered.stream().limit(limit).collect(Collectors.toList());
            }
            float[] queryVector = null;
            try {
                queryVector = embeddingService.embed(query);
            } catch (Exception ex) {
                logger.warn("Embedding unavailable, falling back to category+distance search for query: {}", query, ex);
            }
            
            if (queryVector == null) {
                List<Service> fallback = serviceRepository.findAll();
                Optional<String> intentCategoryFb = detectCategoryIntent(query);
                if (intentCategoryFb.isPresent()) {
                    String intentNorm = normalize(intentCategoryFb.get());
                    fallback = fallback.stream()
                        .filter(s -> s.getCategory() != null && s.getCategory().getName() != null)
                        .filter(s -> {
                            String catNorm = normalize(s.getCategory().getName());
                            String textNorm = normalize(buildSearchText(s));
                            return catNorm.contains(intentNorm) || textNorm.contains(intentNorm);
                        })
                        .collect(Collectors.toList());
                }
                if (availabilityIntent) {
                    fallback =
                        fallback.stream()
                            .filter(s -> isServiceOpenNow(s, now))
                            .collect(Collectors.toList());
                }
                if (lat != null && lon != null) {
                    fallback.sort(Comparator.comparingDouble(s -> {
                        if (s.getLatitude() == null || s.getLongitude() == null) return Double.POSITIVE_INFINITY;
                        return calculateDistance(lat, lon, s.getLatitude().doubleValue(), s.getLongitude().doubleValue());
                    }));
                }
                return fallback.stream().limit(limit).collect(Collectors.toList());
            }
            
            List<Long> seedIds = null;
            if (pgvectorDao != null && pgvectorDao.isEnabled()) {
                seedIds = pgvectorDao.searchByEmbedding(queryVector, Math.max(limit * 5, 50));
            }
            
            // Calculate hybrid scores
            Map<Long, Double> scores = new HashMap<>();
            Map<Long, Boolean> openNowMap = new HashMap<>();
            Collection<Map.Entry<Long, float[]>> entries = serviceEmbeddings.entrySet();
            if (seedIds != null && !seedIds.isEmpty()) {
                final java.util.Set<Long> seedSet = new java.util.HashSet<>(seedIds);
                entries = serviceEmbeddings.entrySet().stream().filter(e -> seedSet.contains(e.getKey())).toList();
            }
            for (Map.Entry<Long, float[]> entry : entries) {
                Long serviceId = entry.getKey();
                float[] serviceVector = entry.getValue();
                
                // 1. Semantic Score (0.0 to 1.0)
                double semanticScore = Math.max(0.0, cosineSimilarity(queryVector, serviceVector));
                
                // 2. Distance Score (if lat/lon provided)
                double distanceScore = 0.0;
                Service service = serviceRepository.findById(serviceId).orElse(null);
                if (intentCategory.isPresent()) {
                    if (service == null || service.getCategory() == null || service.getCategory().getName() == null) {
                        continue;
                    }
                    String catNorm = normalize(service.getCategory().getName());
                    String intentNorm = normalize(intentCategory.get());
                    if (!catNorm.contains(intentNorm)) {
                        continue;
                    }
                }
                if (service != null && lat != null && lon != null && service.getLatitude() != null && service.getLongitude() != null) {
                    double distanceKm = calculateDistance(lat, lon, service.getLatitude().doubleValue(), service.getLongitude().doubleValue());
                    // Decay function: 1 / (1 + distance/10) -> 10km away = 0.5 score
                    distanceScore = 1.0 / (1.0 + (distanceKm / 10.0)); 
                }
                
                boolean openNow = isServiceOpenNow(service, now);
                double availabilityScore = openNow ? 1.0 : 0.0;
                if (availabilityIntent && !openNow) {
                    continue;
                }

                // Weighted Combination
                // If geo provided: Semantic(0.6) + Distance(0.3) + Availability(0.1)
                // If no geo: Semantic(0.9) + Availability(0.1)
                double finalScore;
                if (lat != null && lon != null) {
                    finalScore = (semanticScore * 0.6) + (distanceScore * 0.3) + (availabilityScore * 0.1);
                } else {
                    finalScore = (semanticScore * 0.9) + (availabilityScore * 0.1);
                }
                
                // Apply a minimal relevance threshold to filter clearly unrelated results
                // When geo present, accept slightly broader matches; otherwise be stricter.
                double minThreshold = (lat != null && lon != null) ? 0.05 : 0.20;
                if (finalScore < minThreshold) {
                    continue;
                }

                scores.put(serviceId, finalScore);
                openNowMap.put(serviceId, openNow);
                
                logger.info("Query: '{}', Service ID: {}, Semantic: {}, Final: {}", query, serviceId, semanticScore, finalScore);
            }

            List<Long> candidateIds = new ArrayList<>(scores.keySet());
            if (candidateIds.isEmpty()) {
                List<Service> fallback = serviceRepository.findAll();
                if (intentCategory.isPresent()) {
                    String intentNorm = normalize(intentCategory.get());
                    fallback = fallback.stream()
                        .filter(s -> s.getCategory() != null && s.getCategory().getName() != null)
                        .filter(s -> {
                            String catNorm = normalize(s.getCategory().getName());
                            return catNorm.contains(intentNorm);
                        })
                        .collect(Collectors.toList());
                }
                if (availabilityIntent) {
                    fallback =
                        fallback.stream()
                            .filter(s -> isServiceOpenNow(s, now))
                            .collect(Collectors.toList());
                }
                if (lat != null && lon != null) {
                    fallback.sort(Comparator.comparingDouble(s -> {
                        if (s.getLatitude() == null || s.getLongitude() == null) return Double.POSITIVE_INFINITY;
                        return calculateDistance(lat, lon, s.getLatitude().doubleValue(), s.getLongitude().doubleValue());
                    }));
                }
                return fallback.stream().limit(limit).collect(Collectors.toList());
            }
            List<Service> candidates = serviceRepository.findAllById(candidateIds);
            if (lat != null && lon != null) {
                candidates.sort((a, b) -> {
                    boolean ao = openNowMap.getOrDefault(a.getId(), false);
                    boolean bo = openNowMap.getOrDefault(b.getId(), false);
                    if (ao != bo) return bo ? 1 : -1;
                    double ad = (a.getLatitude() == null || a.getLongitude() == null)
                        ? Double.POSITIVE_INFINITY
                        : calculateDistance(lat, lon, a.getLatitude().doubleValue(), a.getLongitude().doubleValue());
                    double bd = (b.getLatitude() == null || b.getLongitude() == null)
                        ? Double.POSITIVE_INFINITY
                        : calculateDistance(lat, lon, b.getLatitude().doubleValue(), b.getLongitude().doubleValue());
                    return Double.compare(ad, bd);
                });
            } else {
                Map<Long, Double> sc = scores;
                candidates.sort((a, b) -> {
                    boolean ao = openNowMap.getOrDefault(a.getId(), false);
                    boolean bo = openNowMap.getOrDefault(b.getId(), false);
                    if (ao != bo) return bo ? 1 : -1;
                    double sa = sc.getOrDefault(a.getId(), 0.0);
                    double sb = sc.getOrDefault(b.getId(), 0.0);
                    return Double.compare(sb, sa);
                });
            }
            List<Service> limited = candidates.stream().limit(limit).collect(Collectors.toList());
            
            return limited;
        } catch (Exception e) {
            logger.error("Error during hybrid search for query: {}", query, e);
            return Collections.emptyList();
        }
    }

    public List<Service> search(String query, int limit) {
        return search(query, null, null, limit);
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            return 0.0;
        }
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private String normalize(String s) {
        if (s == null) return "";
        String lower = s.toLowerCase(Locale.ROOT);
        String norm = Normalizer.normalize(lower, Normalizer.Form.NFD);
        return norm.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    private boolean hasAvailabilityIntent(String query) {
        String q = normalize(query);
        List<String> keywords =
            Arrays.asList(
                "disponible",
                "dispo",
                "ouvert",
                "ouverte",
                "ouvert maintenant",
                "maintenant",
                "open");
        for (String kw : keywords) {
            if (q.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private Optional<String> detectCategoryIntentSemantic(String query) {
        try {
            float[] qv = embeddingService.embed(query);
            Map<String, List<String>> seeds = new HashMap<>();
            seeds.put("Alimentaire", Arrays.asList("manger", "repas", "nourriture", "j'ai faim", "se nourrir", "manger quelque chose", "consommer", "consommer de la nourriture"));
            seeds.put("Hygiène", Arrays.asList("se laver", "prendre une douche", "toilettes", "sanitaires", "hygiène"));
            seeds.put("Hébergement", Arrays.asList("dormir", "hébergement", "abri", "où dormir ce soir", "logement"));
            seeds.put("Vêtements", Arrays.asList("vêtements", "habits", "vestiaire", "manteaux", "friperie"));
            seeds.put("Eau", Arrays.asList("eau", "boire de l'eau", "fontaine"));
            seeds.put("Santé", Arrays.asList("santé", "soins", "médecin", "consultation", "infirmerie"));

            String bestCat = null;
            double bestScore = 0.0;
            for (Map.Entry<String, List<String>> e : seeds.entrySet()) {
                String cat = e.getKey();
                for (String phrase : e.getValue()) {
                    float[] pv = embeddingService.embed(phrase);
                    double score = Math.max(0.0, cosineSimilarity(qv, pv));
                    if (score > bestScore) {
                        bestScore = score;
                        bestCat = cat;
                    }
                }
            }
            if (bestCat != null && bestScore >= 0.50) {
                return Optional.of(bestCat);
            }
        } catch (Exception ignore) {
        }
        return Optional.empty();
    }

    private Optional<String> detectCategoryIntent(String query) {
        String q = normalize(query);
        Map<String, List<String>> m = new HashMap<>();
        m.put("Alimentaire", Arrays.asList("manger", "repas", "nourriture", "cantine", "alimentaire", "colis", "se nourrir", "nourrir", "sustenter", "faim", "j'ai faim", "consommer"));
        m.put("Hygiène", Arrays.asList("se laver", "laver", "douche", "hygiene", "sanitaires", "toilettes", "prendre une douche", "me laver", "bain", "baigner", "bain public"));
        m.put("Hébergement", Arrays.asList("maison", "hebergement", "dormir", "abri", "toit", "logement"));
        m.put("Vêtements", Arrays.asList("vetements", "habits", "linge", "manteaux", "vestiaire", "friperie", "chaussures"));
        m.put("Eau", Arrays.asList("eau", "boire", "fontaine", "rafraichissement"));
        m.put("Santé", Arrays.asList("sante", "soins", "medical", "medecin", "consultation", "infirmerie"));
        for (Map.Entry<String, List<String>> e : m.entrySet()) {
            String cat = e.getKey();
            for (String kw : e.getValue()) {
                if (q.contains(kw)) {
                    return Optional.of(cat);
                }
            }
        }
        Optional<String> semantic = detectCategoryIntentSemantic(query);
        if (semantic.isPresent()) return semantic;
        return Optional.empty();
    }

    public boolean isServiceOpenNow(Service service, LocalTime now) {
        if (service == null) {
            return false;
        }
        if (!service.isAvailable()) {
            return false;
        }
        return isOpenNow(service, now);
    }

    private boolean isOpenNow(Service service, LocalTime now) {
        if (service == null) {
            return false;
        }
        if (service.is247()) {
            return true;
        }
        String hours = service.getOpeningHours();
        if (hours == null) {
            return true;
        }
        String cleaned = hours.trim();
        if (cleaned.isEmpty()) {
            return true;
        }
        String normalized = cleaned.toLowerCase(Locale.ROOT).replace(" ", "");
        normalized = normalized.replace('h', ':');
        String[] parts = normalized.split("[-–]");
        if (parts.length != 2) {
            return true;
        }
        String startStr = parts[0];
        String endStr = parts[1];
        if (!startStr.contains(":")) {
            startStr = startStr + ":00";
        }
        if (!endStr.contains(":")) {
            endStr = endStr + ":00";
        }
        LocalTime start;
        LocalTime end;
        try {
            start = LocalTime.parse(startStr, HOUR_MINUTE);
            end = LocalTime.parse(endStr, HOUR_MINUTE);
        } catch (Exception e) {
            return true;
        }
        if (start.equals(end)) {
            return true;
        }
        if (end.isAfter(start)) {
            return !now.isBefore(start) && !now.isAfter(end);
        }
        return !now.isBefore(start) || !now.isAfter(end);
    }

    private String serializeVector(float[] v) {
        if (v == null || v.length == 0) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(Float.toString(v[i]));
        }
        return sb.toString();
    }

    private float[] parseVector(String s) {
        if (s == null || s.isEmpty()) return null;
        String[] parts = s.split(",");
        float[] v = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                v[i] = Float.parseFloat(parts[i]);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return v;
    }
}
