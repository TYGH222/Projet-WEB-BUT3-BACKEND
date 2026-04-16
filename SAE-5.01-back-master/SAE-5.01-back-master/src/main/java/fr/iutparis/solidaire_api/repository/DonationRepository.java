package fr.iutparis.solidaire_api.repository;

import fr.iutparis.solidaire_api.entities.Donation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {
  List<Donation> findByUserId(UUID userId);

  long countByUserId(UUID userId);
}
