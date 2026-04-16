package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.Association;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssociationRepository extends JpaRepository<Association, Long> {
    Optional<Association> findByName(String name);
}
