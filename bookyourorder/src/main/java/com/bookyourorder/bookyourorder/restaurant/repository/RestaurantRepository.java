package com.bookyourorder.bookyourorder.restaurant.repository;

import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    
    /**
     * Find all restaurants by owner ID
     */
    List<Restaurant> findByOwnerId(Long ownerId);
    
    /**
     * Find restaurant by ID and owner ID (to verify ownership)
     */
    Optional<Restaurant> findByIdAndOwnerId(Long id, Long ownerId);
    
    /**
     * Find all active restaurants
     */
    List<Restaurant> findByIsActiveTrue();
    
    /**
     * Find restaurant by name
     */
    Optional<Restaurant> findByName(String name);
    
    /**
     * Search restaurants by name containing (case-insensitive)
     */
    List<Restaurant> findByNameContainingIgnoreCaseAndIsActiveTrue(String name);
    
    /**
     * Search restaurants by city (case-insensitive)
     */
    List<Restaurant> findByCityIgnoreCaseAndIsActiveTrue(String city);
}
