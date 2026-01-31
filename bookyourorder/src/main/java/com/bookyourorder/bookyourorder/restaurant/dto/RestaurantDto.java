package com.bookyourorder.bookyourorder.restaurant.dto;

import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantDto {
    
    private Long id;
    
    // Basic Info
    private String name;
    private String description;
    private String imageUrl;
    
    // Contact
    private String phoneNumber;
    private String email;
    private String website;
    
    // Location
    private String address;
    private String city;
    private String state;
    private String zipcode;
    private Double latitude;
    private Double longitude;
    
    // Cuisine
    private String cuisines;
    private String cuisineType;
    
    // Operating
    private String operatingHours;
    private Boolean isCurrentlyOpen;
    private Integer totalTables;
    private Integer seatingCapacity;
    private Boolean acceptsTableReservation;
    private Boolean acceptsWalkIn;
    
    // Service
    private String serviceType;
    private Boolean hasParking;
    private Boolean isPetFriendly;
    private Boolean hasWiFi;
    private Boolean hasSmokingZone;
    
    // Ambiance
    private String ambiance;
    private String noiseLevel;
    private String dietaryOptions;
    
    // Pricing
    private String priceRange;
    private Double averageBillPerPerson;
    
    // Business Rules
    private Double minimumOrderValue;
    private Integer estimatedWaitTime;
    
    // Stats
    private String verificationStatus;
    private Double rating;
    private Integer totalOrders;
    private Integer totalReviews;
    private Integer currentOccupancy;
    private Boolean isActive;
    
    // Payment
    private String paymentMethods;
    private Boolean acceptsOnlinePayment;
    
    // Owner
    private Long ownerId;
    
    // Menu Items
    private List<MenuItemDto> menuItems;
    
    // Audit
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

