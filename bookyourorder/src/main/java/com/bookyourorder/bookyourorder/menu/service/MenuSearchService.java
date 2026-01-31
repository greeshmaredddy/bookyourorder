package com.bookyourorder.bookyourorder.menu.service;

import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemSearchDTO;
import com.bookyourorder.bookyourorder.menu.repository.MenuItemRepository;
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
public class MenuSearchService {
    
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    
    // ===== SEARCH MENU BY ITEM NAME =====
    public PaginationResponse<MenuItemSearchDTO> searchByItemName(Long restaurantId, String name, 
                                                                  int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndNameContainingIgnoreCaseAndIsAvailableTrue(restaurantId, name);
        return paginate(items, page, size, sortBy);
    }
    
    // ===== SEARCH MENU BY CATEGORY =====
    public PaginationResponse<MenuItemSearchDTO> searchByCategory(Long restaurantId, String category,
                                                                  int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndCategoryIgnoreCaseAndIsAvailableTrue(restaurantId, category);
        return paginate(items, page, size, sortBy);
    }
    
    // ===== SEARCH MENU BY PRICE RANGE =====
    public PaginationResponse<MenuItemSearchDTO> searchByPriceRange(Long restaurantId, Double minPrice, Double maxPrice,
                                                                    int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId).stream()
            .filter(item -> item.getPrice() >= minPrice && item.getPrice() <= maxPrice)
            .collect(Collectors.toList());
        return paginate(items, page, size, sortBy);
    }
    
    // ===== SEARCH MENU BY DIET TYPE =====
    public PaginationResponse<MenuItemSearchDTO> searchByDiet(Long restaurantId, String diet,
                                                              int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndDietIgnoreCaseAndIsAvailableTrue(restaurantId, diet);
        return paginate(items, page, size, sortBy);
    }
    
    // ===== ADVANCED MENU SEARCH (Combined filters) =====
    public PaginationResponse<MenuItemSearchDTO> advancedSearch(Long restaurantId, String name, String category,
                                                                Double minPrice, Double maxPrice, String diet,
                                                                int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
        
        // Apply filters
        if (name != null && !name.isEmpty()) {
            items = items.stream()
                .filter(item -> item.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (category != null && !category.isEmpty()) {
            items = items.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
        }
        
        if (minPrice != null && maxPrice != null) {
            items = items.stream()
                .filter(item -> item.getPrice() >= minPrice && item.getPrice() <= maxPrice)
                .collect(Collectors.toList());
        }
        
        if (diet != null && !diet.isEmpty()) {
            items = items.stream()
                .filter(item -> item.getDiet() != null && item.getDiet().equalsIgnoreCase(diet))
                .collect(Collectors.toList());
        }
        
        return paginate(items, page, size, sortBy);
    }
    
    // ===== GET ALL MENU ITEMS BY RESTAURANT =====
    public PaginationResponse<MenuItemSearchDTO> getAllMenuItems(Long restaurantId, int page, int size, String sortBy) {
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndIsAvailableTrue(restaurantId);
        return paginate(items, page, size, sortBy);
    }
    
    // ===== HELPER METHODS =====
    
    private PaginationResponse<MenuItemSearchDTO> paginate(List<MenuItem> items, int page, int size, String sortBy) {
        List<MenuItem> sorted = applySorting(items, sortBy);
        List<MenuItemSearchDTO> dtos = sorted.stream().map(this::mapToDTO).collect(Collectors.toList());
        return paginateDTO(dtos, page, size);
    }
    
    private PaginationResponse<MenuItemSearchDTO> paginateDTO(List<MenuItemSearchDTO> items, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        if (size > 100) size = 100; // Max 100 items per page
        
        int totalItems = items.size();
        int startIdx = (page - 1) * size;
        int endIdx = Math.min(startIdx + size, totalItems);
        
        List<MenuItemSearchDTO> paginatedItems;
        if (startIdx >= totalItems) {
            paginatedItems = List.of();
        } else {
            paginatedItems = items.subList(startIdx, endIdx);
        }
        
        return new PaginationResponse<>(paginatedItems, page, size, (long) totalItems);
    }
    
    private List<MenuItem> applySorting(List<MenuItem> items, String sortBy) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "name";
        }
        
        Comparator<MenuItem> comparator = switch (sortBy.toLowerCase()) {
            case "price_low" -> Comparator.comparingDouble(MenuItem::getPrice);
            case "price_high" -> Comparator.comparingDouble(MenuItem::getPrice).reversed();
            case "rating" -> Comparator.comparingDouble(MenuItem::getRating).reversed();
            case "reviews" -> Comparator.comparingInt(MenuItem::getReviews).reversed();
            case "newest" -> Comparator.comparing(MenuItem::getCreatedAt).reversed();
            default -> Comparator.comparing(MenuItem::getName);
        };
        
        return items.stream().sorted(comparator).collect(Collectors.toList());
    }
    
    private MenuItemSearchDTO mapToDTO(MenuItem item) {
        return MenuItemSearchDTO.builder()
            .id(item.getId())
            .name(item.getName())
            .description(item.getDescription())
            .category(item.getCategory())
            .price(item.getPrice())
            .imageUrl(item.getImageUrl())
            .isAvailable(item.getIsAvailable())
            .cuisineType(item.getCuisineType())
            .diet(item.getDiet())
            .rating(item.getRating())
            .reviews(item.getReviews())
            .restaurantId(item.getRestaurantId())
            .restaurantName(item.getRestaurant() != null ? item.getRestaurant().getName() : "")
            .build();
    }
}
