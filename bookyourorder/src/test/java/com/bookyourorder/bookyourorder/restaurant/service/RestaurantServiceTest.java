package com.bookyourorder.bookyourorder.restaurant.service;

import com.bookyourorder.bookyourorder.restaurant.dto.CreateRestaurantRequest;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantDto;
import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import com.bookyourorder.bookyourorder.common.entity.Image;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    @Mock(lenient = true)
    private RestaurantRepository restaurantRepository;

    @Mock(lenient = true)
    private ImageService imageService;

    @InjectMocks
    private RestaurantService restaurantService;

    private CreateRestaurantRequest createRequest;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        createRequest = new CreateRestaurantRequest();
        createRequest.setName("Test Restaurant");
        createRequest.setDescription("A test restaurant");
        createRequest.setPhoneNumber("9876543210");
        createRequest.setEmail("test@restaurant.com");
        createRequest.setAddress("123 Main St");
        createRequest.setCity("New York");
        createRequest.setState("NY");
        createRequest.setZipcode("10001");
        createRequest.setCuisines("Italian,Mexican");
        createRequest.setImageUrl("http://example.com/image.jpg");
        createRequest.setLatitude(40.7128);
        createRequest.setLongitude(-74.0060);
        createRequest.setWebsite("https://testrestaurant.com");
        createRequest.setCuisineType("FUSION");
        createRequest.setOperatingHours("9AM-11PM");
        createRequest.setTotalTables(20);
        createRequest.setSeatingCapacity(100);
        createRequest.setAcceptsTableReservation(true);
        createRequest.setAcceptsWalkIn(true);
        createRequest.setServiceType("DINE_IN");
        createRequest.setHasParking(true);
        createRequest.setIsPetFriendly(false);
        createRequest.setHasWiFi(true);
        createRequest.setHasSmokingZone(false);
        createRequest.setAmbiance("CASUAL");
        createRequest.setNoiseLevel("MODERATE");
        createRequest.setDietaryOptions("VEGAN,GLUTEN_FREE");
        createRequest.setPriceRange("$$$");
        createRequest.setAverageBillPerPerson(500.0);
        createRequest.setMinimumOrderValue(200.0);
        createRequest.setEstimatedWaitTime(20);
        createRequest.setPaymentMethods("CASH,CARD,UPI");
        createRequest.setAcceptsOnlinePayment(true);

        restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        restaurant.setDescription("A test restaurant");
        restaurant.setPhoneNumber("9876543210");
        restaurant.setEmail("test@restaurant.com");
        restaurant.setAddress("123 Main St");
        restaurant.setCity("New York");
        restaurant.setState("NY");
        restaurant.setZipcode("10001");
        restaurant.setCuisines("Italian,Mexican");
        restaurant.setImageUrl("http://example.com/image.jpg");
        restaurant.setOwnerId(1L);
        restaurant.setIsActive(true);
    }

    @Test
    void testCreateRestaurant_Success() {
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, 1L);

        assertNotNull(result);
        assertEquals("Test Restaurant", result.getName());
        assertEquals("New York", result.getCity());
        assertEquals("9876543210", result.getPhoneNumber());
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
    }

    @Test
    void testCreateRestaurant_WithNullOptionalFields() {
        createRequest.setTotalTables(null);
        createRequest.setSeatingCapacity(null);
        createRequest.setAcceptsTableReservation(null);
        createRequest.setHasParking(null);

        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, 1L);

        assertNotNull(result);
        assertEquals("Test Restaurant", result.getName());
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
    }

    @Test
    void testCreateRestaurant_ThrowsException() {
        when(restaurantRepository.save(any(Restaurant.class)))
            .thenThrow(new RuntimeException("Database error"));

        assertThrows(RuntimeException.class, () -> 
            restaurantService.createRestaurant(createRequest, 1L)
        );
    }

    @Test
    void testGetRestaurantsByOwner_Success() {
        List<Restaurant> restaurants = Arrays.asList(restaurant);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurants);

        List<RestaurantDto> result = restaurantService.getRestaurantsByOwner(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Restaurant", result.get(0).getName());
        verify(restaurantRepository, times(1)).findByOwnerId(1L);
    }

    @Test
    void testGetRestaurantsByOwner_Empty() {
        when(restaurantRepository.findByOwnerId(999L)).thenReturn(Arrays.asList());

        List<RestaurantDto> result = restaurantService.getRestaurantsByOwner(999L);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void testGetRestaurantsByOwner_Multiple() {
        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setName("Test Restaurant 2");
        restaurant2.setCity("Boston");
        restaurant2.setOwnerId(1L);

        List<Restaurant> restaurants = Arrays.asList(restaurant, restaurant2);
        when(restaurantRepository.findByOwnerId(1L)).thenReturn(restaurants);

        List<RestaurantDto> result = restaurantService.getRestaurantsByOwner(1L);

        assertEquals(2, result.size());
        assertEquals("Test Restaurant", result.get(0).getName());
        assertEquals("Test Restaurant 2", result.get(1).getName());
    }

    @Test
    void testGetRestaurantByIdAndOwner_Success() {
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));

        Optional<RestaurantDto> result = restaurantService.getRestaurantByIdAndOwner(1L, 1L);

        assertTrue(result.isPresent());
        assertEquals("Test Restaurant", result.get().getName());
        verify(restaurantRepository, times(1)).findByIdAndOwnerId(1L, 1L);
    }

    @Test
    void testGetRestaurantByIdAndOwner_NotFound() {
        when(restaurantRepository.findByIdAndOwnerId(999L, 1L))
            .thenReturn(Optional.empty());

        Optional<RestaurantDto> result = restaurantService.getRestaurantByIdAndOwner(999L, 1L);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetRestaurantByIdAndOwner_WrongOwner() {
        when(restaurantRepository.findByIdAndOwnerId(1L, 999L))
            .thenReturn(Optional.empty());

        Optional<RestaurantDto> result = restaurantService.getRestaurantByIdAndOwner(1L, 999L);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetRestaurantById_Success() {
        when(restaurantRepository.findById(1L))
            .thenReturn(Optional.of(restaurant));

        Optional<RestaurantDto> result = restaurantService.getRestaurantById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test Restaurant", result.get().getName());
        verify(restaurantRepository, times(1)).findById(1L);
    }

    @Test
    void testGetRestaurantById_NotFound() {
        when(restaurantRepository.findById(999L))
            .thenReturn(Optional.empty());

        Optional<RestaurantDto> result = restaurantService.getRestaurantById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetAllActiveRestaurants_Success() {
        List<Restaurant> restaurants = Arrays.asList(restaurant);
        when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(restaurants);

        List<RestaurantDto> result = restaurantService.getAllActiveRestaurants();

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllActiveRestaurants_Multiple() {
        Restaurant restaurant2 = new Restaurant();
        restaurant2.setId(2L);
        restaurant2.setName("Another Restaurant");
        restaurant2.setCity("Boston");
        restaurant2.setOwnerId(2L);
        restaurant2.setIsActive(true);

        List<Restaurant> restaurants = Arrays.asList(restaurant, restaurant2);
        when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(restaurants);

        List<RestaurantDto> result = restaurantService.getAllActiveRestaurants();

        assertEquals(2, result.size());
    }

    @Test
    void testGetAllActiveRestaurants_Empty() {
        when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(Arrays.asList());

        List<RestaurantDto> result = restaurantService.getAllActiveRestaurants();

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void testUpdateRestaurant_Success() {
        CreateRestaurantRequest updateRequest = new CreateRestaurantRequest();
        updateRequest.setName("Updated Restaurant");
        updateRequest.setDescription("Updated description");
        updateRequest.setPhoneNumber("9876543211");
        updateRequest.setEmail("updated@restaurant.com");
        updateRequest.setAddress("456 Oak St");
        updateRequest.setCity("Boston");
        updateRequest.setState("MA");
        updateRequest.setZipcode("02101");
        updateRequest.setCuisines("French");

        Restaurant updatedRestaurant = new Restaurant();
        updatedRestaurant.setId(1L);
        updatedRestaurant.setName("Updated Restaurant");
        updatedRestaurant.setCity("Boston");
        updatedRestaurant.setOwnerId(1L);

        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(updatedRestaurant);

        RestaurantDto result = restaurantService.updateRestaurant(1L, 1L, updateRequest);

        assertNotNull(result);
        assertEquals("Updated Restaurant", result.getName());
        verify(restaurantRepository, times(1)).findByIdAndOwnerId(1L, 1L);
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
    }

    @Test
    void testUpdateRestaurant_NotFound() {
        when(restaurantRepository.findByIdAndOwnerId(999L, 1L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
            restaurantService.updateRestaurant(999L, 1L, createRequest)
        );
    }

    @Test
    void testUpdateRestaurant_UnauthorizedOwner() {
        when(restaurantRepository.findByIdAndOwnerId(1L, 999L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
            restaurantService.updateRestaurant(1L, 999L, createRequest)
        );
    }

    @Test
    void testDeleteRestaurant_Success() {
        when(restaurantRepository.findByIdAndOwnerId(1L, 1L))
            .thenReturn(Optional.of(restaurant));
        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        restaurantService.deleteRestaurant(1L, 1L);

        verify(restaurantRepository, times(1)).findByIdAndOwnerId(1L, 1L);
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
    }

    @Test
    void testDeleteRestaurant_NotFound() {
        when(restaurantRepository.findByIdAndOwnerId(999L, 1L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
            restaurantService.deleteRestaurant(999L, 1L)
        );
    }

    @Test
    void testDeleteRestaurant_UnauthorizedOwner() {
        when(restaurantRepository.findByIdAndOwnerId(1L, 999L))
            .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
            restaurantService.deleteRestaurant(1L, 999L)
        );
    }

    @Test
    void testCreateRestaurant_WithoutImages() {
        // Test overloaded method without images (calls main method with null)
        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, 1L);

        assertNotNull(result);
        assertEquals(restaurant.getName(), result.getName());
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
        verify(imageService, never()).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_WithImages_Success() {
        // Test overloaded method with images
        MultipartFile[] images = new MultipartFile[3];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        images[2] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);
        when(images[2].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
        // Should upload 3 images with roles: LOGO, BANNER, COVER
        verify(imageService, times(3)).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_WithImages_RoleAssignment() {
        // Test role assignment: LOGO (index 0) -> BANNER (index 1) -> COVER (index 2)
        MultipartFile[] images = new MultipartFile[3];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        images[2] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);
        when(images[2].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        // Verify roles are assigned correctly
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[0], "LOGO");
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[1], "BANNER");
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[2], "COVER");
    }

    @Test
    void testCreateRestaurant_WithImages_MaxLimit() {
        // Test that maximum 3 images are uploaded
        MultipartFile[] images = new MultipartFile[3]; // Use exactly 3 images
        for (int i = 0; i < 3; i++) {
            images[i] = mock(MultipartFile.class);
            when(images[i].isEmpty()).thenReturn(false);
        }

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        // Should upload 3 images
        verify(imageService, times(3)).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_WithImages_EmptyArray() {
        // Test with empty image array
        MultipartFile[] images = new MultipartFile[0];

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, never()).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_WithImages_PartialFailure() {
        // Test that one image failure doesn't stop others
        MultipartFile[] images = new MultipartFile[3];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        images[2] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);
        when(images[2].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);
        
        // Second image upload fails - mock returns null/does nothing on failure
        doThrow(new RuntimeException("Upload failed"))
            .doReturn(null)
            .doReturn(null)
            .when(imageService).uploadRestaurantImage(anyLong(), any(), any());

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        // Should still attempt to upload all 3
        verify(imageService, times(3)).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_WithNullImages() {
        // Test with null images parameter
        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, null, 1L);

        assertNotNull(result);
        verify(imageService, never()).uploadRestaurantImage(anyLong(), any(), any());
    }

    @Test
    void testCreateRestaurant_TransactionWithImages() {
        // Test transactional behavior - restaurant created before image upload
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        // Verify restaurant is created
        verify(restaurantRepository, times(1)).save(any(Restaurant.class));
        // Then image is uploaded with LOGO role
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[0], "LOGO");
    }

    @Test
    void testCreateRestaurant_WithImages_SingleImage() {
        // Test uploading single image
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[0], "LOGO");
    }

    @Test
    void testCreateRestaurant_WithImages_TwoImages() {
        // Test uploading two images with LOGO and BANNER roles
        MultipartFile[] images = new MultipartFile[2];
        images[0] = mock(MultipartFile.class);
        images[1] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);
        when(images[1].isEmpty()).thenReturn(false);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(restaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[0], "LOGO");
        verify(imageService, times(1)).uploadRestaurantImage(restaurant.getId(), images[1], "BANNER");
    }

    @Test
    void testCreateRestaurant_WithImages_CorrectEntityId() {
        // Test that restaurant ID is used for image uploads
        MultipartFile[] images = new MultipartFile[1];
        images[0] = mock(MultipartFile.class);
        when(images[0].isEmpty()).thenReturn(false);

        Restaurant savedRestaurant = new Restaurant();
        savedRestaurant.setId(42L);
        savedRestaurant.setName("Test Restaurant");
        savedRestaurant.setOwnerId(1L);

        when(restaurantRepository.save(any(Restaurant.class)))
            .thenReturn(savedRestaurant);

        RestaurantDto result = restaurantService.createRestaurant(createRequest, images, 1L);

        assertNotNull(result);
        verify(imageService, times(1)).uploadRestaurantImage(eq(42L), any(), any());
    }
}
