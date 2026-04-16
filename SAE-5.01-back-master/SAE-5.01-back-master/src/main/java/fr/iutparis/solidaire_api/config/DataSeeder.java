package fr.iutparis.solidaire_api.config;

import fr.iutparis.solidaire_api.entities.Association;
import fr.iutparis.solidaire_api.entities.Service;
import fr.iutparis.solidaire_api.entities.ServiceCategory;
import fr.iutparis.solidaire_api.repository.AssociationRepository;
import fr.iutparis.solidaire_api.repository.ServiceCategoryRepository;
import fr.iutparis.solidaire_api.repository.ServiceRepository;
import fr.iutparis.solidaire_api.service.SemanticSearchService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.util.Arrays;

@Configuration
@Profile("!test") // Don't run in tests
public class DataSeeder {

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AssociationRepository associationRepository;

    @Autowired
    private ServiceCategoryRepository categoryRepository;

    @Autowired
    private SemanticSearchService semanticSearchService;

    @PostConstruct
    public void seedData() {
        // CLEANUP for Demo/Testing: Clear existing services to apply new coordinates and descriptions
        serviceRepository.deleteAll();

        // 1. Get or Create Association
        Association assoc = associationRepository.findByName("Solidarité Paris").orElse(null);
        if (assoc == null) {
            assoc = new Association();
            assoc.setName("Solidarité Paris");
            assoc.setContactEmail("contact@solidarite-paris.fr");
            associationRepository.save(assoc);
        }

        // 2. Get or Create Categories
        ServiceCategory hygiene = getOrCreateCategory("Hygiène", "droplets", "#3b82f6");
        ServiceCategory food = getOrCreateCategory("Alimentaire", "utensils", "#f59e0b");
        ServiceCategory sante = getOrCreateCategory("Santé", "stethoscope", "#ef4444");
        ServiceCategory hebergement = getOrCreateCategory("Hébergement", "bed", "#8b5cf6");
        ServiceCategory vetements = getOrCreateCategory("Vêtements", "shirticon", "#10b981");
        ServiceCategory eau = getOrCreateCategory("Eau", "droplet", "#06b6d4");

        // 3. Create Services with Descriptions (Spread out around Paris)
        
        // Center
        createServiceWithHours("Douches Municipales", "Douches gratuites et sanitaires propres.", "10 Rue de la Paix, Paris", hygiene, assoc, 48.8566, 2.3522, "07:00-20:00", false, true);
        
        // East
        createServiceWithHours("Distribution de Repas", "Distribution alimentaire, repas chauds, cantine solidaire, nourriture.", "5 Avenue de la République, Paris", food, assoc, 48.8650, 2.3700, "12:00-14:00", false, true);
        
        // South
        createServiceWithHours("Consultation Médicale", "Soins médicaux, médecin généraliste, santé, urgence.", "20 Boulevard Saint-Germain, Paris", sante, assoc, 48.8450, 2.3400, "09:00-17:00", false, true);
        
        // West
        createServiceWithHours("Vestiaire Solidaire", "Vêtements gratuits, habits, chaussures, linge.", "15 Rue de Rivoli, Paris", vetements, assoc, 48.8580, 2.3300, "10:00-18:00", false, true);
        
        // North (Accommodation) - Explicitly adding "Maison" and related keywords
        createServiceWithHours("Centre d'Hébergement d'Urgence", "Maison d'accueil, logement temporaire, abri, dormir, toit.", "12 Rue de Clignancourt, Paris", hebergement, assoc, 48.8850, 2.3450, "20:00-07:00", false, true);

        createServiceWithHours("Cantine Solidaire", "Repas chauds, manger, cantine, alimentaire, nourriture.", "24 Rue Oberkampf, Paris", food, assoc, 48.8630, 2.3770, "11:30-13:30", false, true);
        createServiceWithHours("Banque Alimentaire", "Distribution alimentaire, colis, nourriture, paniers repas.", "8 Rue de la Pompe, Paris", food, assoc, 48.8700, 2.3150, "16:00-19:00", false, true);

        createServiceWithHours("Point Hygiène", "Douches, hygiène, sanitaires, savon.", "3 Rue de la Santé, Paris", hygiene, assoc, 48.8420, 2.3610, "08:00-12:00", false, true);
        createServiceWithHours("Sanitaires Publics", "Hygiène, douches, toilettes, serviettes.", "40 Avenue de Wagram, Paris", hygiene, assoc, 48.8920, 2.3300, "06:00-22:00", false, true);

        createServiceWithHours("Infirmerie de Rue", "Soins médicaux, santé, premiers secours.", "7 Rue Saint-Martin, Paris", sante, assoc, 48.8570, 2.3650, "14:00-18:00", false, true);
        createServiceWithHours("Centre de Soins Primaires", "Consultation médicale, médecin généraliste, santé.", "18 Rue de Vaugirard, Paris", sante, assoc, 48.8380, 2.3270, "09:00-18:00", false, true);

        createServiceWithHours("Nuit d'Accueil", "Hébergement de nuit, dormir, abri, toit.", "22 Quai de la Râpée, Paris", hebergement, assoc, 48.8780, 2.3980, "21:00-06:00", false, true);
        createServiceWithHours("Maison d'Accueil Temporaire", "Maison d'accueil, hébergement temporaire, nuit, dormir.", "6 Rue de Tolbiac, Paris", hebergement, assoc, 48.8320, 2.3470, "19:00-08:00", false, true);

        createServiceWithHours("Distribution de Vêtements", "Vêtements, habits, manteaux, chaussures, linge.", "2 Place d'Italie, Paris", vetements, assoc, 48.8510, 2.2950, "10:00-17:00", false, true);
        createServiceWithHours("Friperie Solidaire", "Vêtements solidaires, habits, vestiaire.", "11 Rue Saint-Antoine, Paris", vetements, assoc, 48.8690, 2.4090, "12:00-19:00", false, true);

        createServiceWithHours("Fontaine d'Eau Potable", "Eau potable, fontaine, boire, rafraîchissement.", "Place du Châtelet, Paris", eau, assoc, 48.8560, 2.3440, "00:00-00:00", true, true);
        createServiceWithHours("Point d'Eau", "Eau potable, accès à l'eau, boire.", "Parc Montsouris, Paris", eau, assoc, 48.8460, 2.3120, "07:00-21:00", false, true);
        createServiceWithHours("Fontaine Municipale", "Eau potable, fontaine municipale, rafraîchissement.", "Boulevard Haussmann, Paris", eau, assoc, 48.8730, 2.3520, "07:00-21:00", false, true);

        createServiceWithHours("Douche 9h-18h Opéra", "Douches solidaires, hygiène, savon.", "1 Place de l'Opéra, Paris", hygiene, assoc, 48.8719, 2.3316, "09:00-18:00", false, true);
        createServiceWithHours("Douche 10h-19h République", "Douches gratuites, serviettes disponibles.", "Place de la République, Paris", hygiene, assoc, 48.8674, 2.3630, "10:00-19:00", false, true);
        createServiceWithHours("Douche 11h-20h Bastille", "Hygiène et sanitaires.", "Place de la Bastille, Paris", hygiene, assoc, 48.8530, 2.3690, "11:00-20:00", false, true);
        createServiceWithHours("Douche 12h-21h Nation", "Douches accessibles, gel douche.", "Place de la Nation, Paris", hygiene, assoc, 48.8490, 2.3960, "12:00-21:00", false, true);
        createServiceWithHours("Douche 9h-12h Montmartre", "Point hygiène le matin.", "Place du Tertre, Paris", hygiene, assoc, 48.8867, 2.3431, "09:00-12:00", false, true);
        createServiceWithHours("Douche 10h-13h Belleville", "Hygiène solidaire.", "Boulevard de Belleville, Paris", hygiene, assoc, 48.8725, 2.3789, "10:00-13:00", false, true);
        createServiceWithHours("Douche 11h-14h Jussieu", "Sanitaires propres.", "Place Jussieu, Paris", hygiene, assoc, 48.8470, 2.3550, "11:00-14:00", false, true);
        createServiceWithHours("Douche 12h-15h Italie", "Douches et serviettes.", "Place d'Italie, Paris", hygiene, assoc, 48.8310, 2.3550, "12:00-15:00", false, true);
        createServiceWithHours("Douche 9h-23h Châtelet", "Ouvert tard.", "Place du Châtelet, Paris", hygiene, assoc, 48.8570, 2.3470, "09:00-23:00", false, true);
        createServiceWithHours("Douche 10h-22h Gare du Nord", "Douches voyageurs.", "Gare du Nord, Paris", hygiene, assoc, 48.8809, 2.3553, "10:00-22:00", false, true);
        createServiceWithHours("Douche 11h-23h La Villette", "Hygiène soirée.", "Parc de la Villette, Paris", hygiene, assoc, 48.8915, 2.3933, "11:00-23:00", false, true);
        createServiceWithHours("Douche 12h-00h Champs-Élysées", "Ouvert jusqu'à minuit.", "Avenue des Champs-Élysées, Paris", hygiene, assoc, 48.8698, 2.3073, "12:00-00:00", false, true);
        createServiceWithHours("Douche Nuit 20h-06h", "Service nocturne.", "Boulevard Sébastopol, Paris", hygiene, assoc, 48.8665, 2.3530, "20:00-06:00", false, true);
        createServiceWithHours("Douche 24/7 Denfert", "Ouvert en continu.", "Place Denfert-Rochereau, Paris", hygiene, assoc, 48.8339, 2.3325, "00:00-00:00", true, true);

        System.out.println("Sample data seeded with descriptions, icons and opening hours!");
    }

