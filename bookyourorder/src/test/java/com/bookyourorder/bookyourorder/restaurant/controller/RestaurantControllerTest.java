package com.bookyourorder.bookyourorder.restaurant.controller;

import com.bookyourorder.bookyourorder.restaurant.dto.CreateRestaurantRequest;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantDto;
import com.bookyourorder.bookyourorder.restaurant.dto.RestaurantSearchDTO;
import com.bookyourorder.bookyourorder.restaurant.service.RestaurantService;
import com.bookyourorder.bookyourorder.restaurant.service.RestaurantSearchService;
import com.bookyourorder.bookyourorder.common.dto.PaginationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RestaurantControllerTest {

    @Mock(lenient = true)
    private RestaurantService restaurantService;

    @Mock(lenient = true)
    private RestaurantSearchService restaurantSearchService;

    @Mock(lenient = true)
    private Authentication authentication;

    @InjectMocks
    private RestaurantController restaurantController;

    private CreateRestaurantRequest createRequest;
    private RestaurantDto restaurantDto;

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

        restaurantDto = new RestaurantDto();
        restaurantDto.setId(1L);
        restaurantDto.setName("Test Restaurant");
        restaurantDto.setDescription("A test restaurant");
        restaurantDto.setCity("New York");
        restaurantDto.setPhoneNumber("9876543210");
    }

    @Test
    void testCreateRestaurant_Success() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(1L);
        when(restaurantService.createRestaurant(any(CreateRestaurantRequest.class), nullable(MultipartFile[].class), eq(1L)))
            .thenReturn(restaurantDto);

        ResponseEntity<?> response = restaurantController.createRestaurant(createRequest, null, authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals("Restaurant created successfully", body.get("message"));
    }

    @Test
    void testGetMyRestaurants_Success() {
        List<RestaurantDto> restaurants = Arrays.asList(restaurantDto);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(1L);
        when(restaurantService.getRestaurantsByOwner(1L)).thenReturn(restaurants);

        ResponseEntity<?> response = restaurantController.getMyRestaurants(authentication);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals(1, body.get("count"));
    }

    @Test
    void testGetMyRestaurants_Empty() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(1L);
        when(restaurantService.getRestaurantsByOwner(1L)).thenReturn(Arrays.asList());

        ResponseEntity<?> response = restaurantController.getMyRestaurants(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals(0, body.get("count"));
    }

    @Test
    void testGetRestaurant_Success() {
        when(restaurantService.getRestaurantById(1L)).thenReturn(Optional.of(restaurantDto));

        ResponseEntity<?> response = restaurantController.getRestaurant(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertNotNull(body.get("restaurant"));
    }

    @Test
    void testGetRestaurant_NotFound() {
        when(restaurantService.getRestaurantById(999L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = restaurantController.getRestaurant(999L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertFalse((Boolean) body.get("success"));
    }

    @Test
    void testGetAllActiveRestaurants_Success() {
        List<RestaurantDto> restaurants = Arrays.asList(restaurantDto);
        when(restaurantService.getAllActiveRestaurants()).thenReturn(restaurants);

        ResponseEntity<?> response = restaurantController.getAllActiveRestaurants();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
        assertEquals(1, body.get("count"));
    }

    @Test
    void testUpdateRestaurant_Success() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(1L);
        when(restaurantService.updateRestaurant(eq(1L), eq(1L), any(CreateRestaurantRequest.class)))
            .thenReturn(restaurantDto);

        ResponseEntity<?> response = restaurantController.updateRestaurant(1L, createRequest, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
    }

    @Test
    void testDeleteRestaurant_Success() {
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(1L);
        doNothing().when(restaurantService).deleteRestaurant(1L, 1L);

        ResponseEntity<?> response = restaurantController.deleteRestaurant(1L, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
    }

    @Test
    void testSearchByName_Success() {
        RestaurantSearchDTO searchDto = new RestaurantSearchDTO();
        searchDto.setId(1L);
        searchDto.setName("Test Restaurant");
        PaginationResponse<RestaurantSearchDTO> paginatedResponse = 
            new PaginationResponse<>(Arrays.asList(searchDto), 1, 10, 1L);
        when(restaurantSearchService.searchByName("Test", 1, 10, "relevance"))
            .thenReturn(paginatedResponse);

        ResponseEntity<?> response = restaurantController.searchByName("Test", 1, 10, "relevance");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
    }

    @Test
    void testSearchByCuisine_Success() {
        RestaurantSearchDTO searchDto = new RestaurantSearchDTO();
        searchDto.setId(1L);
        searchDto.setName("Test Restaurant");
        PaginationResponse<RestaurantSearchDTO> paginatedResponse = 
            new PaginationResponse<>(Arrays.asList(searchDto), 1, 10, 1L);
        when(restaurantSearchService.searchByCuisine("Italian", 1, 10, "rating"))
            .thenReturn(paginatedResponse);

        ResponseEntity<?> response = restaurantController.searchByCuisine("Italian", 1, 10, "rating");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertTrue((Boolean) body.get("success"));
    }
}
