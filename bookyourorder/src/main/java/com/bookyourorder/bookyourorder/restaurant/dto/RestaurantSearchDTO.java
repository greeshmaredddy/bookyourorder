package com.bookyourorder.bookyourorder.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RestaurantSearchDTO implements Serializable {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private String address;
    private String city;
    private String state;
    private String zipcode;
    private Double latitude;
    private Double longitude;
    private String cuisines;
    private String cuisineType;
    private Double rating;
    private Integer totalReviews;
    private Integer totalOrders;
    private Double averageBillPerPerson;
    private String priceRange;
    private Boolean isCurrentlyOpen;
    private Integer estimatedWaitTime;
    private String operatingHours;
    private Boolean acceptsTableReservation;
    private Boolean acceptsWalkIn;
    private Boolean hasWiFi;
    private Boolean hasParking;
    private Boolean isPetFriendly;
    private Integer popularity;
    private Double distanceInKm; // For nearby search
}
