package fr.iutparis.solidaire_api.controller;

import fr.iutparis.solidaire_api.dto.PublicServiceDto;
import fr.iutparis.solidaire_api.entities.Service;
import fr.iutparis.solidaire_api.service.SemanticSearchService;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@CrossOrigin(origins = "*")
public class SearchController {

    @Autowired
    private SemanticSearchService semanticSearchService;

    @Autowired
    private fr.iutparis.solidaire_api.repository.ServiceRepository serviceRepository;

    @GetMapping("/reindex")
    public String reindex() {
        semanticSearchService.indexAllServices();
        return "Re-indexing triggered. DB Count: " + serviceRepository.count() + ", Indexed Count: " + semanticSearchService.getIndexedCount();
    }

    private Double bdToDouble(BigDecimal bd) {
        return bd == null ? null : bd.doubleValue();
    }

    @GetMapping
    public List<PublicServiceDto> search(
            @RequestParam("q") String query,
            @RequestParam(value = "lat", required = false) Double lat,
            @RequestParam(value = "lon", required = false) Double lon,
            @RequestParam(value = "limit", required = false, defaultValue = "5") Integer limit) {
        List<Service> results = semanticSearchService.search(query, lat, lon, Math.max(1, Math.min(limit, 20)));
        return results.stream().map(s -> {
            var c = s.getCategory();
            boolean openNow = semanticSearchService.isServiceOpenNow(s, java.time.LocalTime.now(java.time.ZoneId.of("Europe/Paris")));
            return new PublicServiceDto(
                s.getId(),
                s.getTitle(),
                s.getAddress(),
                bdToDouble(s.getLatitude()),
                bdToDouble(s.getLongitude()),
                s.getOpeningHours(),
                s.is247(),
                s.getPhone(),
                s.getRating(),
                openNow,
                c == null ? null : new PublicServiceDto.CategoryDto(
                    c.getId(),
                    c.getName(),
                    c.getIconName(),
                    c.getColorCode()
                )
            );
        }).collect(Collectors.toList());
    }
}