    private ServiceCategory getOrCreateCategory(String name, String iconName, String colorCode) {
        ServiceCategory category = categoryRepository.findByName(name).orElse(new ServiceCategory());
        category.setName(name);
        category.setIconName(iconName);
        category.setColorCode(colorCode);
        return categoryRepository.save(category);
    }

    private void createService(String title, String description, String address, ServiceCategory category, Association assoc, double lat, double lon) {
        Service service = new Service();
        service.setTitle(title);
        service.setDescription(description);
        service.setAddress(address);
        service.setCategory(category);
        service.setAssociation(assoc);
        service.setLatitude(java.math.BigDecimal.valueOf(lat)); 
        service.setLongitude(java.math.BigDecimal.valueOf(lon));
        
        serviceRepository.save(service);
        
        // Index it immediately for search
        semanticSearchService.indexService(service);
    }

    private void createServiceWithHours(String title, String description, String address, ServiceCategory category, Association assoc, double lat, double lon, String openingHours, boolean is247, boolean isAvailable) {
        Service service = new Service();
        service.setTitle(title);
        service.setDescription(description);
        service.setAddress(address);
        service.setCategory(category);
        service.setAssociation(assoc);
        service.setLatitude(java.math.BigDecimal.valueOf(lat));
        service.setLongitude(java.math.BigDecimal.valueOf(lon));
        service.setOpeningHours(openingHours);
        service.set247(is247);
        service.setAvailable(isAvailable);
        serviceRepository.save(service);
        semanticSearchService.indexService(service);
    }
}
