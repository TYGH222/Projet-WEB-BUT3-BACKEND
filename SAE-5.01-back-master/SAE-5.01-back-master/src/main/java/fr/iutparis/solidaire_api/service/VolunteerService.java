package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.entities.Mission;
import fr.iutparis.solidaire_api.entities.MissionParticipation;
import fr.iutparis.solidaire_api.entities.User;
import fr.iutparis.solidaire_api.repository.MissionParticipationRepository;
import fr.iutparis.solidaire_api.repository.MissionRepository;
import fr.iutparis.solidaire_api.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors; // Import nécessaire pour les streams

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VolunteerService {

  @Autowired private MissionRepository missionRepository;
  @Autowired private MissionParticipationRepository participationRepository;
  @Autowired private UserRepository userRepository;

  // Méthode existante (missions "open")
  public List<Mission> getAvailableMissions() {
    return missionRepository.findByStatus("open");
  }

  // 1. Récupérer TOUTES les missions existantes (peu importe le statut)
  public List<Mission> getAllMissions() {
    return missionRepository.findAll();
  }

  // 2. Récupérer les missions publiées par une association spécifique
  public List<Mission> getMissionsByAssociation(Long associationId) {
    return missionRepository.findByAssociationId(associationId);
  }

  // 3. Récupérer les missions prises par un utilisateur
  public List<Mission> getMissionsByUser(UUID userId) {
    // On récupère les participations de l'user et on extrait l'objet Mission de chacune
    return participationRepository.findByUserId(userId).stream()
        .map(MissionParticipation::getMission)
        .collect(Collectors.toList());
  }

  // ... (Garder la méthode registerForMission existante ci-dessous) ...
  @Transactional
  public MissionParticipation registerForMission(UUID userId, Long missionId) {
      // ... code existant ...
      User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
      Mission mission = missionRepository.findById(missionId)
            .orElseThrow(() -> new RuntimeException("Mission non trouvée"));

      MissionParticipation participation = new MissionParticipation();
      MissionParticipation.MissionParticipationId id =
          new MissionParticipation.MissionParticipationId(userId, missionId);

      participation.setId(id);
      participation.setUser(user);
      participation.setMission(mission);
      participation.setStatus("registered");

      return participationRepository.save(participation);
  }
}