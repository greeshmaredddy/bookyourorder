package com.bookyourorder.bookyourorder.menu.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDto {
    
    // ===== Basic Info =====
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String imageUrl;
    private Boolean isAvailable;
    
    // ===== Restaurant Link =====
    private Long restaurantId;
    
    // ===== Dietary & Health Info =====
    private String dietaryInfo; // "VEG", "NON_VEG", "VEGAN", "GLUTEN_FREE"
    private Boolean isVegetarian;
    
    // ===== Cooking Info =====
    private Integer preparationTimeMinutes;
    private String spicyLevel; // "MILD", "MEDIUM", "HOT", "VERY_HOT"
    
    // ===== Serving Info =====
    private String quantity;
    private Integer servingSize;
    
    // ===== Ingredients & Allergens =====
    private String mainIngredients;
    private String allergens;
    
    // ===== Tags & Labels =====
    private String tags; // "Popular,New,Special,Bestseller,Limited"
    
    // ===== Nutritional Info =====
    private Integer calories;
    private Double protein; // Grams
    private Double carbs; // Grams
    private Double fat; // Grams
    
    // ===== Tips & Recommendations =====
    private String healthyTip;
    private String bestTip;
    
    // ===== Offers & Discounts =====
    private Double discountPercentage;
    private String discountDescription;
    
    // ===== Audit =====
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
