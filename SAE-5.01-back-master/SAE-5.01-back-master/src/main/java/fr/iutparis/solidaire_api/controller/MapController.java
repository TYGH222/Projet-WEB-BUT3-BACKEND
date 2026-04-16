package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.dto.PublicServiceDto;
import fr.iutparis.solidaire_api.entities.ServiceCategory;
import fr.iutparis.solidaire_api.service.MapService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/services")
@CrossOrigin(origins = "*")
public class MapController {

  @Autowired
  private MapService mapService;

  @GetMapping
  public List<PublicServiceDto> getAllServices() {
    return mapService.getAllServices();
  }

  @GetMapping("/categories")
  public List<ServiceCategory> getCategories() {
    return mapService.getAllCategories();
  }
}
