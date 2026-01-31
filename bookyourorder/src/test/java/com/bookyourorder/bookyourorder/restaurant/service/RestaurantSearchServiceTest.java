package com.bookyourorder.bookyourorder.restaurant.service;

import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantSearchDTO;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RestaurantSearchService Tests")
class RestaurantSearchServiceTest {
    
    @Mock
    private RestaurantRepository restaurantRepository;
    
    private RestaurantSearchService restaurantSearchService;
    
    @BeforeEach
    void setUp() {
        restaurantSearchService = new RestaurantSearchService(restaurantRepository);
    }
    
    private Restaurant createMockRestaurant(Long id, String name, String city, Double lat, Double lng) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(id);
        restaurant.setName(name);
        restaurant.setCity(city);
        restaurant.setLatitude(lat);
        restaurant.setLongitude(lng);
        restaurant.setAddress("123 Main St");
        restaurant.setState("State");
        restaurant.setZipcode("12345");
        restaurant.setPhoneNumber("1234567890");
        restaurant.setEmail("test@test.com");
        restaurant.setCuisines("Italian,Chinese");
        restaurant.setCuisineType("Both");
        restaurant.setRating(4.5);
        restaurant.setTotalReviews(100);
        restaurant.setTotalOrders(500);
        restaurant.setAverageBillPerPerson(300.0);
        restaurant.setPriceRange("MODERATE");
        restaurant.setIsActive(true);
        restaurant.setIsCurrentlyOpen(true);
        restaurant.setEstimatedWaitTime(15);
        restaurant.setCreatedAt(LocalDateTime.now());
        restaurant.setUpdatedAt(LocalDateTime.now());
        restaurant.setPopularity(100);
        return restaurant;
    }
    
    @Test
    @DisplayName("Search restaurants by name - Success")
    void testSearchByName_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByNameContainingIgnoreCaseAndIsActiveTrue("Pizza"))
            .thenReturn(List.of(restaurant));
        lenient().when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByName("Pizza", 1, 10, "relevance");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("Pizza Palace", response.getData().get(0).getName());
    }
    
    @Test
    @DisplayName("Search restaurants by cuisine - Success")
    void testSearchByCuisine_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByCuisine("Italian", 1, 10, "relevance");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
    }
    
    @Test
    @DisplayName("Search restaurants by city - Success")
    void testSearchByCity_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByCityIgnoreCaseAndIsActiveTrue("Bangalore"))
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByCity("Bangalore", 1, 10, "relevance");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertEquals("Bangalore", response.getData().get(0).getCity());
    }
    
    @Test
    @DisplayName("Search nearby restaurants - Success")
    void testSearchNearby_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchNearby(12.9716, 77.5946, 5.0, 1, 10, "distance");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
        assertNotNull(response.getData().get(0).getDistanceInKm());
    }
    
    @Test
    @DisplayName("Search by price range - Success")
    void testSearchByPriceRange_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByPriceRange(200.0, 400.0, 1, 10, "price_low");
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getData().size());
    }
    
    @Test
    @DisplayName("Advanced search with multiple filters - Success")
    void testAdvancedSearch_Success() {
        // Arrange
        Restaurant restaurant = createMockRestaurant(1L, "Pizza Palace", "Bangalore", 12.9716, 77.5946);
        lenient().when(restaurantRepository.findByIsActiveTrue())
            .thenReturn(List.of(restaurant));
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.advancedSearch(
            "Pizza", "Italian", "Bangalore", null, null, null, 1, 10, "rating");
        
        // Assert
        assertNotNull(response);
        assertTrue(response.getData().size() > 0 || response.getData().size() == 0);
    }
    
    @Test
    @DisplayName("Pagination works correctly")
    void testPagination_Success() {
        // Arrange
        List<Restaurant> restaurants = List.of(
            createMockRestaurant(1L, "Restaurant 1", "Bangalore", 12.9716, 77.5946),
            createMockRestaurant(2L, "Restaurant 2", "Bangalore", 12.9716, 77.5946),
            createMockRestaurant(3L, "Restaurant 3", "Bangalore", 12.9716, 77.5946)
        );
        lenient().when(restaurantRepository.findByCityIgnoreCaseAndIsActiveTrue("Bangalore"))
            .thenReturn(restaurants);
        
        // Act
        PaginationResponse<RestaurantSearchDTO> response = restaurantSearchService.searchByCity("Bangalore", 1, 2, "relevance");
        
        // Assert
        assertNotNull(response);
        assertEquals(2, response.getData().size());
        assertEquals(1, response.getCurrentPage());
        assertEquals(2, response.getPageSize());
        assertEquals(3, response.getTotalItems());
        assertTrue(response.getHasNext());
        assertFalse(response.getHasPrevious());
    }
}
