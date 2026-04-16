package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.dto.PublicServiceDto;
import fr.iutparis.solidaire_api.entities.ServiceCategory;
import fr.iutparis.solidaire_api.repository.ServiceCategoryRepository;
import fr.iutparis.solidaire_api.repository.ServiceRepository;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MapService {

  @Autowired
  private ServiceRepository serviceRepository;

  @Autowired
  private ServiceCategoryRepository categoryRepository;

  private static final ZoneId DEFAULT_ZONE = ZoneId.of("Europe/Paris");
  private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("H:mm");

  private Double bdToDouble(BigDecimal bd) {
    return bd == null ? null : bd.doubleValue();
  }

  public List<PublicServiceDto> getAllServices() {
    return serviceRepository.findAll().stream()
        .map(s -> {
          var c = s.getCategory();
          boolean nowOpen = isOpenNow(s.getOpeningHours(), s.is247(), s.isAvailable(), LocalTime.now(DEFAULT_ZONE));

          return new PublicServiceDto(
              s.getId(),
              s.getTitle(),
              s.getAddress(),
              bdToDouble(s.getLatitude()),
              bdToDouble(s.getLongitude()),
              s.getOpeningHours(),
              s.is247(),
              s.getPhone(),
              s.getRating(),
              nowOpen,
              c == null
                  ? null
                  : new PublicServiceDto.CategoryDto(
                      c.getId(),
                      c.getName(),
                      c.getIconName(),
                      c.getColorCode()));
        })
        .toList();
  }

  // Exemple simple : on pourrait ajouter un filtre par distance ici
  public List<fr.iutparis.solidaire_api.entities.Service> findNearby(
      Double lat, Double lon, Double km) {
    // Pour l'instant, on retourne tout (la requête SQL native complexe serait ici)
    return serviceRepository.findAll();
  }

  public List<ServiceCategory> getAllCategories() {
    return categoryRepository.findAll();
  }

  private boolean isOpenNow(String openingHours, boolean is247, boolean isAvailable, LocalTime now) {
    if (!isAvailable) return false;
    if (is247) return true;
    if (openingHours == null) return true;
    String cleaned = openingHours.trim();
    if (cleaned.isEmpty()) return true;
    String normalized = cleaned.toLowerCase(Locale.ROOT).replace(" ", "").replace('h', ':');
    String[] parts = normalized.split("[-–]");
    if (parts.length != 2) return true;
    String startStr = parts[0];
    String endStr = parts[1];
    if (!startStr.contains(":")) startStr = startStr + ":00";
    if (!endStr.contains(":")) endStr = endStr + ":00";
    LocalTime start;
    LocalTime end;
    try {
      start = LocalTime.parse(startStr, HOUR_MINUTE);
      end = LocalTime.parse(endStr, HOUR_MINUTE);
    } catch (Exception e) {
      return true;
    }
    if (start.equals(end)) return true;
    if (end.isAfter(start)) {
      return !now.isBefore(start) && !now.isAfter(end);
    }
    return !now.isBefore(start) || !now.isAfter(end);
  }
}
