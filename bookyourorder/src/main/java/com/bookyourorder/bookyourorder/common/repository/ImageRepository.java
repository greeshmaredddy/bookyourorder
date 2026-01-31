package com.bookyourorder.bookyourorder.common.repository;

import com.bookyourorder.bookyourorder.common.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImageRepository extends JpaRepository<Image, Long> {
    
    // ===== Find by Entity =====
    List<Image> findByEntityIdAndImageType(Long entityId, String imageType);
    
    List<Image> findByEntityId(Long entityId);
    
    // ===== Find by Type and Role =====
    @Query("SELECT i FROM Image i WHERE i.entityId = :entityId AND i.imageType = :imageType AND i.imageRole = :imageRole AND i.isActive = true")
    List<Image> findByEntityAndRole(@Param("entityId") Long entityId, 
                                    @Param("imageType") String imageType,
                                    @Param("imageRole") String imageRole);
    
    // ===== Find Primary Images =====
    Optional<Image> findFirstByEntityIdAndImageTypeAndImageRoleOrderByCreatedAtAsc(
        Long entityId, 
        String imageType, 
        String imageRole
    );
    
    // ===== Find Restaurant Images =====
    @Query("SELECT i FROM Image i WHERE i.entityId = :restaurantId AND i.imageType = 'RESTAURANT' AND i.isActive = true ORDER BY i.imageRole ASC, i.createdAt ASC")
    List<Image> findRestaurantImages(@Param("restaurantId") Long restaurantId);
    
    // ===== Find Menu Item Images =====
    @Query("SELECT i FROM Image i WHERE i.entityId IN (SELECT m.id FROM MenuItem m WHERE m.restaurantId = :restaurantId) AND i.imageType = 'MENU_ITEM' AND i.isActive = true")
    List<Image> findMenuItemImagesByRestaurant(@Param("restaurantId") Long restaurantId);
    
    // ===== Find by File Name =====
    Optional<Image> findByFileName(String fileName);
    
    // ===== Check if Exists =====
    boolean existsByEntityIdAndImageTypeAndImageRole(Long entityId, String imageType, String imageRole);
    
    // ===== Count Images =====
    long countByEntityIdAndImageType(Long entityId, String imageType);
    
    // ===== Find PRIMARY Images (for list views - single image per entity) =====
    /**
     * Get primary restaurant image (LOGO, then BANNER, then COVER)
     * Used for restaurant list views
     */
    @Query("SELECT i FROM Image i WHERE i.entityId = :restaurantId AND i.imageType = 'RESTAURANT' AND i.isActive = true ORDER BY CASE WHEN i.imageRole = 'LOGO' THEN 0 WHEN i.imageRole = 'BANNER' THEN 1 WHEN i.imageRole = 'COVER' THEN 2 ELSE 3 END, i.createdAt ASC LIMIT 1")
    Optional<Image> findPrimaryRestaurantImage(@Param("restaurantId") Long restaurantId);
    
    /**
     * Get primary menu item image (first uploaded PRODUCT_PHOTO)
     * Used for menu item list views
     */
    @Query("SELECT i FROM Image i WHERE i.entityId = :menuItemId AND i.imageType = 'MENU_ITEM' AND i.imageRole = 'PRODUCT_PHOTO' AND i.isActive = true ORDER BY i.createdAt ASC LIMIT 1")
    Optional<Image> findPrimaryMenuItemImage(@Param("menuItemId") Long menuItemId);
    
    // ===== Find Unoptimized Images (for batch processing) =====
    @Query("SELECT i FROM Image i WHERE i.isOptimized = false AND i.isActive = true LIMIT :limit")
    List<Image> findUnoptimizedImages(@Param("limit") int limit);
}
