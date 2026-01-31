package com.bookyourorder.bookyourorder.restaurant.controller;

import com.bookyourorder.bookyourorder.restaurant.dto.CreateRestaurantRequest;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantDto;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantSearchDTO;
import com.bookyourorder.bookyourorder.restaurant.service.RestaurantService;
import com.bookyourorder.bookyourorder.restaurant.service.RestaurantSearchService;
import com.bookyourorder.bookyourorder.common.dto.PaginationResponse;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${app.api.version}/restaurant")
@CrossOrigin(origins = "*")
@Slf4j
@RequiredArgsConstructor
public class RestaurantController {
    
    private final RestaurantService restaurantService;
    private final RestaurantSearchService restaurantSearchService;
    private final ImageService imageService;
    
    /**
     * Create a new restaurant with optional images
     * POST /api/v1/restaurant/create
     * Protected: Only ADMIN users
     * 
     * Supports multipart/form-data with:
     * - request: Restaurant data (JSON)
     * - images: Optional image files (up to 3 for LOGO, BANNER, COVER)
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public ResponseEntity<?> createRestaurant(
            @Valid @RequestPart("request") CreateRestaurantRequest request,
            @RequestPart(name = "images", required = false) MultipartFile[] images,
            Authentication authentication) {
        
        try {
            // Get user ID from authentication
            Long userId = (Long) authentication.getPrincipal();
            
            RestaurantDto restaurant = restaurantService.createRestaurant(request, images, userId);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "success", true,
                    "message", "Restaurant created successfully",
                    "restaurant", restaurant
                ));
        } catch (Exception e) {
            log.error("Error creating restaurant: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get all restaurants of current admin
     * GET /api/v1/restaurant/my-restaurants
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/my-restaurants")
    public ResponseEntity<?> getMyRestaurants(Authentication authentication) {
        try {
            Long userId = (Long) authentication.getPrincipal();
            List<RestaurantDto> restaurants = restaurantService.getRestaurantsByOwner(userId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Restaurants retrieved successfully",
                "restaurants", restaurants,
                "count", restaurants.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching restaurants: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get restaurant by ID
     * GET /api/v1/restaurant/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getRestaurant(@PathVariable Long id) {
        try {
            var restaurant = restaurantService.getRestaurantById(id);
            
            if (restaurant.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "message", "Restaurant not found"));
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "restaurant", restaurant.get()
            ));
        } catch (Exception e) {
            log.error("Error fetching restaurant: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get all active restaurants
     * GET /api/v1/restaurant/list/active
     */
    @GetMapping("/list/active")
    public ResponseEntity<?> getAllActiveRestaurants() {
        try {
            List<RestaurantDto> restaurants = restaurantService.getAllActiveRestaurants();
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Active restaurants retrieved successfully",
                "restaurants", restaurants,
                "count", restaurants.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching active restaurants: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Update restaurant
     * PUT /api/v1/restaurant/{id}
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRestaurant(
            @PathVariable Long id,
            @Valid @RequestBody CreateRestaurantRequest request,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            RestaurantDto restaurant = restaurantService.updateRestaurant(id, userId, request);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Restaurant updated successfully",
                "restaurant", restaurant
            ));
        } catch (Exception e) {
            log.error("Error updating restaurant: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Delete restaurant
     * DELETE /api/v1/restaurant/{id}
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRestaurant(
            @PathVariable Long id,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            restaurantService.deleteRestaurant(id, userId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Restaurant deleted successfully"
            ));
        } catch (Exception e) {
            log.error("Error deleting restaurant: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // ===== SEARCH ENDPOINTS =====
    
    /**
     * Search restaurants by name
     * GET /api/v1/restaurant/search/by-name?name=Pizza&page=1&size=10&sortBy=rating
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<?> searchByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "relevance") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByName(name, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error searching restaurants by name: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search restaurants by cuisine
     * GET /api/v1/restaurant/search/by-cuisine?cuisine=Italian&page=1&size=10&sortBy=rating
     */
    @GetMapping("/search/by-cuisine")
    public ResponseEntity<?> searchByCuisine(
            @RequestParam String cuisine,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "relevance") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByCuisine(cuisine, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error searching restaurants by cuisine: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search restaurants by city
     * GET /api/v1/restaurant/search/by-city?city=Bangalore&page=1&size=10&sortBy=rating
     */
    @GetMapping("/search/by-city")
    public ResponseEntity<?> searchByCity(
            @RequestParam String city,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "relevance") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByCity(city, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error searching restaurants by city: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search restaurants by price range
     * GET /api/v1/restaurant/search/by-price?minPrice=100&maxPrice=500&page=1&size=10&sortBy=price_low
     */
    @GetMapping("/search/by-price")
    public ResponseEntity<?> searchByPriceRange(
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price_low") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByPriceRange(minPrice, maxPrice, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error searching restaurants by price: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search nearby restaurants (geo-based)
     * GET /api/v1/restaurant/search/nearby?lat=12.9716&lng=77.5946&radius=5&page=1&size=10&sortBy=distance
     */
    @GetMapping("/search/nearby")
    public ResponseEntity<?> searchNearby(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(defaultValue = "5") Double radius,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "distance") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchNearby(lat, lng, radius, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Nearby restaurants retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error searching nearby restaurants: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Advanced search with multiple filters
     * GET /api/v1/restaurant/search/advanced?name=Pizza&cuisine=Italian&city=Bangalore&lat=12.97&lng=77.59&radius=10&page=1&size=10&sortBy=rating
     */
    @GetMapping("/search/advanced")
    public ResponseEntity<?> advancedSearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double radius,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "relevance") String sortBy) {
        
        try {
            PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.advancedSearch(
                name, cuisine, city, lat, lng, radius, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results retrieved successfully",
                "data", response.getData(),
                "pagination", Map.of(
                    "currentPage", response.getCurrentPage(),
                    "pageSize", response.getPageSize(),
                    "totalPages", response.getTotalPages(),
                    "totalItems", response.getTotalItems(),
                    "hasNext", response.getHasNext(),
                    "hasPrevious", response.getHasPrevious()
                )
            ));
        } catch (Exception e) {
            log.error("Error in advanced search: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
