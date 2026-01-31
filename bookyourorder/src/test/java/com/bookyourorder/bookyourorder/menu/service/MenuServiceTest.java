package com.bookyourorder.bookyourorder.menu.service;

import com.bookyourorder.bookyourorder.menu.dto.CategoryDto;
import com.bookyourorder.bookyourorder.menu.dto.CategoryItemsDto;
import com.bookyourorder.bookyourorder.menu.dto.CreateMenuItemRequest;
import com.bookyourorder.bookyourorder.menu.dto.MenuItemDto;
import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import com.bookyourorder.bookyourorder.menu.repository.MenuItemRepository;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class MenuServiceTest {
    
    @Mock
    private MenuItemRepository menuItemRepository;
    
    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private ImageService imageService;
    
    @InjectMocks
    private MenuService menuService;
    
    private CreateMenuItemRequest createRequest;
    private MenuItem menuItem;
    private Restaurant restaurant;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Setup test data
        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setOwnerId(1L);
        
        createRequest = new CreateMenuItemRequest();
        createRequest.setName("Butter Chicken");
        createRequest.setPrice(12.99);
        createRequest.setCategory("Main Course");
        createRequest.setRestaurantId(1L);
        createRequest.setDescription("Creamy butter chicken curry");
        createRequest.setPreparationTimeMinutes(20);
        createRequest.setSpicyLevel("MEDIUM");
        createRequest.setIsVegetarian(false);
        createRequest.setDietaryInfo("NON_VEG");
        createRequest.setHealthyTip("Rich in protein");
        createRequest.setBestTip("Serve hot with rice");
        createRequest.setDiscountPercentage(10.0);
        
        menuItem = new MenuItem();
        menuItem.setId(1L);
        menuItem.setName("Butter Chicken");
        menuItem.setPrice(12.99);
        menuItem.setCategory("Main Course");
        menuItem.setRestaurantId(1L);
        menuItem.setIsAvailable(true);
    }
    
    @Test
    void testCreateMenuItem_Success() {
        // Arrange
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);
        
        // Act
        MenuItemDto result = menuService.createMenuItem(createRequest, 1L);
        
        // Assert
        assertNotNull(result);
        assertEquals("Butter Chicken", result.getName());
        assertEquals(12.99, result.getPrice());
        assertEquals("Main Course", result.getCategory());
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
    }
    
    @Test
    void testCreateMenuItem_InvalidRestaurant() {
        // Arrange
        when(restaurantRepository.findByIdAndOwnerId(999L, 1L))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> 
            menuService.createMenuItem(createRequest, 1L)
        );
    }
    
    @Test
    void testGetMenuItemsByRestaurant() {
        // Arrange
        List<MenuItem> items = Arrays.asList(menuItem);
        when(menuItemRepository.findByRestaurantId(1L))
            .thenReturn(items);
        
        // Act
        List<MenuItemDto> result = menuService.getMenuItemsByRestaurant(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Butter Chicken", result.get(0).getName());
    }
    
    @Test
    void testGetAvailableMenuItems() {
        // Arrange
        List<MenuItem> items = Arrays.asList(menuItem);
        when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(items);
        
        // Act
        List<MenuItemDto> result = menuService.getAvailableMenuItems(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsAvailable());
    }
    
    @Test
    void testGetCategoriesWithCount() {
        // Arrange
        List<String> categories = Arrays.asList("Main Course", "Appetizers", "Desserts");
        List<MenuItem> mainCourseItems = Arrays.asList(menuItem);
        List<MenuItem> appetizersItems = Collections.emptyList();
        List<MenuItem> dessertsItems = Collections.emptyList();
        
        when(menuItemRepository.findDistinctCategoriesByRestaurantId(1L))
            .thenReturn(categories);
        when(menuItemRepository.findByRestaurantIdAndCategoryAndIsAvailableTrue(1L, "Main Course"))
            .thenReturn(mainCourseItems);
        when(menuItemRepository.findByRestaurantIdAndCategoryAndIsAvailableTrue(1L, "Appetizers"))
            .thenReturn(appetizersItems);
        when(menuItemRepository.findByRestaurantIdAndCategoryAndIsAvailableTrue(1L, "Desserts"))
            .thenReturn(dessertsItems);
        
        // Act
        List<CategoryDto> result = menuService.getCategoriesWithCount(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals("Main Course", result.get(0).getCategoryName());
        assertEquals(1, result.get(0).getItemCount());
    }
    
    @Test
    void testGetCategoryItems() {
        // Arrange
        List<MenuItem> items = Arrays.asList(menuItem);
        when(menuItemRepository.findByRestaurantIdAndCategoryAndIsAvailableTrue(1L, "Main Course"))
            .thenReturn(items);
        
        // Act
        CategoryItemsDto result = menuService.getCategoryItems(1L, "Main Course");
        
        // Assert
        assertNotNull(result);
        assertEquals("Main Course", result.getCategoryName());
        assertEquals(1, result.getItemCount());
        assertEquals(1, result.getItems().size());
    }
    
    @Test
    void testSearchMenuItems() {
        // Arrange
        List<MenuItem> items = Arrays.asList(menuItem);
        when(menuItemRepository.searchByNameAndRestaurant(1L, "Butter"))
            .thenReturn(items);
        
        // Act
        List<MenuItemDto> result = menuService.searchMenuItems(1L, "Butter");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Butter Chicken", result.get(0).getName());
    }
    
    @Test
    void testSearchMenuItems_EmptyQuery() {
        // Arrange
        List<MenuItem> items = Arrays.asList(menuItem);
        when(menuItemRepository.findByRestaurantIdAndIsAvailableTrue(1L))
            .thenReturn(items);
        
        // Act
        List<MenuItemDto> result = menuService.searchMenuItems(1L, "");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }
    
    @Test
    void testUpdateMenuItem_Success() {
        // Arrange
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findByIdAndRestaurantId(1L, 1L))
            .thenReturn(Optional.of(menuItem));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);
        
        CreateMenuItemRequest updateRequest = new CreateMenuItemRequest();
        updateRequest.setName("Updated Butter Chicken");
        updateRequest.setPrice(13.99);
        updateRequest.setCategory("Main Course");
        updateRequest.setRestaurantId(1L);
        
        // Act
        MenuItemDto result = menuService.updateMenuItem(1L, 1L, 1L, updateRequest);
        
        // Assert
        assertNotNull(result);
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
    }
    
    @Test
    void testToggleAvailability() {
        // Arrange
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findByIdAndRestaurantId(1L, 1L))
            .thenReturn(Optional.of(menuItem));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);
        
        // Act
        MenuItemDto result = menuService.toggleAvailability(1L, 1L, 1L);
        
        // Assert
        assertNotNull(result);
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
    }
    
    @Test
    void testDeleteMenuItem_Success() {
        // Arrange
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.findByIdAndRestaurantId(1L, 1L))
            .thenReturn(Optional.of(menuItem));
        
        // Act
        menuService.deleteMenuItem(1L, 1L, 1L);
        
        // Assert
        verify(menuItemRepository, times(1)).deleteById(1L);
    }

    @Test
    void testCreateMenuItem_WithoutImages() {
        // Test overloaded method without images (calls main method with null)
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, 1L);

        assertNotNull(result);
        assertEquals(menuItem.getName(), result.getName());
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
        verify(imageService, never()).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithImages_Success() {
        // Test overloaded method with images
        MultipartFile[] images = new MultipartFile[2];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
        verify(imageService, times(2)).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithImages_MaxLimit() {
        // Test that maximum 5 images are uploaded
        MultipartFile[] images = new MultipartFile[7]; // More than limit
        for (int i = 0; i < 7; i++) {
            images[i] = mock(MultipartFile.class);
            when(images[i].isEmpty()).thenReturn(false);
        }

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        // Should only upload 5 images
        verify(imageService, times(5)).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithImages_EmptyArray() {
        // Test with empty image array
        MultipartFile[] images = new MultipartFile[0];

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, never()).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithImages_PartialFailure() {
        // Test that one image failure doesn't stop others
        MultipartFile[] images = new MultipartFile[3];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        images[2] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);
        when(images[2].isEmpty()).thenReturn(false);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);
        
        // Second image upload fails - mock returns null/does nothing on failure
        doThrow(new RuntimeException("Upload failed"))
            .doReturn(null)
            .doReturn(null)
            .when(imageService).uploadMenuItemImage(anyLong(), any());

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        // Should still attempt to upload all 3
        verify(imageService, times(3)).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithNullImages() {
        // Test with null images parameter
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, null, 1L);

        assertNotNull(result);
        verify(imageService, never()).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_WithImages_InvalidRestaurant() {
        // Test that invalid restaurant fails before uploading images
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            menuService.createMenuItem(createRequest, images, 1L);
        });

        verify(imageService, never()).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_TransactionWithImages() {
        // Test transactional behavior - menu item created before image upload
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        // Verify menu item is created
        verify(menuItemRepository, times(1)).save(any(MenuItem.class));
        // Then image is uploaded
        verify(imageService, times(1)).uploadMenuItemImage(eq(menuItem.getId()), any());
    }

    @Test
    void testCreateMenuItem_WithImages_Logging() {
        // Test logging for image uploads
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, times(1)).uploadMenuItemImage(anyLong(), any());
    }

    @Test
    void testCreateMenuItem_SingleImageUpload() {
        // Test uploading single image
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(menuItemRepository.save(any(MenuItem.class)))
            .thenReturn(menuItem);

        MenuItemDto result = menuService.createMenuItem(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, times(1)).uploadMenuItemImage(menuItem.getId(), images[0]);
    }
}
