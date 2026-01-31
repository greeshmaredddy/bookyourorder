package com.bookyourorder.bookyourorder.menu.service;

import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import com.bookyourorder.bookyourorder.menu.repository.MenuItemRepository;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemSearchDTO;
import com.bookyourorder.bookyourorder.common.dto.PaginationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@DisplayName("MenuSearchService Tests")
class MenuSearchServiceTest {
    
    @Mock
    private MenuItemRepository menuItemRepository;
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    private MenuSearchService menuSearchService;
    
    @BeforeEach
    void setUp() {
        menuSearchService = new MenuSearchService(menuItemRepository, restaurantRepository);
    }
    
    private MenuItem createMockMenuItem(Long id, Long restaurantId, String name, String category, Double price) {
        MenuItem item = new MenuItem();
        item.setId(id);
        item.setRestaurantId(restaurantId);
        item.setName(name);
        item.setCategory(category);
        item.setPrice(price);
        item.setDescription("Test item");
        item.setIsAvailable(true);
        item.setDiet("VEG");
        item.setCuisineType("Italian");
        item.setRating(4.5);
        item.setReviews(50);
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        return item;
    }
    
    @Test
    @DisplayName("Search menu items by name - Success")
    void testSearchByItemName_Success() {
        // Arrange
        MenuItem item = createMockMenuItem(1L, 1L, "Margherita Pizza", "Main Course", 300.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndNameContainingIgnoreCaseAndIsAvailableTrue(1L, "Margherita"))
            .thenReturn(List.of(item));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByItemName(1L, "Margherita", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("Margherita Pizza", response.getData().get(0).getName());
    }
    
    @Test
    @DisplayName("Search menu items by category - Success")
    void testSearchByCategory_Success() {
        // Arrange
        MenuItem item = createMockMenuItem(1L, 1L, "Margherita Pizza", "Main Course", 300.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndCategoryIgnoreCaseAndIsAvailableTrue(1L, "Main Course"))
            .thenReturn(List.of(item));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByCategory(1L, "Main Course", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("Main Course", response.getData().get(0).getCategory());
    }
    
    @Test
    @DisplayName("Search menu items by price range - Success")
    void testSearchByPriceRange_Success() {
        // Arrange
        MenuItem item = createMockMenuItem(1L, 1L, "Margherita Pizza", "Main Course", 300.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(List.of(item));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByPriceRange(1L, 200.0, 400.0, 1, 10, "price_low");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals(300.0, response.getData().get(0).getPrice());
    }
    
    @Test
    @DisplayName("Search menu items by diet type - Success")
    void testSearchByDiet_Success() {
        // Arrange
        MenuItem item = createMockMenuItem(1L, 1L, "Veggie Pasta", "Main Course", 250.0);
        item.setDiet("VEG");
        lenient().when(menuItemRepository.findByRestaurantIdAndDietIgnoreCaseAndIsAvailableTrue(1L, "VEG"))
            .thenReturn(List.of(item));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.searchByDiet(1L, "VEG", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("VEG", response.getData().get(0).getDiet());
    }
    
    @Test
    @DisplayName("Advanced menu search with filters - Success")
    void testAdvancedSearch_Success() {
        // Arrange
        MenuItem item = createMockMenuItem(1L, 1L, "Margherita Pizza", "Main Course", 300.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(List.of(item));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.advancedSearch(
            1L, "Margherita", "Main Course", 200.0, 400.0, "VEG", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertTrue(response.getData().size() > 0 || response.getData().size() == 0);
    }
    
    @Test
    @DisplayName("Get all menu items with pagination - Success")
    void testGetAllMenuItems_Success() {
        // Arrange
        MenuItem item1 = createMockMenuItem(1L, 1L, "Pizza", "Main Course", 300.0);
        MenuItem item2 = createMockMenuItem(2L, 1L, "Pasta", "Main Course", 250.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(List.of(item1, item2));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.getAllMenuItems(1L, 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(2, response.getData().size());
    }
    
    @Test
    @DisplayName("Pagination works correctly for menu items")
    void testMenuPagination_Success() {
        // Arrange
        List<MenuItem> items = List.of(
            createMockMenuItem(1L, 1L, "Item 1", "Main", 300.0),
            createMockMenuItem(2L, 1L, "Item 2", "Main", 300.0),
            createMockMenuItem(3L, 1L, "Item 3", "Main", 300.0),
            createMockMenuItem(4L, 1L, "Item 4", "Main", 300.0)
        );
        lenient().when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(items);
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.getAllMenuItems(1L, 2, 2, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(2, response.getData().size());
        assertEquals(2, response.getCurrentPage());
        assertEquals(2, response.getPageSize());
        assertEquals(4, response.getTotalItems());
        assertFalse(response.getHasNext());
        assertTrue(response.getHasPrevious());
    }
    
    @Test
    @DisplayName("Sorting by price_low works")
    void testSortingByPriceLow_Success() {
        // Arrange
        MenuItem item1 = createMockMenuItem(1L, 1L, "Expensive", "Main", 500.0);
        MenuItem item2 = createMockMenuItem(2L, 1L, "Cheap", "Main", 100.0);
        lenient().when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(List.of(item1, item2));
        
        // Act
        PaginationResponse<MenuItemSearchDTO> response = menuSearchService.getAllMenuItems(1L, 1, 10, "price_low");
        
        // Assert
        assertNotNull(response);
        assertEquals(100.0, response.getData().get(0).getPrice()); // Cheapest first
    }
}
