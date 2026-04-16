package fr.iutparis.solidaire_api.entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "associations")
public class Association {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  private String logoUrl;
  private String contactEmail;
  private String websiteUrl;

  @OneToMany(mappedBy = "association")
  private List<Service> services;

  @OneToMany(mappedBy = "association")
  private List<Mission> missions;

  public Association() {
  }

  public Association(Long id, String name, String description, String logoUrl, String contactEmail, String websiteUrl, List<Service> services, List<Mission> missions) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.logoUrl = logoUrl;
    this.contactEmail = contactEmail;
    this.websiteUrl = websiteUrl;
    this.services = services;
    this.missions = missions;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getLogoUrl() {
    return logoUrl;
  }

  public void setLogoUrl(String logoUrl) {
    this.logoUrl = logoUrl;
  }

  public String getContactEmail() {
    return contactEmail;
  }

  public void setContactEmail(String contactEmail) {
    this.contactEmail = contactEmail;
  }

  public String getWebsiteUrl() {
    return websiteUrl;
  }

  public void setWebsiteUrl(String websiteUrl) {
    this.websiteUrl = websiteUrl;
  }

  public List<Service> getServices() {
    return services;
  }

  public void setServices(List<Service> services) {
    this.services = services;
  }

  public List<Mission> getMissions() {
    return missions;
  }

  public void setMissions(List<Mission> missions) {
    this.missions = missions;
  }
}
