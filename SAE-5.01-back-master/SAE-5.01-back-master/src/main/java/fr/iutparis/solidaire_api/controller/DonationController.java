package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.entities.Donation;
import fr.iutparis.solidaire_api.service.DonationService;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donations")
@CrossOrigin(origins = "*")
public class DonationController {

  @Autowired private DonationService donationService;

  @PostMapping
  public ResponseEntity<Donation> makeDonation(@RequestBody DonationRequest request) {
    return ResponseEntity.ok(
        donationService.makeDonation(
            request.userId(), request.associationId(), request.amount(), request.paymentMethod()));
  }

  public record DonationRequest(
      UUID userId, Long associationId, BigDecimal amount, String paymentMethod) {}
}
