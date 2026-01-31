package com.bookyourorder.bookyourorder.menu.controller;

import com.bookyourorder.bookyourorder.menu.dto.CreateMenuItemRequest;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryGroupedMenuDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryItemsDto;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemSearchDTO;
import com.bookyourorder.bookyourorder.menu.service.MenuService;
import com.bookyourorder.bookyourorder.menu.service.MenuSearchService;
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
@RequestMapping("${app.api.version}/menu")
@CrossOrigin(origins = "*")
@Slf4j
@RequiredArgsConstructor
public class MenuController {
    
    private final MenuService menuService;
    private final MenuSearchService menuSearchService;
    private final ImageService imageService;
    
    /**
     * Create a new menu item with optional images
     * POST /api/v1/menu/create
     * Protected: Only ADMIN users
     * 
     * Supports multipart/form-data with:
     * - request: Menu item data (JSON)
     * - images: Optional image files (up to 5)
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping(value = "/create", consumes = "multipart/form-data")
    public ResponseEntity<?> createMenuItem(
            @Valid @RequestPart("request") CreateMenuItemRequest request,
            @RequestPart(name = "images", required = false) MultipartFile[] images,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            MenuItemDto menuItem = menuService.createMenuItem(request, images, userId);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "success", true,
                    "message", "Menu item created successfully",
                    "menuItem", menuItem
                ));
        } catch (Exception e) {
            log.error("Error creating menu item: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get all menu items for a restaurant
     * GET /api/v1/menu/restaurant/{restaurantId}
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<?> getMenuItems(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        try {
            var paginatedItems = menuService.getMenuItemsByRestaurantPaginated(restaurantId, page, size, sortBy);
            return ResponseEntity.ok(paginatedItems);
        } catch (Exception e) {
            log.error("Error fetching menu items: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get available menu items for a restaurant
     * GET /api/v1/menu/restaurant/{restaurantId}/available
     */
    @GetMapping("/restaurant/{restaurantId}/available")
    public ResponseEntity<?> getAvailableMenuItems(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        try {
            var paginatedItems = menuService.getAvailableMenuItemsPaginated(restaurantId, page, size, sortBy);
            return ResponseEntity.ok(paginatedItems);
        } catch (Exception e) {
            log.error("Error fetching available menu items: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get menu items by category
     * GET /api/v1/menu/restaurant/{restaurantId}/category/{category}
     */
    @GetMapping("/restaurant/{restaurantId}/category/{category}")
    public ResponseEntity<?> getMenuItemsByCategory(
            @PathVariable Long restaurantId,
            @PathVariable String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        try {
            var paginatedItems = menuService.getMenuItemsByCategoryPaginated(restaurantId, category, page, size, sortBy);
            return ResponseEntity.ok(paginatedItems);
        } catch (Exception e) {
            log.error("Error fetching menu items by category: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Update menu item
     * PUT /api/v1/menu/{id}/restaurant/{restaurantId}
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}/restaurant/{restaurantId}")
    public ResponseEntity<?> updateMenuItem(
            @PathVariable Long id,
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateMenuItemRequest request,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            MenuItemDto menuItem = menuService.updateMenuItem(id, restaurantId, userId, request);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Menu item updated successfully",
                "menuItem", menuItem
            ));
        } catch (Exception e) {
            log.error("Error updating menu item: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Toggle menu item availability
     * PATCH /api/v1/menu/{id}/restaurant/{restaurantId}/toggle-availability
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/restaurant/{restaurantId}/toggle-availability")
    public ResponseEntity<?> toggleAvailability(
            @PathVariable Long id,
            @PathVariable Long restaurantId,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            MenuItemDto menuItem = menuService.toggleAvailability(id, restaurantId, userId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Menu item availability toggled successfully",
                "menuItem", menuItem
            ));
        } catch (Exception e) {
            log.error("Error toggling menu item availability: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Delete menu item
     * DELETE /api/v1/menu/{id}/restaurant/{restaurantId}
     * Protected: Only ADMIN users
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}/restaurant/{restaurantId}")
    public ResponseEntity<?> deleteMenuItem(
            @PathVariable Long id,
            @PathVariable Long restaurantId,
            Authentication authentication) {
        
        try {
            Long userId = (Long) authentication.getPrincipal();
            menuService.deleteMenuItem(id, restaurantId, userId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Menu item deleted successfully"
            ));
        } catch (Exception e) {
            log.error("Error deleting menu item: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get menu grouped by category
     * GET /api/v1/menu/restaurant/{restaurantId}/grouped-by-category
     */
    @GetMapping("/restaurant/{restaurantId}/grouped-by-category")
    public ResponseEntity<?> getMenuGroupedByCategory(@PathVariable Long restaurantId) {
        try {
            List<CategoryGroupedMenuDto> groupedMenu = menuService.getMenuGroupedByCategory(restaurantId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Menu items grouped by category",
                "categories", groupedMenu,
                "categoryCount", groupedMenu.size(),
                "totalItems", groupedMenu.stream().mapToInt(c -> c.getItemCount()).sum()
            ));
        } catch (Exception e) {
            log.error("Error fetching grouped menu: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search menu items by name
     * GET /api/v1/menu/restaurant/{restaurantId}/search?query=pizza
     */
    @GetMapping("/restaurant/{restaurantId}/search")
    public ResponseEntity<?> searchMenuItems(
            @PathVariable Long restaurantId,
            @RequestParam(value = "query", required = false) String searchQuery) {
        try {
            List<MenuItemDto> results = menuService.searchMenuItems(restaurantId, searchQuery);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Search results",
                "query", searchQuery != null ? searchQuery : "",
                "menuItems", results,
                "count", results.size()
            ));
        } catch (Exception e) {
            log.error("Error searching menu items: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get all categories with item count
     * GET /api/v1/menu/restaurant/{restaurantId}/categories-with-count
     */
    @GetMapping("/restaurant/{restaurantId}/categories-with-count")
    public ResponseEntity<?> getCategoriesWithCount(@PathVariable Long restaurantId) {
        try {
            List<CategoryDto> categories = menuService.getCategoriesWithCount(restaurantId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Categories loaded successfully",
                "categories", categories,
                "count", categories.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching categories: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get items for a specific category
     * GET /api/v1/menu/restaurant/{restaurantId}/category-items/{categoryName}
     */
    @GetMapping("/restaurant/{restaurantId}/category-items/{categoryName}")
    public ResponseEntity<?> getCategoryItems(
            @PathVariable Long restaurantId,
            @PathVariable String categoryName) {
        try {
            CategoryItemsDto categoryItems = menuService.getCategoryItems(restaurantId, categoryName);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Category items loaded successfully",
                "categoryItems", categoryItems
            ));
        } catch (Exception e) {
            log.error("Error fetching category items: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // ===== SEARCH ENDPOINTS =====
    
    /**
     * Search menu items by item name
     * GET /api/v1/menu/search/by-name?restaurantId=1&name=Pizza&page=1&size=10&sortBy=name
     */
    @GetMapping("/search/by-name")
    public ResponseEntity<?> searchByItemName(
            @RequestParam Long restaurantId,
            @RequestParam String name,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByItemName(restaurantId, name, page, size, sortBy);
            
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
            log.error("Error searching menu items by name: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search menu items by category
     * GET /api/v1/menu/search/by-category?restaurantId=1&category=Dessert&page=1&size=10&sortBy=name
     */
    @GetMapping("/search/by-category")
    public ResponseEntity<?> searchByCategory(
            @RequestParam Long restaurantId,
            @RequestParam String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByCategory(restaurantId, category, page, size, sortBy);
            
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
            log.error("Error searching menu items by category: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search menu items by price range
     * GET /api/v1/menu/search/by-price?restaurantId=1&minPrice=50&maxPrice=300&page=1&size=10&sortBy=price_low
     */
    @GetMapping("/search/by-price")
    public ResponseEntity<?> searchByPriceRange(
            @RequestParam Long restaurantId,
            @RequestParam Double minPrice,
            @RequestParam Double maxPrice,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "price_low") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByPriceRange(restaurantId, minPrice, maxPrice, page, size, sortBy);
            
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
            log.error("Error searching menu items by price: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Search menu items by diet type
     * GET /api/v1/menu/search/by-diet?restaurantId=1&diet=VEG&page=1&size=10&sortBy=name
     */
    @GetMapping("/search/by-diet")
    public ResponseEntity<?> searchByDiet(
            @RequestParam Long restaurantId,
            @RequestParam String diet,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByDiet(restaurantId, diet, page, size, sortBy);
            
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
            log.error("Error searching menu items by diet: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Advanced menu search with multiple filters
     * GET /api/v1/menu/search/advanced?restaurantId=1&name=Marg&category=Pizza&minPrice=50&maxPrice=300&diet=VEG&page=1&size=10&sortBy=rating
     */
    @GetMapping("/search/advanced")
    public ResponseEntity<?> advancedSearch(
            @RequestParam Long restaurantId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String diet,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.advancedSearch(
                restaurantId, name, category, minPrice, maxPrice, diet, page, size, sortBy);
            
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
            log.error("Error in advanced menu search: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get all menu items with pagination
     * GET /api/v1/menu/list?restaurantId=1&page=1&size=10&sortBy=name
     */
    @GetMapping("/list")
    public ResponseEntity<?> getAllMenuItems(
            @RequestParam Long restaurantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy) {
        
        try {
            PaginationResponse<MenuItemSearchDTO> response = menuSearchService.getAllMenuItems(restaurantId, page, size, sortBy);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Menu items retrieved successfully",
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
            log.error("Error fetching all menu items: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
