package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.entities.Association;
import fr.iutparis.solidaire_api.service.AssociationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/associations")
@CrossOrigin(origins = "*")
public class AssociationController {

    @Autowired
    private AssociationService associationService;

    // Endpoint pour récupérer toutes les associations
    @GetMapping
    public List<Association> getAllAssociations() {
        return associationService.getAllAssociations();
    }

    // Endpoint pour récupérer une association spécifique par ID
    @GetMapping("/{id}")
    public ResponseEntity<Association> getAssociation(@PathVariable Long id) {
        Association association = associationService.getAssociationById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Association non trouvée"));
        
        return ResponseEntity.ok(association);
    }
}