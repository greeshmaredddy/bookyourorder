package com.bookyourorder.bookyourorder.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Min;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateMenuItemRequest {
    
    // ===== Basic Info =====
    @NotBlank(message = "Item name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;
    
    @NotBlank(message = "Category is required")
    private String category; // "Appetizer", "Main Course", "Dessert", "Beverage"
    
    private String imageUrl;
    
    // ===== Restaurant Link =====
    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
    
    // ===== Dietary & Health Info =====
    private String dietaryInfo; // "VEG", "NON_VEG", "VEGAN", "GLUTEN_FREE"
    private Boolean isVegetarian;
    
    // ===== Cooking Info =====
    @Min(value = 1, message = "Preparation time must be at least 1 minute")
    private Integer preparationTimeMinutes; // How long to prepare (in minutes)
    
    private String spicyLevel; // "MILD", "MEDIUM", "HOT", "VERY_HOT"
    
    // ===== Serving Info =====
    private String quantity; // "1 Piece", "Half Liter", "Plate", "Bowl", "Cup"
    private Integer servingSize; // Number of people it serves
    
    // ===== Ingredients & Allergens =====
    private String mainIngredients; // Comma-separated: "Chicken,Butter,Cream"
    private String allergens; // Comma-separated: "Peanuts,Dairy,Gluten"
    
    // ===== Tags & Labels =====
    private String tags; // "Popular,New,Special,Bestseller,Limited"
    
    // ===== Nutritional Info (Optional) =====
    private Integer calories; // Approximate calories
    private Double protein; // Grams
    private Double carbs; // Grams
    private Double fat; // Grams
    
    // ===== Tips & Recommendations =====
    private String healthyTip; // e.g., "High in protein, low in carbs"
    private String bestTip; // e.g., "Best served hot with rice"
    
    // ===== Offers & Discounts =====
    private Double discountPercentage; // e.g., 10, 15, 20 (%)
    private String discountDescription; // e.g., "20% off on combo"
}

