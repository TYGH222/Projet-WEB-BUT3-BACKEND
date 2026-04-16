package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.Service;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRepository extends JpaRepository<Service, Long> {

  // Exemple de requête personnalisée pour trouver les services proches (approximatif)
  @Query(
      value =
          "SELECT * FROM services s WHERE "
              + "(6371 * acos(cos(radians(:lat)) * cos(radians(s.latitude)) * "
              + "cos(radians(s.longitude) - radians(:lon)) + "
              + "sin(radians(:lat)) * sin(radians(s.latitude)))) < :distanceKm",
      nativeQuery = true)
  List<Service> findServicesNearby(
      @Param("lat") BigDecimal lat,
      @Param("lon") BigDecimal lon,
      @Param("distanceKm") double distanceKm);
}
