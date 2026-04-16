package fr.iutparis.solidaire_api.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "service_categories")
public class ServiceCategory {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name; // ex: "Alimentaire"
  private String iconName; // ex: "Utensils"
  private String colorCode; // ex: "#ef4444"

  public ServiceCategory() {
  }

  public ServiceCategory(Long id, String name, String iconName, String colorCode) {
    this.id = id;
    this.name = name;
    this.iconName = iconName;
    this.colorCode = colorCode;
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

  public String getIconName() {
    return iconName;
  }

  public void setIconName(String iconName) {
    this.iconName = iconName;
  }

  public String getColorCode() {
    return colorCode;
  }

  public void setColorCode(String colorCode) {
    this.colorCode = colorCode;
  }
}
