package com.bookyourorder.bookyourorder.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRestaurantRequest {
    
    // ===== Basic Info =====
    @NotBlank(message = "Restaurant name is required")
    private String name;
    
    private String description;
    private String imageUrl;
    
    // ===== Contact Info =====
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;
    
    private String website;
    
    // ===== Location =====
    @NotBlank(message = "Address is required")
    private String address;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "State is required")
    private String state;
    
    @NotBlank(message = "Zipcode is required")
    private String zipcode;
    
    @NotNull(message = "Latitude is required")
    private Double latitude;
    
    @NotNull(message = "Longitude is required")
    private Double longitude;
    
    // ===== Cuisine =====
    @NotBlank(message = "Cuisines are required")
    private String cuisines; // "Italian,Chinese,Indian"
    
    private String cuisineType; // "Veg", "Non-Veg", "Both"
    
    // ===== Operating Info =====
    private String operatingHours; // "9AM-11PM"
    
    private Integer totalTables;
    private Integer seatingCapacity;
    private Boolean acceptsTableReservation;
    private Boolean acceptsWalkIn;
    
    // ===== Service Info =====
    private String serviceType; // "SELF_SERVICE", "WAITER_SERVICE", "BOTH"
    private Boolean hasParking;
    private Boolean isPetFriendly;
    private Boolean hasWiFi;
    private Boolean hasSmokingZone;
    
    // ===== Ambiance & Atmosphere =====
    private String ambiance; // "CASUAL", "ROMANTIC", "BUSINESS", "FAMILY"
    private String noiseLevel; // "QUIET", "MODERATE", "LOUD"
    private String dietaryOptions; // "VEGAN,GLUTEN_FREE,KETO,ORGANIC"
    
    // ===== Pricing =====
    private String priceRange; // "BUDGET", "MODERATE", "PREMIUM"
    private Double averageBillPerPerson;
    
    // ===== Business Rules =====
    private Double minimumOrderValue;
    private Integer estimatedWaitTime;
    
    // ===== Payment =====
    private String paymentMethods; // "CASH,CARD,UPI"
    private Boolean acceptsOnlinePayment;
}

