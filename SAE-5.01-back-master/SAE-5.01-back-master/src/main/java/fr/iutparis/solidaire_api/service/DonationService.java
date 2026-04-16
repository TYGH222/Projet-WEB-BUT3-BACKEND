package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.entities.Association;
import fr.iutparis.solidaire_api.entities.Donation;
import fr.iutparis.solidaire_api.entities.User;
import fr.iutparis.solidaire_api.repository.AssociationRepository;
import fr.iutparis.solidaire_api.repository.DonationRepository;
import fr.iutparis.solidaire_api.repository.UserRepository;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DonationService {

  @Autowired private DonationRepository donationRepository;

  @Autowired private UserRepository userRepository;

  @Autowired private AssociationRepository associationRepository;

  public Donation makeDonation(UUID userId, Long associationId, BigDecimal amount, String method) {
    User user = userRepository.findById(userId).orElseThrow();
    Association assoc = associationRepository.findById(associationId).orElseThrow();

    Donation donation = new Donation();
    donation.setUser(user);
    donation.setAssociation(assoc);
    donation.setAmount(amount);
    donation.setPaymentMethod(method);
    donation.setPaymentStatus("completed"); // Simulation paiement réussi

    return donationRepository.save(donation);
  }
}
