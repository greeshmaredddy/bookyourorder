package com.bookyourorder.bookyourorder.common.service;

import com.bookyourorder.bookyourorder.common.entity.Image;
import com.bookyourorder.bookyourorder.common.entity.ImageType;
import com.bookyourorder.bookyourorder.common.entity.ImageRole;
import com.bookyourorder.bookyourorder.common.repository.ImageRepository;
import com.bookyourorder.bookyourorder.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
public class ImageService {
    
    private final ImageRepository imageRepository;
    private final ImageOptimizationService imageOptimizationService;
    
    @Autowired(required = false)
    private S3StorageService s3StorageService; // Optional - for AWS
    
    @Value("${app.storage.type:LOCAL}") // LOCAL, S3, CDN
    private String storageType;
    
    @Value("${app.storage.local.path:/uploads}")
    private String localStoragePath;
    
    @Value("${app.storage.max-file-size:10485760}") // 10MB
    private long maxFileSize;
    
    public ImageService(ImageRepository imageRepository, ImageOptimizationService imageOptimizationService) {
        this.imageRepository = imageRepository;
        this.imageOptimizationService = imageOptimizationService;
    }
    
    /**
     * Upload restaurant image
     */
    @Transactional
    public Image uploadRestaurantImage(Long restaurantId, MultipartFile file, String imageRole) {
        try {
            // Validate file
            validateFile(file);
            
            // Save to storage
            String fileUrl = saveFile(file, "restaurants", restaurantId);
            
            // Create image record
            Image image = new Image();
            image.setImageType(ImageType.RESTAURANT);
            image.setEntityId(restaurantId);
            image.setUrl(fileUrl);
            image.setFileName(file.getOriginalFilename());
            image.setFileSize(formatFileSize(file.getSize()));
            image.setMimeType(file.getContentType());
            image.setImageRole(ImageRole.valueOf(imageRole));
            image.setDimensions("1920x1080"); // Get actual dimensions
            image.setIsActive(true);
            
            Image saved = imageRepository.save(image);
            log.info("Restaurant image uploaded: {} for restaurant: {}", fileUrl, restaurantId);
            
            // Schedule optimization
            imageOptimizationService.scheduleOptimization(saved.getId());
            
            return saved;
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw validation errors
        } catch (Exception e) {
            log.error("Error uploading restaurant image: ", e);
            throw new BusinessException("Failed to upload image: " + e.getMessage(), "IMAGE_UPLOAD_FAILED");
        }
    }
    
    /**
     * Upload menu item image
     */
    @Transactional
    public Image uploadMenuItemImage(Long menuItemId, MultipartFile file) {
        try {
            validateFile(file);
            
            String fileUrl = saveFile(file, "menu", menuItemId);
            
            Image image = new Image();
            image.setImageType(ImageType.MENU_ITEM);
            image.setEntityId(menuItemId);
            image.setUrl(fileUrl);
            image.setFileName(file.getOriginalFilename());
            image.setFileSize(formatFileSize(file.getSize()));
            image.setMimeType(file.getContentType());
            image.setImageRole(ImageRole.PRODUCT_PHOTO);
            image.setIsActive(true);
            
            Image saved = imageRepository.save(image);
            log.info("Menu item image uploaded: {} for item: {}", fileUrl, menuItemId);
            
            imageOptimizationService.scheduleOptimization(saved.getId());
            
            return saved;
        } catch (IllegalArgumentException e) {
            throw e; // Re-throw validation errors
        } catch (Exception e) {
            log.error("Error uploading menu item image: ", e);
            throw new BusinessException("Failed to upload image: " + e.getMessage(), "IMAGE_UPLOAD_FAILED");
        }
    }
    
    /**
     * Get restaurant images
     */
    public List<Image> getRestaurantImages(Long restaurantId) {
        return imageRepository.findRestaurantImages(restaurantId);
    }
    
    /**
     * Get menu images for restaurant
     */
    public List<Image> getMenuImagesByRestaurant(Long restaurantId) {
        return imageRepository.findMenuItemImagesByRestaurant(restaurantId);
    }
    
    /**
     * Get primary image for entity (logo or first menu image)
     */
    public Optional<Image> getPrimaryImage(Long entityId, String imageType, String imageRole) {
        return imageRepository.findFirstByEntityIdAndImageTypeAndImageRoleOrderByCreatedAtAsc(
            entityId, imageType, imageRole
        );
    }
    
    /**
     * Delete image
     */
    @Transactional
    public void deleteImage(Long imageId) {
        Optional<Image> imageOpt = imageRepository.findById(imageId);
        if (imageOpt.isPresent()) {
            Image image = imageOpt.get();
            
            // Delete from storage
            deleteFromStorage(image.getUrl());
            if (image.getThumbUrl() != null) {
                deleteFromStorage(image.getThumbUrl());
            }
            
            // Mark as inactive
            image.setIsActive(false);
            imageRepository.save(image);
            
            log.info("Image deleted: {}", imageId);
        }
    }
    
    /**
     * Save file to appropriate storage
     */
    private String saveFile(MultipartFile file, String category, Long entityId) throws IOException {
        String fileName = generateFileName(file.getOriginalFilename());
        
        switch (storageType.toUpperCase()) {
            case "S3":
                return s3StorageService.uploadFile(file, category, entityId, fileName);
            
            case "CDN":
                return uploadToCDN(file, category, entityId, fileName);
            
            case "LOCAL":
            default:
                return saveToLocalStorage(file, category, entityId, fileName);
        }
    }
    
