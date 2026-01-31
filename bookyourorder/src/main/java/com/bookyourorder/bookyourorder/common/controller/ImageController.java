package com.bookyourorder.bookyourorder.common.controller;

import com.bookyourorder.bookyourorder.common.entity.Image;
import com.bookyourorder.bookyourorder.common.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${app.api.version}/images")
@Slf4j
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ImageController {
    
    private final ImageService imageService;
    
    /**
     * Upload restaurant image
     * POST /api/v1/images/restaurant/{restaurantId}
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/restaurant/{restaurantId}")
    public ResponseEntity<?> uploadRestaurantImage(
            @PathVariable Long restaurantId,
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "COVER") String imageRole) {
        
        try {
            Image image = imageService.uploadRestaurantImage(restaurantId, file, imageRole);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "success", true,
                    "message", "Restaurant image uploaded successfully",
                    "image", image
                ));
        } catch (Exception e) {
            log.error("Error uploading restaurant image: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Upload menu item image
     * POST /api/v1/images/menu-item/{menuItemId}
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/menu-item/{menuItemId}")
    public ResponseEntity<?> uploadMenuItemImage(
            @PathVariable Long menuItemId,
            @RequestParam MultipartFile file) {
        
        try {
            Image image = imageService.uploadMenuItemImage(menuItemId, file);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                    "success", true,
                    "message", "Menu item image uploaded successfully",
                    "image", image
                ));
        } catch (Exception e) {
            log.error("Error uploading menu item image: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get restaurant images
     * GET /api/v1/images/restaurant/{restaurantId}
     */
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<?> getRestaurantImages(@PathVariable Long restaurantId) {
        try {
            List<Image> images = imageService.getRestaurantImages(restaurantId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "images", images,
                "count", images.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching restaurant images: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get menu images for restaurant
     * GET /api/v1/images/restaurant/{restaurantId}/menu
     */
    @GetMapping("/restaurant/{restaurantId}/menu")
    public ResponseEntity<?> getMenuImages(@PathVariable Long restaurantId) {
        try {
            List<Image> images = imageService.getMenuImagesByRestaurant(restaurantId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "images", images,
                "count", images.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching menu images: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Delete image
     * DELETE /api/v1/images/{imageId}
     */
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{imageId}")
    public ResponseEntity<?> deleteImage(@PathVariable Long imageId) {
        try {
            imageService.deleteImage(imageId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Image deleted successfully"
            ));
        } catch (Exception e) {
            log.error("Error deleting image: ", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get PRIMARY restaurant image (for list views)
     * Returns single LOGO/BANNER/COVER image - optimized for restaurant listing page
     * GET /api/v1/images/restaurant/{restaurantId}/primary
     */
    @GetMapping("/restaurant/{restaurantId}/primary")
    public ResponseEntity<?> getPrimaryRestaurantImage(@PathVariable Long restaurantId) {
        try {
            var imageOpt = imageService.getPrimaryRestaurantImage(restaurantId);
            
            if (imageOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "success", false,
                        "message", "No image found for restaurant"
                    ));
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "image", imageOpt.get()
            ));
        } catch (Exception e) {
            log.error("Error fetching primary restaurant image: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get PRIMARY menu item image (for list views)
     * Returns single first uploaded image - optimized for menu item listing
     * GET /api/v1/images/menu-item/{menuItemId}/primary
     */
    @GetMapping("/menu-item/{menuItemId}/primary")
    public ResponseEntity<?> getPrimaryMenuItemImage(@PathVariable Long menuItemId) {
        try {
            var imageOpt = imageService.getPrimaryMenuItemImage(menuItemId);
            
            if (imageOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                        "success", false,
                        "message", "No image found for menu item"
                    ));
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "image", imageOpt.get()
            ));
        } catch (Exception e) {
            log.error("Error fetching primary menu item image: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    /**
     * Get ALL menu item images (for detail view)
     * Returns all images for a specific menu item
     * GET /api/v1/images/menu-item/{menuItemId}/all
     */
    @GetMapping("/menu-item/{menuItemId}/all")
    public ResponseEntity<?> getAllMenuItemImages(@PathVariable Long menuItemId) {
        try {
            List<Image> images = imageService.getMenuItemImages(menuItemId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "images", images,
                "count", images.size()
            ));
        } catch (Exception e) {
            log.error("Error fetching all menu item images: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
