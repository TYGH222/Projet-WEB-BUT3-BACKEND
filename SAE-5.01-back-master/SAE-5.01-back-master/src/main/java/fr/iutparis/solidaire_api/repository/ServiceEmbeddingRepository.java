package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.ServiceEmbedding;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceEmbeddingRepository extends JpaRepository<ServiceEmbedding, Long> {
  Optional<ServiceEmbedding> findByServiceId(Long serviceId);
}