    /**
     * Save to local file system
     */
    private String saveToLocalStorage(MultipartFile file, String category, Long entityId, String fileName) throws IOException {
        Path path = Paths.get(localStoragePath, category, entityId.toString());
        Files.createDirectories(path);
        
        Path filePath = path.resolve(fileName);
        file.transferTo(filePath.toFile());
        
        return "/uploads/" + category + "/" + entityId + "/" + fileName;
    }
    
    /**
     * Upload to CDN (Cloudinary/ImageKit)
     */
    private String uploadToCDN(MultipartFile file, String category, Long entityId, String fileName) {
        // Implementation for Cloudinary/ImageKit
        // This would call their API
        log.info("Uploading to CDN: {} for entity: {}", fileName, entityId);
        return "https://cdn.example.com/" + category + "/" + entityId + "/" + fileName;
    }
    
    /**
     * Delete from storage
     */
    private void deleteFromStorage(String fileUrl) {
        try {
            switch (storageType.toUpperCase()) {
                case "S3":
                    s3StorageService.deleteFile(fileUrl);
                    break;
                
                case "CDN":
                    deletFromCDN(fileUrl);
                    break;
                
                case "LOCAL":
                default:
                    deleteFromLocal(fileUrl);
                    break;
            }
        } catch (Exception e) {
            log.warn("Failed to delete file from storage: {}", fileUrl, e);
        }
    }
    
    private void deleteFromLocal(String fileUrl) throws IOException {
        String filePath = fileUrl.replace("/uploads/", localStoragePath + "/");
        Files.deleteIfExists(Paths.get(filePath));
    }
    
    private void deletFromCDN(String fileUrl) {
        // CDN deletion logic
    }
    
    /**
     * Validate uploaded file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum: " + maxFileSize);
        }
        
        String contentType = file.getContentType();
        if (!isValidImageType(contentType)) {
            throw new IllegalArgumentException("Invalid image type: " + contentType);
        }
    }
    
    private boolean isValidImageType(String contentType) {
        return contentType != null && (
            contentType.equals("image/jpeg") ||
            contentType.equals("image/png") ||
            contentType.equals("image/webp") ||
            contentType.equals("image/gif")
        );
    }
    
    /**
     * Generate unique file name
     */
    private String generateFileName(String originalFileName) {
        String ext = originalFileName.substring(originalFileName.lastIndexOf("."));
        return UUID.randomUUID().toString() + ext;
    }
    
    /**
     * Format file size
     */
    private String formatFileSize(long bytes) {
        if (bytes <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB"};
        int digitGroups = (int) (Math.log10(bytes) / Math.log10(1024));
        return String.format("%.2f %s", bytes / Math.pow(1024, digitGroups), units[digitGroups]);
    }
    
    /**
     * Get cache-friendly image URL with optimization
     */
    public String getOptimizedImageUrl(Long imageId) {
        Optional<Image> imageOpt = imageRepository.findById(imageId);
        return imageOpt.map(Image::getOptimizedDisplayUrl).orElse(null);
    }
    
    /**
     * Get PRIMARY restaurant image (for list views)
     * Priority: LOGO > BANNER > COVER
     * Falls back to any available image
     */
    public Optional<Image> getPrimaryRestaurantImage(Long restaurantId) {
        Optional<Image> primaryImage = imageRepository.findPrimaryRestaurantImage(restaurantId);
        if (primaryImage.isPresent()) {
            log.debug("Primary restaurant image found for restaurant: {}", restaurantId);
            return primaryImage;
        }
        
        // Fallback: return first available image
        List<Image> allImages = imageRepository.findRestaurantImages(restaurantId);
        if (!allImages.isEmpty()) {
            log.debug("Fallback image used for restaurant: {}", restaurantId);
            return Optional.of(allImages.get(0));
        }
        
        log.debug("No restaurant image found for restaurant: {}", restaurantId);
        return Optional.empty();
    }
    
    /**
     * Get PRIMARY menu item image (for list views)
     * Returns first uploaded PRODUCT_PHOTO
     * Falls back to any available image
     */
    public Optional<Image> getPrimaryMenuItemImage(Long menuItemId) {
        Optional<Image> primaryImage = imageRepository.findPrimaryMenuItemImage(menuItemId);
        if (primaryImage.isPresent()) {
            log.debug("Primary menu item image found for item: {}", menuItemId);
            return primaryImage;
        }
        
        // Fallback: return first available image for this menu item
        List<Image> allImages = imageRepository.findByEntityIdAndImageType(menuItemId, "MENU_ITEM");
        if (!allImages.isEmpty()) {
            log.debug("Fallback image used for menu item: {}", menuItemId);
            return Optional.of(allImages.get(0));
        }
        
        log.debug("No menu item image found for item: {}", menuItemId);
        return Optional.empty();
    }
    
    /**
     * Get ALL images for a menu item (for detail view)
     */
    public List<Image> getMenuItemImages(Long menuItemId) {
        log.debug("Fetching all images for menu item: {}", menuItemId);
        return imageRepository.findByEntityIdAndImageType(menuItemId, "MENU_ITEM");
    }
}
