package com.bookyourorder.bookyourorder.common.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "images")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Image {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ===== Image Type =====
    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private ImageType imageType; // RESTAURANT, MENU_ITEM
    
    // ===== Entity Reference =====
    @Column(nullable = false)
    private Long entityId; // restaurant_id or menu_item_id
    
    // ===== Storage =====
    @Column(nullable = false, length = 500)
    private String url; // S3 URL or local path
    
    @Column(nullable = false, length = 200)
    private String fileName; // Original file name
    
    @Column(nullable = false, length = 50)
    private String fileSize; // Size in MB
    
    @Column(nullable = false, length = 50)
    private String mimeType; // image/jpeg, image/png
    
    // ===== Purpose/Role =====
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private ImageRole imageRole; // LOGO, BANNER, COVER, PRODUCT_PHOTO
    
    // ===== Metadata =====
    @Column(length = 50)
    private String dimensions; // "1920x1080"
    
    @Column(length = 255)
    private String description; // Image description
    
    @Column(nullable = false)
    private Boolean isOptimized = false; // Whether thumbnail exists
    
    // ===== CDN/Cache Info =====
    @Column(length = 500)
    private String thumbUrl; // Thumbnail URL (if using CDN)
    
    @Column(length = 500)
    private String optimizedUrl; // Optimized version URL
    
    // ===== Status & Tracking =====
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
    
    // ===== Helper Methods =====
    public String getDisplayUrl() {
        return thumbUrl != null ? thumbUrl : url;
    }
    
    public String getOptimizedDisplayUrl() {
        return optimizedUrl != null ? optimizedUrl : url;
    }
}
