package fr.iutparis.solidaire_api.entities;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "services")
public class Service {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;
  
  @Column(columnDefinition = "TEXT")
  private String description;

  private String address;

  @Column(precision = 10, scale = 8)
  private BigDecimal latitude;

  @Column(precision = 10, scale = 8)
  private BigDecimal longitude;

  // DB column = opening_hours (ex: "12:00-20:00")
  @Column(name = "opening_hours")
  private String openingHours;

  // DB column = is_24_7 (0/1)
  @Column(name = "is_24_7", nullable = false)
  private boolean is247 = false;

  // DB column = phone
  @Column(name = "phone")
  private String phone;

  // DB column = rating
  @Column(name = "rating")
  private Double rating;

  // DB column = is_available (0/1)
  @Column(name = "is_available", nullable = false)
  private boolean isAvailable = true;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "association_id")
  @JsonIgnore 
  private Association association;

  @ManyToOne
  @JoinColumn(name = "category_id")
  // Pas besoin de JsonIgnore ici car ServiceCategory n'a pas de liste de services qui pointe vers l'arrière
  private ServiceCategory category;

  public Service() {
  }

  public Service(Long id, String title, String description, String address, BigDecimal latitude, BigDecimal longitude, String openingHours, boolean is247, String phone, Double rating, boolean isAvailable, Association association, ServiceCategory category) {
    this.id = id;
    this.title = title;
    this.description = description;
    this.address = address;
    this.latitude = latitude;
    this.longitude = longitude;
    this.openingHours = openingHours;
    this.is247 = is247;
    this.phone = phone;
    this.rating = rating;
    this.isAvailable = isAvailable;
    this.association = association;
    this.category = category;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public BigDecimal getLatitude() {
    return latitude;
  }

  public void setLatitude(BigDecimal latitude) {
    this.latitude = latitude;
  }

  public BigDecimal getLongitude() {
    return longitude;
  }

  public void setLongitude(BigDecimal longitude) {
    this.longitude = longitude;
  }

  public String getOpeningHours() {
    return openingHours;
  }

  public void setOpeningHours(String openingHours) {
    this.openingHours = openingHours;
  }

  public boolean is247() {
    return is247;
  }

  public void set247(boolean is247) {
    this.is247 = is247;
  }
  
  public boolean getIs247() { // Lombok sometimes generates this too or frameworks expect it
    return is247;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public Double getRating() {
    return rating;
  }

  public void setRating(Double rating) {
    this.rating = rating;
  }

  public boolean isAvailable() {
    return isAvailable;
  }

  public void setAvailable(boolean available) {
    isAvailable = available;
  }
  
  public boolean getIsAvailable() {
    return isAvailable;
  }

  public Association getAssociation() {
    return association;
  }

  public void setAssociation(Association association) {
    this.association = association;
  }

  public ServiceCategory getCategory() {
    return category;
  }

  public void setCategory(ServiceCategory category) {
    this.category = category;
  }
  
  @Override
  public String toString() {
      return "Service{id=" + id + ", title='" + title + "'}";
  }
}
