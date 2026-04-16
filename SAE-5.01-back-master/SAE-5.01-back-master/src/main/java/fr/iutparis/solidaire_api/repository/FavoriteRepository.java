package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
  List<Favorite> findByUserId(UUID userId);
  Optional<Favorite> findByUserIdAndServiceId(UUID userId, Long serviceId);
  boolean existsByUserIdAndServiceId(UUID userId, Long serviceId);
  void deleteByUserIdAndServiceId(UUID userId, Long serviceId);
}
