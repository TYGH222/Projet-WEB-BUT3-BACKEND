package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.Mission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionRepository extends JpaRepository<Mission, Long> {
  List<Mission> findByStatus(String status);
  List<Mission> findByAssociationId(Long associationId);
}
