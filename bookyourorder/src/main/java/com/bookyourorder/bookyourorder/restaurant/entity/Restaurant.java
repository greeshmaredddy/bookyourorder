package com.bookyourorder.bookyourorder.restaurant.entity;

import com.bookyourorder.bookyourorder.user.entity.User;
import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "restaurants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Basic Info =====
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(length = 255)
    private String imageUrl; // Restaurant logo/image
    
    // ===== Contact Info =====
    @Column(nullable = false, length = 15)
    private String phoneNumber;
    
    @Column(nullable = false, length = 100)
    private String email;
    
    @Column(length = 255)
    private String website; // Restaurant website
    
    // ===== Location & Filters =====
    @Column(nullable = false, length = 255)
    private String address;
    
    @Column(nullable = false, length = 100)
    private String city;
    
    @Column(nullable = false, length = 100)
    private String state;
    
    @Column(nullable = false, length = 10)
    private String zipcode;
    
    @Column(nullable = false)
    private Double latitude; // For map integration
    
    @Column(nullable = false)
    private Double longitude; // For map integration
    
    // ===== Cuisine & Category =====
    @Column(length = 255)
    private String cuisines; // Comma separated: "Italian,Chinese,Indian"
    
    @Column(length = 100)
    private String cuisineType; // "Veg", "Non-Veg", "Both"
    
    // ===== Operating Info (Self-Service/Dine-In) =====
    @Column(length = 100)
    private String operatingHours; // "9AM-11PM" or "9:00-23:00"
    
    @Column(nullable = false)
    private Boolean isCurrentlyOpen = true;
    
    @Column(nullable = false)
    private Integer totalTables = 10; // Number of dining tables
    
    @Column(nullable = false)
    private Integer seatingCapacity = 50; // Total people can sit
    
    @Column(nullable = false)
    private Boolean acceptsTableReservation = true;
    
    @Column(nullable = false)
    private Boolean acceptsWalkIn = true;
    
    // ===== Service Info =====
    @Column(length = 100)
    private String serviceType; // "SELF_SERVICE", "WAITER_SERVICE", "BOTH"
    
    @Column(nullable = false)
    private Boolean hasParking = false;
    
    @Column(nullable = false)
    private Boolean isPetFriendly = false;
    
    @Column(nullable = false)
    private Boolean hasWiFi = false;
    
    @Column(nullable = false)
    private Boolean hasSmokingZone = false; // Smoking allowed
    
    // ===== Ambiance & Atmosphere =====
    @Column(length = 100)
    private String ambiance; // "CASUAL", "ROMANTIC", "BUSINESS", "FAMILY", "CASUAL_DINING"
    
    @Column(length = 100)
    private String noiseLevel; // "QUIET", "MODERATE", "LOUD"
    
    @Column(length = 255)
    private String dietaryOptions; // "VEGAN,GLUTEN_FREE,KETO,ORGANIC"
    
    // ===== Pricing & Budget =====
    @Column(length = 50)
    private String priceRange; // "BUDGET", "MODERATE", "PREMIUM"
    
    @Column(nullable = false)
    private Double averageBillPerPerson = 0.0; // Cost per person (₹)
    
    // ===== Business Rules =====
    @Column(nullable = false)
    private Double minimumOrderValue = 0.0; // Min order amount (e.g., ₹200)
    
    @Column(nullable = false)
    private Integer estimatedWaitTime = 15; // Minutes to serve an order
    
    // ===== Verification & Status =====
    @Column(length = 50)
    private String verificationStatus = "PENDING"; // "PENDING", "VERIFIED", "REJECTED"
    
    @Column(nullable = false)
    private Double rating = 4.5; // Average rating
    
    @Column(nullable = false)
    private Integer totalOrders = 0; // Number of orders completed
    
    @Column(nullable = false)
    private Integer totalReviews = 0; // Number of customer reviews
    
    @Column(nullable = false)
    private Integer popularity = 0; // Popularity score for sorting
    
    @Column(nullable = false)
    private Integer currentOccupancy = 0; // Current occupancy percentage (0-100)
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    // ===== Payment Info =====
    @Column(length = 50)
    private String paymentMethods; // "CASH,CARD,UPI,WALLET"
    
    @Column(nullable = false)
    private Boolean acceptsOnlinePayment = true;
    
    // ===== Tax Info =====
    @Column(nullable = false)
    private Double gstPercentage = 5.0; // GST percentage (5%, 18%, etc.) - varies per restaurant
    
    // ===== Owner Link =====
    @Column(nullable = false, name = "owner_id")
    private Long ownerId; // Links to ADMIN user
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", insertable = false, updatable = false)
    private User owner;
    
    // ===== Menu Items Link =====
    @OneToMany(mappedBy = "restaurant", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MenuItem> menuItems;
    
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

