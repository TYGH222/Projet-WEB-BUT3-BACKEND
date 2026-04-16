package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.MissionParticipation;
import fr.iutparis.solidaire_api.entities.MissionParticipation.MissionParticipationId;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionParticipationRepository
    extends JpaRepository<MissionParticipation, MissionParticipationId> {
  List<MissionParticipation> findByUserId(UUID userId);

  long countByUserId(UUID userId);
}
