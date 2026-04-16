package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.entities.User;
import fr.iutparis.solidaire_api.repository.UserRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;
  @Autowired
  private PasswordEncoder passwordEncoder;

  public User registerUser(User user) {
    if (user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mot de passe manquant");
    }

    // Ici on HASHE le mot de passe reçu (qui est encore en clair à ce stade)
    user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
    return userRepository.save(user);
  }

  public Optional<User> findById(UUID id) {
    return userRepository.findById(id);
  }

  public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
  }

  public User login(String email, String password, User.Role expectedRole) {
    User user = userRepository
        .findByEmail(email)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable"));

    if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Mot de passe incorrect");
    }

    // ✅ Empêche de se connecter en "bénévole" avec un compte "bénéficiaire" (et
    // inversement)
    // (et refuse aussi si le compte n'a pas de rôle en base)
    if (expectedRole != null) {
      if (user.getRole() == null) {
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "Ce compte n'a pas de rôle associé : connexion impossible. (Contactez un admin ou recréez le compte)");
      }

      if (user.getRole() != expectedRole) {
        String expectedLabel = expectedRole == User.Role.VOLUNTEER ? "bénévole" : "bénéficiaire";
        String actualLabel = user.getRole() == User.Role.VOLUNTEER ? "bénévole" : "bénéficiaire";
        throw new ResponseStatusException(
            HttpStatus.FORBIDDEN,
            "Rôle incorrect : vous essayez de vous connecter en tant que " + expectedLabel
                + " avec un compte " + actualLabel);
      }
    }

    return user;
  }

  // Compat : anciens appels sans rôle
  public User login(String email, String password) {
    return login(email, password, null);
  }
}
