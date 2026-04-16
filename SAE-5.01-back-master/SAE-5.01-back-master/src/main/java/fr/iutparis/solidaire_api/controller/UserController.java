package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.entities.Mission;
import fr.iutparis.solidaire_api.entities.MissionParticipation;
import fr.iutparis.solidaire_api.entities.User;
import fr.iutparis.solidaire_api.repository.DonationRepository;
import fr.iutparis.solidaire_api.repository.MissionParticipationRepository;
import fr.iutparis.solidaire_api.repository.UserRepository;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import fr.iutparis.solidaire_api.dto.FavoriteServiceDto;
import fr.iutparis.solidaire_api.service.FavoriteService;
import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DonationRepository donationRepository;
    @Autowired
    private MissionParticipationRepository participationRepository;
    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable UUID id) {
        User user = userRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<UserStatsResponse> getStats(@PathVariable UUID id) {
        userRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));

        long contributions = donationRepository.countByUserId(id);

        List<MissionParticipation> parts = participationRepository.findByUserId(id);
        long volunteerMinutes = 0;
        for (MissionParticipation p : parts) {
            Mission mission = p.getMission();
            if (mission == null)
                continue;
            LocalDateTime start = mission.getStartTime();
            LocalDateTime end = mission.getEndTime();
            if (start == null || end == null)
                continue;

            long minutes = Duration.between(start, end).toMinutes();
            if (minutes > 0)
                volunteerMinutes += minutes;
        }

        // Pour l'instant, on assimile "services utilisés" au nombre de missions
        // auxquelles l'utilisateur
        // est inscrit (faute de tracking côté bénéficiaire).
        int servicesUsed = parts.size();

        return ResponseEntity.ok(
                new UserStatsResponse(servicesUsed, (int) contributions, (int) volunteerMinutes));
    }

    public record UserStatsResponse(int servicesUsed, int contributions, int volunteerHoursMinutes) {
    }


  @GetMapping("/{userId}/favorites")
  public List<FavoriteServiceDto> getFavorites(@PathVariable UUID userId) {
    return favoriteService.listFavorites(userId);
  }

  @PostMapping("/{userId}/favorites/{serviceId}")
  public ResponseEntity<Void> addFavorite(@PathVariable UUID userId, @PathVariable Long serviceId) {
    favoriteService.addFavorite(userId, serviceId);
    return ResponseEntity.ok().build();
  }

  @DeleteMapping("/{userId}/favorites/{serviceId}")
  public ResponseEntity<Void> removeFavorite(@PathVariable UUID userId, @PathVariable Long serviceId) {
    favoriteService.removeFavorite(userId, serviceId);
    return ResponseEntity.ok().build();
  }

}
