package com.bookyourorder.bookyourorder.common.service;

import com.bookyourorder.bookyourorder.common.entity.Image;
import com.bookyourorder.bookyourorder.common.repository.ImageRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageOptimizationService {
    
    private final ImageRepository imageRepository;
    
    /**
     * Schedule image optimization (resize, compress, generate thumbnails)
     */
    @Async
    public void scheduleOptimization(Long imageId) {
        try {
            Optional<Image> imageOpt = imageRepository.findById(imageId);
            if (imageOpt.isPresent()) {
                optimizeImage(imageOpt.get());
            }
        } catch (Exception e) {
            log.error("Error scheduling image optimization: ", e);
        }
    }
    
    /**
     * Optimize individual image
     * - Compress to appropriate sizes
     * - Generate thumbnails
     * - Create responsive versions
     */
    @Transactional
    public void optimizeImage(Image image) {
        try {
            log.info("Optimizing image: {} ({})", image.getId(), image.getFileName());
            
            // Generate thumbnail (200x200)
            String thumbUrl = generateThumbnail(image.getUrl());
            image.setThumbUrl(thumbUrl);
            
            // Generate optimized version (1200x800 for display)
            String optimizedUrl = generateOptimizedVersion(image.getUrl());
            image.setOptimizedUrl(optimizedUrl);
            
            // Mark as optimized
            image.setIsOptimized(true);
            imageRepository.save(image);
            
            log.info("Image optimization completed: {}", image.getId());
        } catch (Exception e) {
            log.error("Error optimizing image: ", e);
        }
    }
    
    /**
     * Generate thumbnail - fast, small size for list views
     */
    private String generateThumbnail(String originalUrl) {
        // For local storage: create physical thumbnail file
        // For S3: use AWS image optimization
        // For CDN: use CDN transformation
        
        // Example for ImageKit CDN:
        // https://ik.imagekit.io/your_imagekit_id/path/to/image.jpg?tr=w-200,h-200,c-at
        
        log.debug("Generating thumbnail for: {}", originalUrl);
        return originalUrl + "?tr=w-200,h-200,q-80"; // Cloudinary format
    }
    
    /**
     * Generate optimized version - medium size for display
     */
    private String generateOptimizedVersion(String originalUrl) {
        // Example for Cloudinary:
        // https://res.cloudinary.com/demo/image/upload/w-1200,h-800,c-fill,q-auto/path.jpg
        
        log.debug("Generating optimized version for: {}", originalUrl);
        return originalUrl + "?tr=w-1200,h-800,q-90"; // Cloudinary format
    }
    
    /**
     * Batch optimize unoptimized images (for background processing)
     */
    @Async
    public void batchOptimizeImages() {
        try {
            List<Image> unoptimizedImages = imageRepository.findUnoptimizedImages(100);
            log.info("Batch optimizing {} images", unoptimizedImages.size());
            
            for (Image image : unoptimizedImages) {
                optimizeImage(image);
            }
        } catch (Exception e) {
            log.error("Error in batch image optimization: ", e);
        }
    }
    
    /**
     * Get cache-friendly URL with proper transformations
     */
    public String getResponsiveImageUrl(String baseUrl, ImageSize size) {
        switch (size) {
            case THUMBNAIL:
                return generateThumbnail(baseUrl);
            case MEDIUM:
                return baseUrl + "?tr=w-600,h-400,q-85";
            case LARGE:
                return generateOptimizedVersion(baseUrl);
            case ORIGINAL:
            default:
                return baseUrl;
        }
    }
    
    public enum ImageSize {
        THUMBNAIL(200),
        MEDIUM(600),
        LARGE(1200),
        ORIGINAL(0);
        
        private final int width;
        
        ImageSize(int width) {
            this.width = width;
        }
        
        public int getWidth() {
            return width;
        }
    }
}
