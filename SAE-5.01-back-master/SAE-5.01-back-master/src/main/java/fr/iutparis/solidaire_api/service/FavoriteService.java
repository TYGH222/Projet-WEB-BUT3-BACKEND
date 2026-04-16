package fr.iutparis.solidaire_api.service;

import fr.iutparis.solidaire_api.dto.FavoriteServiceDto;
import fr.iutparis.solidaire_api.entities.Favorite;
import fr.iutparis.solidaire_api.repository.FavoriteRepository;
import fr.iutparis.solidaire_api.repository.ServiceRepository;
import fr.iutparis.solidaire_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavoriteService {

  private final FavoriteRepository favoriteRepository;
  private final UserRepository userRepository;
  private final ServiceRepository serviceRepository;

  private Double bdToDouble(BigDecimal bd) {
    return bd == null ? null : bd.doubleValue();
  }

  public List<FavoriteServiceDto> listFavorites(UUID userId) {
    return favoriteRepository.findByUserId(userId)
        .stream()
        .map(f -> {
          var s = f.getService();
          var c = s.getCategory();

          Double lat = bdToDouble(s.getLatitude());
          Double lon = bdToDouble(s.getLongitude());

    
          String phone = s.getPhone();     
          Double rating = s.getRating();   
          boolean is247 = s.is247();      

          return new FavoriteServiceDto(
              s.getId(),
              s.getTitle(),
              s.getAddress(),
              lat,
              lon,
              s.getOpeningHours(),
              is247,
              phone,
              rating,
              new FavoriteServiceDto.CategoryDto(
                  c.getId(),
                  c.getName(),
                  c.getIconName(),
                  c.getColorCode()
              )
          );
        })
        .toList();
  }

  @Transactional
  public void addFavorite(UUID userId, Long serviceId) {
    if (favoriteRepository.existsByUserIdAndServiceId(userId, serviceId)) return;

    var user = userRepository.findById(userId).orElseThrow();
    var service = serviceRepository.findById(serviceId).orElseThrow();

    Favorite fav = new Favorite();
    fav.setUser(user);
    fav.setService(service);
    fav.setCreatedAt(Instant.now());

    favoriteRepository.save(fav);
  }

  @Transactional
  public void removeFavorite(UUID userId, Long serviceId) {
    favoriteRepository.deleteByUserIdAndServiceId(userId, serviceId);
  }
}

