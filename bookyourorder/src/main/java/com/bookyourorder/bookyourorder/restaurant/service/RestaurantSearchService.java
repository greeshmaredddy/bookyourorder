package com.bookyourorder.bookyourorder.restaurant.service;

import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantSearchDTO;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.common.dto.PaginationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantSearchService {
    
    private final RestaurantRepository restaurantRepository;
    
    // ===== SEARCH BY NAME =====
    public PaginationResponse<RestaurantSearchDTO> searchByName(String name, int page, int size, String sortBy) {
        List<Restaurant> restaurants = restaurantRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(name);
        return paginate(restaurants, page, size, sortBy);
    }
    
    // ===== SEARCH BY CUISINE =====
    public PaginationResponse<RestaurantSearchDTO> searchByCuisine(String cuisine, int page, int size, String sortBy) {
        List<Restaurant> restaurants = restaurantRepository.findByIsActiveTrue().stream()
            .filter(r -> r.getCuisines() != null && r.getCuisines().toLowerCase().contains(cuisine.toLowerCase()))
            .collect(Collectors.toList());
        return paginate(restaurants, page, size, sortBy);
    }
    
    // ===== SEARCH BY CITY =====
    public PaginationResponse<RestaurantSearchDTO> searchByCity(String city, int page, int size, String sortBy) {
        List<Restaurant> restaurants = restaurantRepository.findByCityIgnoreCaseAndIsActiveTrue(city);
        return paginate(restaurants, page, size, sortBy);
    }
    
    // ===== SEARCH NEARBY (Geo-based) =====
    public PaginationResponse<RestaurantSearchDTO> searchNearby(Double latitude, Double longitude, Double radiusKm, 
                                                               int page, int size, String sortBy) {
        List<Restaurant> allRestaurants = restaurantRepository.findByIsActiveTrue();
        
        // Filter by distance using Haversine formula
        List<RestaurantSearchDTO> nearbyRestaurants = allRestaurants.stream()
            .map(r -> {
                double distance = calculateHaversineDistance(latitude, longitude, r.getLatitude(), r.getLongitude());
                if (distance <= radiusKm) {
                    RestaurantSearchDTO dto = mapToDTO(r);
                    dto.setDistanceInKm(distance);
                    return dto;
                }
                return null;
            })
            .filter(dto -> dto != null)
            .collect(Collectors.toList());
        
        // Apply sorting
        nearbyRestaurants = applySortingToDTO(nearbyRestaurants, sortBy);
        
        // Apply pagination
        return paginateDTO(nearbyRestaurants, page, size);
    }
    
    // ===== ADVANCED SEARCH (Combined filters) =====
    public PaginationResponse<RestaurantSearchDTO> advancedSearch(String name, String cuisine, String city,
                                                                  Double latitude, Double longitude, Double radiusKm,
                                                                  int page, int size, String sortBy) {
        List<Restaurant> restaurants = restaurantRepository.findByIsActiveTrue();
        
        // Apply filters
        if (name != null && !name.isEmpty()) {
            restaurants = restaurants.stream()
                .filter(r -> r.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (cuisine != null && !cuisine.isEmpty()) {
            restaurants = restaurants.stream()
                .filter(r -> r.getCuisines() != null && r.getCuisines().toLowerCase().contains(cuisine.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (city != null && !city.isEmpty()) {
            restaurants = restaurants.stream()
                .filter(r -> r.getCity().equalsIgnoreCase(city))
                .collect(Collectors.toList());
        }
        
        // Apply distance filter if coordinates provided
        if (latitude != null && longitude != null && radiusKm != null) {
            List<RestaurantSearchDTO> withDistance = restaurants.stream()
                .map(r -> {
                    double distance = calculateHaversineDistance(latitude, longitude, r.getLatitude(), r.getLongitude());
                    if (distance <= radiusKm) {
                        RestaurantSearchDTO dto = mapToDTO(r);
                        dto.setDistanceInKm(distance);
                        return dto;
                    }
                    return null;
                })
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
            
            withDistance = applySortingToDTO(withDistance, sortBy);
            return paginateDTO(withDistance, page, size);
        }
        
        return paginate(restaurants, page, size, sortBy);
    }
    
    // ===== SEARCH BY PRICE RANGE =====
    public PaginationResponse<RestaurantSearchDTO> searchByPriceRange(Double minPrice, Double maxPrice, 
                                                                      int page, int size, String sortBy) {
        List<Restaurant> restaurants = restaurantRepository.findByIsActiveTrue().stream()
            .filter(r -> {
                Double billPerPerson = r.getAverageBillPerPerson();
                return billPerPerson >= minPrice && billPerPerson <= maxPrice;
            })
            .collect(Collectors.toList());
        
        return paginate(restaurants, page, size, sortBy);
    }
    
    // ===== HELPER METHODS =====
    
    private PaginationResponse<RestaurantSearchDTO> paginate(List<Restaurant> restaurants, int page, int size, String sortBy) {
        List<Restaurant> sorted = applySorting(restaurants, sortBy);
        List<RestaurantSearchDTO> dtos = sorted.stream().map(this::mapToDTO).collect(Collectors.toList());
        return paginateDTO(dtos, page, size);
    }
    
    private PaginationResponse<RestaurantSearchDTO> paginateDTO(List<RestaurantSearchDTO> items, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100; // Max 100 items per page
        
        int totalItems = items.size();
        int startIdx = (page - 1) * size;
        int endIdx = Math.min(startIdx + size, totalItems);
        
        List<RestaurantSearchDTO> paginatedItems;
        if (startIdx >= totalItems) {
            paginatedItems = List.of();
        } else {
            paginatedItems = items.subList(startIdx, endIdx);
        }
        
        return new PaginationResponse<>(paginatedItems, page, size, (long) totalItems);
    }
    
    private List<Restaurant> applySorting(List<Restaurant> restaurants, String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "relevance";
        }
        
        Comparator<Restaurant> comparator = switch (sortBy.toLowerCase()) {
            case "rating" -> Comparator.comparingDouble(Restaurant::getRating).reversed();
            case "distance" -> Comparator.comparingDouble(r -> 0.0); // Distance handled separately
            case "popularity" -> Comparator.comparingInt(Restaurant::getPopularity).reversed();
            case "newest" -> Comparator.comparing(Restaurant::getCreatedAt).reversed();
            case "price_low" -> Comparator.comparingDouble(Restaurant::getAverageBillPerPerson);
            case "price_high" -> Comparator.comparingDouble(Restaurant::getAverageBillPerPerson).reversed();
            case "total_orders" -> Comparator.comparingInt(Restaurant::getTotalOrders).reversed();
            default -> Comparator.comparing(Restaurant::getName); // Relevance by name
        };
        
        return restaurants.stream().sorted(comparator).collect(Collectors.toList());
    }
    
    private List<RestaurantSearchDTO> applySortingToDTO(List<RestaurantSearchDTO> restaurants, String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "distance";
        }
        
        Comparator<RestaurantSearchDTO> comparator = switch (sortBy.toLowerCase()) {
            case "rating" -> Comparator.comparingDouble(RestaurantSearchDTO::getRating).reversed();
            case "distance" -> Comparator.comparingDouble(RestaurantSearchDTO::getDistanceInKm);
            case "popularity" -> Comparator.comparingInt(RestaurantSearchDTO::getPopularity).reversed();
            case "price_low" -> Comparator.comparingDouble(RestaurantSearchDTO::getAverageBillPerPerson);
            case "price_high" -> Comparator.comparingDouble(RestaurantSearchDTO::getAverageBillPerPerson).reversed();
            case "total_orders" -> Comparator.comparingInt(RestaurantSearchDTO::getTotalOrders).reversed();
            default -> Comparator.comparing(RestaurantSearchDTO::getName);
        };
        
        return restaurants.stream().sorted(comparator).collect(Collectors.toList());
    }
    
    private RestaurantSearchDTO mapToDTO(Restaurant restaurant) {
        return RestaurantSearchDTO.builder()
            .id(restaurant.getId())
            .name(restaurant.getName())
            .description(restaurant.getDescription())
            .imageUrl(restaurant.getImageUrl())
            .address(restaurant.getAddress())
            .city(restaurant.getCity())
            .state(restaurant.getState())
            .zipcode(restaurant.getZipcode())
            .latitude(restaurant.getLatitude())
            .longitude(restaurant.getLongitude())
            .cuisines(restaurant.getCuisines())
            .cuisineType(restaurant.getCuisineType())
            .rating(restaurant.getRating())
            .totalReviews(restaurant.getTotalReviews())
            .totalOrders(restaurant.getTotalOrders())
            .averageBillPerPerson(restaurant.getAverageBillPerPerson())
            .priceRange(restaurant.getPriceRange())
            .isCurrentlyOpen(restaurant.getIsCurrentlyOpen())
            .estimatedWaitTime(restaurant.getEstimatedWaitTime())
            .operatingHours(restaurant.getOperatingHours())
            .acceptsTableReservation(restaurant.getAcceptsTableReservation())
            .acceptsWalkIn(restaurant.getAcceptsWalkIn())
            .hasWiFi(restaurant.getHasWiFi())
            .hasParking(restaurant.getHasParking())
            .isPetFriendly(restaurant.getIsPetFriendly())
            .popularity(restaurant.getPopularity())
            .build();
    }
    
    /**
     * Haversine formula to calculate distance between two coordinates
     * Returns distance in kilometers
     */
    private double calculateHaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS_KM * c;
        
        return Math.round(distance * 100.0) / 100.0; // Round to 2 decimal places
    }
}
