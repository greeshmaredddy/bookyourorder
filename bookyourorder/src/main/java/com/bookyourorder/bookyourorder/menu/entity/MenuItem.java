package com.bookyourorder.bookyourorder.menu.entity;

import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "menu_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Basic Info =====
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    private Double price;
    
    @Column(length = 50)
    private String category; // "Appetizer", "Main Course", "Dessert", "Beverage"
    
    @Column(length = 255)
    private String imageUrl;
    
    @Column(nullable = false)
    private Boolean isAvailable = true;
    
    // ===== Restaurant Link =====
    @Column(nullable = false, name = "restaurant_id")
    private Long restaurantId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", insertable = false, updatable = false)
    private Restaurant restaurant;
    
    // ===== Dietary & Health Info =====
    @Column(length = 50)
    private String dietaryInfo; // "VEG", "NON_VEG", "VEGAN", "GLUTEN_FREE"
    
    @Column(length = 50)
    private String diet; // "VEG", "NON_VEG", "VEGAN" - for search
    
    @Column(length = 100)
    private String cuisineType; // "Italian", "Chinese", "Indian", etc.
    
    private Boolean isVegetarian;
    
    // ===== Cooking Info =====
    private Integer preparationTimeMinutes; // How long to prepare (in minutes)
    
    @Column(length = 30)
    private String spicyLevel; // "MILD", "MEDIUM", "HOT", "VERY_HOT"
    
    // ===== Serving Info =====
    @Column(length = 50)
    private String quantity; // "1 Piece", "Half Liter", "Plate", "Bowl", "Cup"
    
    private Integer servingSize; // Number of people it serves
    
    // ===== Ingredients & Allergens =====
    @Column(columnDefinition = "TEXT")
    private String mainIngredients; // Comma-separated
    
    @Column(columnDefinition = "TEXT")
    private String allergens; // Comma-separated
    
    // ===== Tags & Labels =====
    @Column(length = 200)
    private String tags; // "Popular,New,Special,Bestseller,Limited"
    
    // ===== Nutritional Info =====
    private Integer calories; // Approximate calories
    private Double protein; // Grams
    private Double carbs; // Grams
    private Double fat; // Grams
    
    // ===== Tips & Recommendations =====
    @Column(columnDefinition = "TEXT")
    private String healthyTip; // e.g., "High in protein, low in carbs"
    
    @Column(columnDefinition = "TEXT")
    private String bestTip; // e.g., "Best served hot with rice"
    
    // ===== Offers & Discounts =====
    private Double discountPercentage; // e.g., 10, 15, 20 (%)
    
    @Column(length = 200)
    private String discountDescription; // e.g., "20% off on combo"
    
    // ===== Ratings & Reviews =====
    @Column(nullable = false)
    private Double rating = 4.5; // Average rating
    
    @Column(nullable = false)
    private Integer reviews = 0; // Number of reviews
    
    // ===== Audit =====
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
