package com.bookyourorder.bookyourorder.menu.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItemSearchDTO implements Serializable {
    private Long id;
    private String name;
    private String description;
    private String category;
    private Double price;
    private String imageUrl;
    private Boolean isAvailable;
    private String cuisineType;
    private String diet; // "VEG", "NON_VEG", "VEGAN"
    private Double rating;
    private Integer reviews;
    private Long restaurantId;
    private String restaurantName;
}
