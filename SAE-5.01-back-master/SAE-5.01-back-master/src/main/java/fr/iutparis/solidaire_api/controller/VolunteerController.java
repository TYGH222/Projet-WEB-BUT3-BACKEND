package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.entities.Mission;
import fr.iutparis.solidaire_api.entities.MissionParticipation;
import fr.iutparis.solidaire_api.service.VolunteerService;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/missions")
@CrossOrigin(origins = "*")
public class VolunteerController {

  @Autowired private VolunteerService volunteerService;

  // Endpoint existant : récupère uniquement les missions "open"
  @GetMapping
  public List<Mission> getAvailableMissions() {
    return volunteerService.getAvailableMissions();
  }

  // 1. NOUVEAU : Récupérer TOUTES les missions
  @GetMapping("/all")
  public List<Mission> getAllMissions() {
    return volunteerService.getAllMissions();
  }

  // 2. NOUVEAU : Récupérer les missions d'une association
  @GetMapping("/association/{associationId}")
  public List<Mission> getMissionsByAssociation(@PathVariable Long associationId) {
    return volunteerService.getMissionsByAssociation(associationId);
  }

  // 3. NOUVEAU : Récupérer les missions d'un utilisateur
  @GetMapping("/user/{userId}")
  public List<Mission> getMissionsByUser(@PathVariable UUID userId) {
    return volunteerService.getMissionsByUser(userId);
  }

  // Endpoint existant pour participer
  @PostMapping("/{missionId}/participate")
  public ResponseEntity<MissionParticipation> participate(
      @PathVariable Long missionId, @RequestBody ParticipationRequest request) {
    return ResponseEntity.ok(volunteerService.registerForMission(request.userId(), missionId));
  }

  public record ParticipationRequest(UUID userId) {}
}