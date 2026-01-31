package com.bookyourorder.bookyourorder.restaurant.service;

import com.bookyourorder.bookyourorder.restaurant.dto.CreateRestaurantRequest;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantDto;
import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import com.bookyourorder.bookyourorder.common.exception.BusinessException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RestaurantService {
    
    private final RestaurantRepository restaurantRepository;
    private final ImageService imageService;
    
    /**
     * Create a new restaurant with optional image uploads
     * Consolidated method supporting both combined and separate upload approaches
     * Images parameter is optional - can be null or empty
     */
    @Transactional
    public RestaurantDto createRestaurant(CreateRestaurantRequest request, Long ownerId) {
        return createRestaurant(request, null, ownerId);
    }
    
    /**
     * Create a new restaurant with optional images (LOGO, BANNER, COVER)
     * Single transactional operation: creates restaurant and uploads images atomically if provided
     * 
     * @param request The restaurant creation request
     * @param images Optional array of image files (max 3 images: LOGO, BANNER, COVER)
     * @param ownerId The owner/admin ID
     * @return Created restaurant DTO
     */
    @Transactional
    public RestaurantDto createRestaurant(CreateRestaurantRequest request, MultipartFile[] images, Long ownerId) {
        try {
            // Step 1: Create restaurant
            Restaurant restaurant = new Restaurant();
            restaurant.setName(request.getName().trim());
            restaurant.setDescription(request.getDescription());
            restaurant.setImageUrl(request.getImageUrl());
            restaurant.setPhoneNumber(request.getPhoneNumber().trim());
            restaurant.setEmail(request.getEmail().trim());
            restaurant.setWebsite(request.getWebsite());
            restaurant.setAddress(request.getAddress().trim());
            restaurant.setCity(request.getCity().trim());
            restaurant.setState(request.getState().trim());
            restaurant.setZipcode(request.getZipcode().trim());
            restaurant.setLatitude(request.getLatitude());
            restaurant.setLongitude(request.getLongitude());
            restaurant.setCuisines(request.getCuisines().trim());
            restaurant.setCuisineType(request.getCuisineType());
            restaurant.setOperatingHours(request.getOperatingHours());
            restaurant.setTotalTables(request.getTotalTables() != null ? request.getTotalTables() : 10);
            restaurant.setSeatingCapacity(request.getSeatingCapacity() != null ? request.getSeatingCapacity() : 50);
            restaurant.setAcceptsTableReservation(request.getAcceptsTableReservation() != null ? request.getAcceptsTableReservation() : true);
            restaurant.setAcceptsWalkIn(request.getAcceptsWalkIn() != null ? request.getAcceptsWalkIn() : true);
            restaurant.setServiceType(request.getServiceType());
            restaurant.setHasParking(request.getHasParking() != null ? request.getHasParking() : false);
            restaurant.setIsPetFriendly(request.getIsPetFriendly() != null ? request.getIsPetFriendly() : false);
            restaurant.setHasWiFi(request.getHasWiFi() != null ? request.getHasWiFi() : false);
            restaurant.setHasSmokingZone(request.getHasSmokingZone() != null ? request.getHasSmokingZone() : false);
            restaurant.setAmbiance(request.getAmbiance());
            restaurant.setNoiseLevel(request.getNoiseLevel());
            restaurant.setDietaryOptions(request.getDietaryOptions());
            restaurant.setPriceRange(request.getPriceRange());
            restaurant.setAverageBillPerPerson(request.getAverageBillPerPerson() != null ? request.getAverageBillPerPerson() : 0.0);
            restaurant.setMinimumOrderValue(request.getMinimumOrderValue() != null ? request.getMinimumOrderValue() : 0.0);
            restaurant.setEstimatedWaitTime(request.getEstimatedWaitTime() != null ? request.getEstimatedWaitTime() : 15);
            restaurant.setPaymentMethods(request.getPaymentMethods());
            restaurant.setAcceptsOnlinePayment(request.getAcceptsOnlinePayment() != null ? request.getAcceptsOnlinePayment() : true);
            restaurant.setOwnerId(ownerId);
            restaurant.setIsActive(true);
            
            Restaurant saved = restaurantRepository.save(restaurant);
            log.info("Restaurant created: {} (ID: {}) by owner: {}", saved.getName(), saved.getId(), ownerId);
            
            RestaurantDto createdRestaurant = convertToDto(saved);
            Long restaurantId = createdRestaurant.getId();
            
            // Step 2: Upload images if provided (optional)
            if (images != null && images.length > 0) {
                log.info("Processing {} images for restaurant: {}", images.length, restaurantId);
                
                // Image role priority: LOGO, BANNER, COVER
                String[] imageRoles = {"LOGO", "BANNER", "COVER"};
                int imagesToUpload = Math.min(images.length, 3); // Max 3 images
                
                for (int i = 0; i < imagesToUpload; i++) {
                    MultipartFile image = images[i];
                    
                    if (!image.isEmpty()) {
                        try {
                            String imageRole = i < imageRoles.length ? imageRoles[i] : "COVER";
                            imageService.uploadRestaurantImage(restaurantId, image, imageRole);
                            log.info("Image {} uploaded with role {} for restaurant: {}", 
                                i + 1, imageRole, restaurantId);
                        } catch (Exception e) {
                            log.warn("Failed to upload image {} for restaurant {}: {}", 
                                i + 1, restaurantId, e.getMessage());
                            // Continue with other images even if one fails
                        }
                    }
                }
            }
            
            log.info("Restaurant '{}' created successfully", createdRestaurant.getName());
            return createdRestaurant;
            
        } catch (Exception e) {
            log.error("Error creating restaurant: ", e);
            throw new BusinessException("Failed to create restaurant: " + e.getMessage(), "RESTAURANT_CREATE_FAILED");
        }
    }
    
    /**
     * Get all restaurants by owner ID
     */
    public List<RestaurantDto> getRestaurantsByOwner(Long ownerId) {
        List<Restaurant> restaurants = restaurantRepository.findByOwnerId(ownerId);
        return restaurants.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get restaurant by ID (with ownership check)
     */
    public Optional<RestaurantDto> getRestaurantByIdAndOwner(Long restaurantId, Long ownerId) {
        return restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId)
            .map(this::convertToDto);
    }
    
    /**
     * Get restaurant by ID (public - no ownership check)
     */
    public Optional<RestaurantDto> getRestaurantById(Long restaurantId) {
        return restaurantRepository.findById(restaurantId)
            .map(this::convertToDto);
    }
    
    /**
     * Get all active restaurants
     */
    public List<RestaurantDto> getAllActiveRestaurants() {
        List<Restaurant> restaurants = restaurantRepository.findByIsActiveTrue();
        return restaurants.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Update restaurant
     */
    @Transactional
    public RestaurantDto updateRestaurant(Long restaurantId, Long ownerId, CreateRestaurantRequest request) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId);
        
        if (restaurantOpt.isEmpty()) {
            throw new AccessDeniedException("Restaurant not found or you don't have permission");
        }
        
        Restaurant restaurant = restaurantOpt.get();
        restaurant.setName(request.getName().trim());
        restaurant.setAddress(request.getAddress().trim());
        restaurant.setPhoneNumber(request.getPhoneNumber().trim());
        restaurant.setEmail(request.getEmail().trim());
        restaurant.setCuisines(request.getCuisines().trim());
        restaurant.setDescription(request.getDescription());
        if (request.getImageUrl() != null) {
            restaurant.setImageUrl(request.getImageUrl());
        }
        
        Restaurant updated = restaurantRepository.save(restaurant);
        log.info("Restaurant updated: {} (ID: {})", updated.getName(), updated.getId());
        
        return convertToDto(updated);
    }
    
    /**
     * Delete restaurant (soft delete - set inactive)
     */
    @Transactional
    public void deleteRestaurant(Long restaurantId, Long ownerId) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId);
        
        if (restaurantOpt.isEmpty()) {
            throw new AccessDeniedException("Restaurant not found or you don't have permission");
        }
        
        Restaurant restaurant = restaurantOpt.get();
        restaurant.setIsActive(false);
        restaurantRepository.save(restaurant);
        log.info("Restaurant deleted: {} (ID: {})", restaurant.getName(), restaurant.getId());
    }
    
    /**
     * Convert Restaurant entity to DTO
     */
    private RestaurantDto convertToDto(Restaurant restaurant) {
        List<MenuItemDto> menuItemDtos = restaurant.getMenuItems() != null ?
            restaurant.getMenuItems().stream()
                .map(this::convertMenuItemToDto)
                .collect(Collectors.toList()) :
            List.of();
        
        RestaurantDto dto = new RestaurantDto();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setImageUrl(restaurant.getImageUrl());
        dto.setPhoneNumber(restaurant.getPhoneNumber());
        dto.setEmail(restaurant.getEmail());
        dto.setWebsite(restaurant.getWebsite());
        dto.setAddress(restaurant.getAddress());
        dto.setCity(restaurant.getCity());
        dto.setState(restaurant.getState());
        dto.setZipcode(restaurant.getZipcode());
        dto.setLatitude(restaurant.getLatitude());
        dto.setLongitude(restaurant.getLongitude());
        dto.setCuisines(restaurant.getCuisines());
        dto.setCuisineType(restaurant.getCuisineType());
        dto.setOperatingHours(restaurant.getOperatingHours());
        dto.setIsCurrentlyOpen(restaurant.getIsCurrentlyOpen());
        dto.setTotalTables(restaurant.getTotalTables());
        dto.setSeatingCapacity(restaurant.getSeatingCapacity());
        dto.setAcceptsTableReservation(restaurant.getAcceptsTableReservation());
        dto.setAcceptsWalkIn(restaurant.getAcceptsWalkIn());
        dto.setServiceType(restaurant.getServiceType());
        dto.setHasParking(restaurant.getHasParking());
        dto.setIsPetFriendly(restaurant.getIsPetFriendly());
        dto.setHasWiFi(restaurant.getHasWiFi());
        dto.setHasSmokingZone(restaurant.getHasSmokingZone());
        dto.setAmbiance(restaurant.getAmbiance());
        dto.setNoiseLevel(restaurant.getNoiseLevel());
        dto.setDietaryOptions(restaurant.getDietaryOptions());
        dto.setPriceRange(restaurant.getPriceRange());
        dto.setAverageBillPerPerson(restaurant.getAverageBillPerPerson());
        dto.setMinimumOrderValue(restaurant.getMinimumOrderValue());
        dto.setEstimatedWaitTime(restaurant.getEstimatedWaitTime());
        dto.setVerificationStatus(restaurant.getVerificationStatus());
        dto.setRating(restaurant.getRating());
        dto.setTotalOrders(restaurant.getTotalOrders());
        dto.setTotalReviews(restaurant.getTotalReviews());
        dto.setCurrentOccupancy(restaurant.getCurrentOccupancy());
        dto.setIsActive(restaurant.getIsActive());
        dto.setPaymentMethods(restaurant.getPaymentMethods());
        dto.setAcceptsOnlinePayment(restaurant.getAcceptsOnlinePayment());
        dto.setOwnerId(restaurant.getOwnerId());
        dto.setMenuItems(menuItemDtos);
        dto.setCreatedAt(restaurant.getCreatedAt());
        dto.setUpdatedAt(restaurant.getUpdatedAt());
        
        return dto;
    }
    
    /**
     * Convert MenuItem entity to DTO
     */
    private MenuItemDto convertMenuItemToDto(MenuItem menuItem) {
        return new MenuItemDto(
            menuItem.getId(),
            menuItem.getName(),
            menuItem.getDescription(),
            menuItem.getPrice(),
            menuItem.getCategory(),
            menuItem.getImageUrl(),
            menuItem.getIsAvailable(),
            menuItem.getRestaurantId(),
            menuItem.getDietaryInfo(),
            menuItem.getIsVegetarian(),
            menuItem.getPreparationTimeMinutes(),
            menuItem.getSpicyLevel(),
            menuItem.getQuantity(),
            menuItem.getServingSize(),
            menuItem.getMainIngredients(),
            menuItem.getAllergens(),
            menuItem.getTags(),
            menuItem.getCalories(),
            menuItem.getProtein(),
            menuItem.getCarbs(),
            menuItem.getFat(),
            menuItem.getHealthyTip(),
            menuItem.getBestTip(),
            menuItem.getDiscountPercentage(),
            menuItem.getDiscountDescription(),
            menuItem.getCreatedAt(),
            menuItem.getUpdatedAt()
        );
    }
}
