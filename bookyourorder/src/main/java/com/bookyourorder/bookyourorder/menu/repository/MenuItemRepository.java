package com.bookyourorder.bookyourorder.menu.repository;

import com.bookyourorder.bookyourorder.menu.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    
    /**
     * Find all menu items by restaurant ID
     */
    List<MenuItem> findByRestaurantId(Long restaurantId);
    
    /**
     * Find all available menu items for a restaurant
     */
    List<MenuItem> findByRestaurantIdAndIsAvailableTrue(Long restaurantId);
    
    /**
     * Find menu item by ID and restaurant ID (to verify ownership)
     */
    Optional<MenuItem> findByIdAndRestaurantId(Long id, Long restaurantId);
    
    /**
     * Find menu items by category in a restaurant
     */
    List<MenuItem> findByRestaurantIdAndCategory(Long restaurantId, String category);
    
    /**
     * Get all distinct categories for a restaurant
     */
    @Query("SELECT DISTINCT m.category FROM MenuItem m WHERE m.restaurantId = :restaurantId AND m.isAvailable = true ORDER BY m.category ASC")
    List<String> findDistinctCategoriesByRestaurantId(@Param("restaurantId") Long restaurantId);
    
    /**
     * Search menu items by name in a restaurant
     */
    @Query("SELECT m FROM MenuItem m WHERE m.restaurantId = :restaurantId AND LOWER(m.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) AND m.isAvailable = true ORDER BY m.name ASC")
    List<MenuItem> searchByNameAndRestaurant(@Param("restaurantId") Long restaurantId, @Param("searchTerm") String searchTerm);
    
    /**
     * Search menu items by category in a restaurant
     */
    List<MenuItem> findByRestaurantIdAndCategoryAndIsAvailableTrue(Long restaurantId, String category);
    
    /**
     * Search menu items by name (case-insensitive, containing)
     */
    List<MenuItem> findByRestaurantIdAndNameContainingIgnoreCaseAndIsAvailableTrue(Long restaurantId, String name);
    
    /**
     * Search menu items by category (case-insensitive)
     */
    List<MenuItem> findByRestaurantIdAndCategoryIgnoreCaseAndIsAvailableTrue(Long restaurantId, String category);
    
    /**
     * Search menu items by diet type (case-insensitive)
     */
    List<MenuItem> findByRestaurantIdAndDietIgnoreCaseAndIsAvailableTrue(Long restaurantId, String diet);
}
