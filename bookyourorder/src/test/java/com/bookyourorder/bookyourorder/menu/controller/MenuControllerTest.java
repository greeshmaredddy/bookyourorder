package com.bookyourorder.bookyourorder.menu.controller;

import com.bookyourorder.bookyourorder.menu.dto.CategoryDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryItemsDto;
import com.bookyourorder.bookyourorder.menu.dto.CreateMenuItemRequest;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import com.bookyourorder.bookyourorder.common.dto.PaginationResponse;
import com.bookyourorder.bookyourorder.menu.service.MenuService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class MenuControllerTest {
    
    @Mock
    private MenuService menuService;
    
    @InjectMocks
    private MenuController menuController;
    
    private MenuItemDto menuItemDto;
    private CreateMenuItemRequest createRequest;
    private CategoryDto categoryDto;
    private CategoryItemsDto categoryItemsDto;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Setup MenuItemDto
        menuItemDto = new MenuItemDto();
        menuItemDto.setId(1L);
        menuItemDto.setName("Butter Chicken");
        menuItemDto.setPrice(12.99);
        menuItemDto.setCategory("Main Course");
        menuItemDto.setRestaurantId(1L);
        menuItemDto.setDescription("Creamy butter chicken curry");
        menuItemDto.setIsAvailable(true);
        menuItemDto.setPreparationTimeMinutes(20);
        menuItemDto.setSpicyLevel("MEDIUM");
        menuItemDto.setIsVegetarian(false);
        menuItemDto.setHealthyTip("Rich in protein");
        menuItemDto.setBestTip("Serve with rice");
        menuItemDto.setDiscountPercentage(10.0);
        
        // Setup CreateRequest
        createRequest = new CreateMenuItemRequest();
        createRequest.setName("Butter Chicken");
        createRequest.setPrice(12.99);
        createRequest.setCategory("Main Course");
        createRequest.setRestaurantId(1L);
        
        // Setup CategoryDto
        categoryDto = new CategoryDto("Main Course", 5);
        
        // Setup CategoryItemsDto
        categoryItemsDto = new CategoryItemsDto("Main Course", Arrays.asList(menuItemDto), 1);
    }
    
    @Test
    void testGetMenuItems_Success() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 1L);
        when(menuService.getMenuItemsByRestaurantPaginated(1L, 1, 10, "name"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getMenuItems(1L, 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetAvailableMenuItems_Success() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 1L);
        when(menuService.getAvailableMenuItemsPaginated(1L, 1, 10, "name"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getAvailableMenuItems(1L, 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetCategoriesWithCount_Success() {
        // Arrange
        List<CategoryDto> categories = Arrays.asList(
            new CategoryDto("Main Course", 5),
            new CategoryDto("Appetizers", 3)
        );
        when(menuService.getCategoriesWithCount(1L))
            .thenReturn(categories);
        
        // Act
        var response = menuController.getCategoriesWithCount(1L);
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetCategoryItems_Success() {
        // Arrange
        when(menuService.getCategoryItems(1L, "Main Course"))
            .thenReturn(categoryItemsDto);
        
        // Act
        var response = menuController.getCategoryItems(1L, "Main Course");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testSearchMenuItems_Success() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        when(menuService.searchMenuItems(1L, "Butter"))
            .thenReturn(items);
        
        // Act
        var response = menuController.searchMenuItems(1L, "Butter");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItems_Empty() {
        // Arrange
        PaginationResponse<MenuItemDto> emptyResponse = 
            new PaginationResponse<>(Arrays.asList(), 1, 10, 0L);
        when(menuService.getMenuItemsByRestaurantPaginated(999L, 1, 10, "name"))
            .thenReturn(emptyResponse);
        
        // Act
        var response = menuController.getMenuItems(999L, 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItems_WithDifferentPageSize() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 20, 1L);
        when(menuService.getMenuItemsByRestaurantPaginated(1L, 1, 20, "name"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getMenuItems(1L, 1, 20, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItems_WithPriceSorting() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 1L);
        when(menuService.getMenuItemsByRestaurantPaginated(1L, 1, 10, "price_low"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getMenuItems(1L, 1, 10, "price_low");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetAvailableMenuItems_WithMultiplePage() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 2, 10, 25L);
        when(menuService.getAvailableMenuItemsPaginated(1L, 2, 10, "name"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getAvailableMenuItems(1L, 2, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetAvailableMenuItems_WithRatingSorting() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 1L);
        when(menuService.getAvailableMenuItemsPaginated(1L, 1, 10, "rating"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getAvailableMenuItems(1L, 1, 10, "rating");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItemsByCategory_WithPagination() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 1L);
        when(menuService.getMenuItemsByCategoryPaginated(1L, "Main Course", 1, 10, "name"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getMenuItemsByCategory(1L, "Main Course", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItemsByCategory_WithPriceSorting() {
        // Arrange
        List<MenuItemDto> items = Arrays.asList(menuItemDto);
        PaginationResponse<MenuItemDto> paginatedResponse = 
            new PaginationResponse<>(items, 1, 10, 5L);
        when(menuService.getMenuItemsByCategoryPaginated(1L, "Main Course", 1, 10, "price_high"))
            .thenReturn(paginatedResponse);
        
        // Act
        var response = menuController.getMenuItemsByCategory(1L, "Main Course", 1, 10, "price_high");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
    
    @Test
    void testGetMenuItemsByCategory_Empty() {
        // Arrange
        PaginationResponse<MenuItemDto> emptyResponse = 
            new PaginationResponse<>(Arrays.asList(), 1, 10, 0L);
        when(menuService.getMenuItemsByCategoryPaginated(1L, "NonExistent", 1, 10, "name"))
            .thenReturn(emptyResponse);
        
        // Act
        var response = menuController.getMenuItemsByCategory(1L, "NonExistent", 1, 10, "name");
        
        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
    }
}
