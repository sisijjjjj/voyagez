package com.example.voyagez.Entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "destinations")
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String location;

    @Column(length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "destination_features", joinColumns = @JoinColumn(name = "destination_id"))
    @Column(name = "feature")
    private List<String> features;

    @Column(nullable = false)
    private Double price;

    private Double rating;

    @ElementCollection
    @CollectionTable(name = "destination_images", joinColumns = @JoinColumn(name = "destination_id"))
    @Column(name = "image_url")
    private List<String> images;

    private String region;
    private String budget;
    private String duration;

    @Column(nullable = false)
    private Boolean available = true;

    @Column(name = "max_travelers")
    private Integer maxTravelers;

    // Constructeurs
    public Destination() {}

    public Destination(Long id, String title, String location, String description,
                       List<String> features, Double price, Double rating,
                       List<String> images, String region, String budget,
                       String duration, Boolean available, Integer maxTravelers) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.description = description;
        this.features = features;
        this.price = price;
        this.rating = rating;
        this.images = images;
        this.region = region;
        this.budget = budget;
        this.duration = duration;
        this.available = available;
        this.maxTravelers = maxTravelers;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<String> getFeatures() { return features; }
    public void setFeatures(List<String> features) { this.features = features; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getBudget() { return budget; }
    public void setBudget(String budget) { this.budget = budget; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }

    public Integer getMaxTravelers() { return maxTravelers; }
    public void setMaxTravelers(Integer maxTravelers) { this.maxTravelers = maxTravelers; }

    // Méthodes toString, equals, hashCode (optionnelles mais recommandées)
    @Override
    public String toString() {
        return "Destination{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", location='" + location + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", rating=" + rating +
                ", region='" + region + '\'' +
                ", budget='" + budget + '\'' +
                ", available=" + available +
                '}';
    }
}