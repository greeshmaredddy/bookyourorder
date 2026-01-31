package com.bookyourorder.bookyourorder.menu.service;

import com.bookyourorder.bookyourorder.menu.dto.CreateMenuItemRequest;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryGroupedMenuDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryItemsDto;
import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import com.bookyourorder.bookyourorder.menu.repository.MenuItemRepository;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import com.bookyourorder.bookyourorder.common.exception.ResourceNotFoundException;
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
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class MenuService {
    
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final ImageService imageService;
    
    /**
     * Create a new menu item with optional image uploads
     * Consolidated method supporting both combined and separate upload approaches
     * Images parameter is optional - can be null or empty
     */
    @Transactional
    public MenuItemDto createMenuItem(CreateMenuItemRequest request, Long ownerId) {
        return createMenuItem(request, null, ownerId);
    }
    
    /**
     * Create a new menu item with optional images
     * Single transactional operation: creates menu item and uploads images atomically if provided
     * 
     * @param request The menu item creation request
     * @param images Optional array of image files (max 5 images)
     * @param ownerId The owner/admin ID
     * @return Created menu item DTO
     */
    @Transactional
    public MenuItemDto createMenuItem(CreateMenuItemRequest request, MultipartFile[] images, Long ownerId) {
        try {
            // Step 1: Verify that the restaurant exists and owner is the admin
            var restaurantOpt = restaurantRepository.findByIdAndOwnerId(request.getRestaurantId(), ownerId);
            
            if (restaurantOpt.isEmpty()) {
                throw new AccessDeniedException("Restaurant not found or you don't have permission to add menu items");
            }
            
            // Step 2: Create the menu item
            MenuItem menuItem = new MenuItem();
            menuItem.setName(request.getName().trim());
            menuItem.setDescription(request.getDescription());
            menuItem.setPrice(request.getPrice());
            menuItem.setCategory(request.getCategory().trim());
            menuItem.setImageUrl(request.getImageUrl());
            menuItem.setRestaurantId(request.getRestaurantId());
            menuItem.setIsAvailable(true);
            menuItem.setDietaryInfo(request.getDietaryInfo());
            menuItem.setIsVegetarian(request.getIsVegetarian() != null ? request.getIsVegetarian() : false);
            menuItem.setPreparationTimeMinutes(request.getPreparationTimeMinutes() != null ? request.getPreparationTimeMinutes() : 15);
            menuItem.setSpicyLevel(request.getSpicyLevel());
            menuItem.setQuantity(request.getQuantity());
            menuItem.setServingSize(request.getServingSize());
            menuItem.setMainIngredients(request.getMainIngredients());
            menuItem.setAllergens(request.getAllergens());
            menuItem.setTags(request.getTags());
            menuItem.setCalories(request.getCalories());
            menuItem.setProtein(request.getProtein());
            menuItem.setCarbs(request.getCarbs());
            menuItem.setFat(request.getFat());
            menuItem.setHealthyTip(request.getHealthyTip());
            menuItem.setBestTip(request.getBestTip());
            menuItem.setDiscountPercentage(request.getDiscountPercentage());
            menuItem.setDiscountDescription(request.getDiscountDescription());
            
            MenuItem saved = menuItemRepository.save(menuItem);
            log.info("Menu item created: {} (ID: {}) for restaurant: {}", 
                saved.getName(), saved.getId(), request.getRestaurantId());
            
            MenuItemDto createdMenuItem = convertToDto(saved);
            
            // Step 3: Upload images if provided (optional)
            if (images != null && images.length > 0) {
                log.info("Processing {} images for menu item: {}", images.length, createdMenuItem.getId());
                
                // Limit to 5 images per menu item
                int imagesToUpload = Math.min(images.length, 5);
                
                for (int i = 0; i < imagesToUpload; i++) {
                    MultipartFile image = images[i];
                    
                    if (!image.isEmpty()) {
                        try {
                            imageService.uploadMenuItemImage(createdMenuItem.getId(), image);
                            log.info("Image {} uploaded successfully for menu item: {}", i + 1, createdMenuItem.getId());
                        } catch (Exception e) {
                            log.warn("Failed to upload image {} for menu item {}: {}", i + 1, createdMenuItem.getId(), e.getMessage());
                            // Continue with other images even if one fails
                        }
                    }
                }
            }
            
            log.info("Menu item '{}' created successfully", createdMenuItem.getName());
            return createdMenuItem;
            
        } catch (AccessDeniedException e) {
            throw e; // Re-throw access denied exceptions
        } catch (Exception e) {
            log.error("Error creating menu item: ", e);
            throw new BusinessException("Failed to create menu item: " + e.getMessage(), "MENU_CREATE_FAILED");
        }
    }
    
    /**
     * Get all menu items for a restaurant
     */
    public List<MenuItemDto> getMenuItemsByRestaurant(Long restaurantId) {
        List<MenuItem> items = menuItemRepository.findByRestaurantId(restaurantId);
        return items.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get all available menu items for a restaurant
     */
    public List<MenuItemDto> getAvailableMenuItems(Long restaurantId) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
        return items.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get menu items grouped by category
     */
    public List<CategoryGroupedMenuDto> getMenuGroupedByCategory(Long restaurantId) {
        List<String> categories = menuItemRepository.findDistinctCategoriesByRestaurantId(restaurantId);
        
        return categories.stream()
            .map(category -> {
                List<MenuItemDto> items = menuItemRepository
                    .findByRestaurantIdAndCategoryAndIsAvailableTrue(restaurantId, category)
                    .stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
                
                return new CategoryGroupedMenuDto(category, items, items.size());
            })
            .filter(group -> group.getItemCount() > 0) // Only include categories with items
            .collect(Collectors.toList());
    }
    
    /**
     * Search menu items by name
     */
    public List<MenuItemDto> searchMenuItems(Long restaurantId, String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAvailableMenuItems(restaurantId);
        }
        
        return menuItemRepository.searchByNameAndRestaurant(restaurantId, searchTerm.trim())
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get menu items by category (old method - kept for compatibility)
     */
    public List<MenuItemDto> getMenuItemsByCategory(Long restaurantId, String category) {
        return getMenuItemsByCategoryAvailable(restaurantId, category);
    }
    
    /**
     * Get all categories with item count for a restaurant
     */
    public List<CategoryDto> getCategoriesWithCount(Long restaurantId) {
        List<String> categories = menuItemRepository.findDistinctCategoriesByRestaurantId(restaurantId);
        
        return categories.stream()
            .map(category -> {
                int itemCount = menuItemRepository
                    .findByRestaurantIdAndCategoryAndIsAvailableTrue(restaurantId, category)
                    .size();
                return new CategoryDto(category, itemCount);
            })
            .collect(Collectors.toList());
    }
    
    /**
     * Get items for a specific category
     */
    public CategoryItemsDto getCategoryItems(Long restaurantId, String categoryName) {
        List<MenuItemDto> items = menuItemRepository
            .findByRestaurantIdAndCategoryAndIsAvailableTrue(restaurantId, categoryName)
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
        
        return new CategoryItemsDto(categoryName, items, items.size());
    }
    
    /**
     * Get menu items by category (only available)
     */
    public List<MenuItemDto> getMenuItemsByCategoryAvailable(Long restaurantId, String category) {
        List<MenuItem> items = menuItemRepository
            .findByRestaurantIdAndCategoryAndIsAvailableTrue(restaurantId, category);
        return items.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
    }
    
    /**
     * Get menu item by ID (with ownership verification)
     */
    public Optional<MenuItemDto> getMenuItemByIdAndOwner(Long menuItemId, Long restaurantId, Long ownerId) {
        return menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId)
            .filter(item -> restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId).isPresent())
            .map(this::convertToDto);
    }
    
    /**
     * Update menu item
     */
    @Transactional
    public MenuItemDto updateMenuItem(Long menuItemId, Long restaurantId, Long ownerId, CreateMenuItemRequest request) {
        // Verify ownership
        var restaurantOpt = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId);
        if (restaurantOpt.isEmpty()) {
            throw new AccessDeniedException("Restaurant not found or you don't have permission");
        }
        
        Optional<MenuItem> itemOpt = menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId);
        if (itemOpt.isEmpty()) {
            throw new ResourceNotFoundException("MenuItem", "id", menuItemId);
        }
        
        MenuItem item = itemOpt.get();
        item.setName(request.getName().trim());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setCategory(request.getCategory().trim());
        if (request.getImageUrl() != null) {
            item.setImageUrl(request.getImageUrl());
        }
        item.setDietaryInfo(request.getDietaryInfo());
        item.setIsVegetarian(request.getIsVegetarian() != null ? request.getIsVegetarian() : false);
        item.setPreparationTimeMinutes(request.getPreparationTimeMinutes() != null ? request.getPreparationTimeMinutes() : 15);
        item.setSpicyLevel(request.getSpicyLevel());
        item.setQuantity(request.getQuantity());
        item.setServingSize(request.getServingSize());
        item.setMainIngredients(request.getMainIngredients());
        item.setAllergens(request.getAllergens());
        item.setTags(request.getTags());
        item.setCalories(request.getCalories());
        item.setProtein(request.getProtein());
        item.setCarbs(request.getCarbs());
        item.setFat(request.getFat());
        item.setHealthyTip(request.getHealthyTip());
        item.setBestTip(request.getBestTip());
        item.setDiscountPercentage(request.getDiscountPercentage());
        item.setDiscountDescription(request.getDiscountDescription());
        
        MenuItem updated = menuItemRepository.save(item);
        log.info("Menu item updated: {} (ID: {})", updated.getName(), updated.getId());
        
        return convertToDto(updated);
    }
    
    /**
     * Toggle menu item availability
     */
    @Transactional
    public MenuItemDto toggleAvailability(Long menuItemId, Long restaurantId, Long ownerId) {
        var restaurantOpt = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId);
        if (restaurantOpt.isEmpty()) {
            throw new AccessDeniedException("Restaurant not found or you don't have permission");
        }
        
        Optional<MenuItem> itemOpt = menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId);
        if (itemOpt.isEmpty()) {
            throw new ResourceNotFoundException("MenuItem", "id", menuItemId);
        }
        
        MenuItem item = itemOpt.get();
        item.setIsAvailable(!item.getIsAvailable());
        MenuItem updated = menuItemRepository.save(item);
        log.info("Menu item availability toggled: {} (ID: {}) - Available: {}", 
            updated.getName(), updated.getId(), updated.getIsAvailable());
        
        return convertToDto(updated);
    }
    
    /**
     * Delete menu item
     */
    @Transactional
    public void deleteMenuItem(Long menuItemId, Long restaurantId, Long ownerId) {
        var restaurantOpt = restaurantRepository.findByIdAndOwnerId(restaurantId, ownerId);
        if (restaurantOpt.isEmpty()) {
            throw new AccessDeniedException("Restaurant not found or you don't have permission");
        }
        
        Optional<MenuItem> itemOpt = menuItemRepository.findByIdAndRestaurantId(menuItemId, restaurantId);
        if (itemOpt.isEmpty()) {
            throw new ResourceNotFoundException("MenuItem", "id", menuItemId);
        }
        
        menuItemRepository.deleteById(menuItemId);
        log.info("Menu item deleted: {}", menuItemId);
    }
    
    /**
     * Get paginated menu items for a restaurant
     */
    public com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto> getMenuItemsByRestaurantPaginated(
            Long restaurantId, int page, int size, String sortBy) {
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;
        
        List<MenuItem> allItems = menuItemRepository.findByRestaurantId(restaurantId);
        allItems = applySortingToMenuItems(allItems, sortBy);
        
        int totalItems = allItems.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int startIdx = (page - 1) * size;
        int endIdx = Math.min(startIdx + size, totalItems);
        
        List<MenuItemDto> pageItems = allItems.subList(startIdx, endIdx).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
        
        return new com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto>(
            pageItems, page, size, (long) totalItems
        );
    }
    
    /**
     * Get paginated available menu items for a restaurant
     */
    public com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto> getAvailableMenuItemsPaginated(
            Long restaurantId, int page, int size, String sortBy) {
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;
        
        List<MenuItem> allItems = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
        allItems = applySortingToMenuItems(allItems, sortBy);
        
        int totalItems = allItems.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int startIdx = (page - 1) * size;
        int endIdx = Math.min(startIdx + size, totalItems);
        
        List<MenuItemDto> pageItems = allItems.subList(startIdx, endIdx).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
        
        return new com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto>(
            pageItems, page, size, (long) totalItems
        );
    }
    
    /**
     * Get paginated menu items by category
     */
    public com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto> getMenuItemsByCategoryPaginated(
            Long restaurantId, String category, int page, int size, String sortBy) {
        if (page < 1) page = 1;
        if (size < 1 || size > 100) size = 10;
        
        List<MenuItem> allItems = menuItemRepository
            .findByRestaurantIdAndCategoryAndIsAvailableTrue(restaurantId, category);
        allItems = applySortingToMenuItems(allItems, sortBy);
        
        int totalItems = allItems.size();
        int totalPages = (int) Math.ceil((double) totalItems / size);
        int startIdx = (page - 1) * size;
        int endIdx = Math.min(startIdx + size, totalItems);
        
        List<MenuItemDto> pageItems = allItems.subList(startIdx, endIdx).stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
        
        return new com.bookyourorder.bookyourorder.common.dto.PaginationResponse<MenuItemDto>(
            pageItems, page, size, (long) totalItems
        );
    }
    
    /**
     * Apply sorting to menu items list
     */
    private List<MenuItem> applySortingToMenuItems(List<MenuItem> items, String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "name";
        }
        
        switch (sortBy.toLowerCase()) {
            case "price_low":
                return items.stream()
                    .sorted((a, b) -> Double.compare(a.getPrice(), b.getPrice()))
                    .collect(Collectors.toList());
            case "price_high":
                return items.stream()
                    .sorted((a, b) -> Double.compare(b.getPrice(), a.getPrice()))
                    .collect(Collectors.toList());
            case "rating":
                return items.stream()
                    .sorted((a, b) -> Double.compare(
                        b.getRating() != null ? b.getRating() : 0,
                        a.getRating() != null ? a.getRating() : 0
                    ))
                    .collect(Collectors.toList());
            case "reviews":
                return items.stream()
                    .sorted((a, b) -> Integer.compare(
                        b.getReviews() != null ? b.getReviews() : 0,
                        a.getReviews() != null ? a.getReviews() : 0
                    ))
                    .collect(Collectors.toList());
            case "newest":
                return items.stream()
                    .sorted((a, b) -> b.getId().compareTo(a.getId()))
                    .collect(Collectors.toList());
            case "name":
            default:
                return items.stream()
                    .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                    .collect(Collectors.toList());
        }
    }
    
    /**
     * Convert MenuItem entity to DTO
     */
    private MenuItemDto convertToDto(MenuItem item) {
        return new MenuItemDto(
            item.getId(),
            item.getName(),
            item.getDescription(),
            item.getPrice(),
            item.getCategory(),
            item.getImageUrl(),
            item.getIsAvailable(),
            item.getRestaurantId(),
            item.getDietaryInfo(),
            item.getIsVegetarian(),
            item.getPreparationTimeMinutes(),
            item.getSpicyLevel(),
            item.getQuantity(),
            item.getServingSize(),
            item.getMainIngredients(),
            item.getAllergens(),
            item.getTags(),
            item.getCalories(),
            item.getProtein(),
            item.getCarbs(),
            item.getFat(),
            item.getHealthyTip(),
            item.getBestTip(),
            item.getDiscountPercentage(),
            item.getDiscountDescription(),
            item.getCreatedAt(),
            item.getUpdatedAt()
        );
    }
}
