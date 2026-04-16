package fr.iutparis.solidaire_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO public pour exposer les services sur la carte / l'écran d'accueil.
 *
 * Important: on force les noms JSON "is247" et "isAvailable" pour éviter
 * les effets de bord des getters JavaBeans quand le champ commence par "is".
 */
public class PublicServiceDto {
    private Long id;
    private String title;
    private String address;
    private Double latitude;
    private Double longitude;
    private String openingHours;

    @JsonProperty("is247")
    private boolean is247;

    private String phone;
    private Double rating;

    @JsonProperty("isAvailable")
    private boolean isAvailable;

    private CategoryDto category;

    public PublicServiceDto() {
    }

    public PublicServiceDto(Long id, String title, String address, Double latitude, Double longitude, String openingHours, boolean is247, String phone, Double rating, boolean isAvailable, CategoryDto category) {
        this.id = id;
        this.title = title;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.openingHours = openingHours;
        this.is247 = is247;
        this.phone = phone;
        this.rating = rating;
        this.isAvailable = isAvailable;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(String openingHours) {
        this.openingHours = openingHours;
    }

    public boolean isIs247() {
        return is247;
    }

    public void setIs247(boolean is247) {
        this.is247 = is247;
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

    public boolean isIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public CategoryDto getCategory() {
        return category;
    }

    public void setCategory(CategoryDto category) {
        this.category = category;
    }

    public static class CategoryDto {
        private Long id;
        private String name;
        private String iconName;
        private String colorCode;

        public CategoryDto() {
        }

        public CategoryDto(Long id, String name, String iconName, String colorCode) {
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
}
