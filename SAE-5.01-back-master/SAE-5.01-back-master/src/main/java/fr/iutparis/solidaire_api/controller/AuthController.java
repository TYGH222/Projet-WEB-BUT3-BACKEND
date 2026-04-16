package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.entities.User;
import fr.iutparis.solidaire_api.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  @Autowired
  private UserService userService;

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

    String email = request.email();
    System.out.println(request);

    if (userService.findByEmail(email).isPresent()) {
      return ResponseEntity
          .status(HttpStatus.CONFLICT)
          .body("Email déjà utilisé");
    }

    User user = new User();
    user.setEmail(email);
    user.setPasswordHash(request.password()); // hash dans le service
    user.setFullName(request.fullName());
    user.setPhoneNumber(request.phone());
    try {
        user.setRole(User.Role.valueOf(request.role().trim().toUpperCase()));
    } catch (IllegalArgumentException | NullPointerException e) {
        user.setRole(User.Role.BENEFICIARY); // Default role
    }

    return ResponseEntity.ok(userService.registerUser(user));
  }

  // DTO simple pour la requête
  public record RegisterRequest(String email, String password, String fullName, String phone, String role) {
  }

  @PostMapping("/login")
  public ResponseEntity<User> login(@RequestBody LoginRequest request) {
    return ResponseEntity.ok(userService.login(request.email(), request.password()));
  }

  public record LoginRequest(String email, String password) {
  }
}
