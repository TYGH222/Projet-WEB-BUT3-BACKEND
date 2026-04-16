package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.entities.Association;
import fr.iutparis.solidaire_api.repository.AssociationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssociationService {

    @Autowired
    private AssociationRepository associationRepository;

    // Récupérer toutes les associations
    public List<Association> getAllAssociations() {
        return associationRepository.findAll();
    }

    // Récupérer une association par son ID
    public Optional<Association> getAssociationById(Long id) {
        return associationRepository.findById(id);
    }
}