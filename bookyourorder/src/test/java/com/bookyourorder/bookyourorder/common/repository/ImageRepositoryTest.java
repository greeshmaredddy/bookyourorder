package com.bookyourorder.bookyourorder.common.repository;

import com.bookyourorder.bookyourorder.common.entity.Image;
import com.bookyourorder.bookyourorder.common.entity.ImageRole;
import com.bookyourorder.bookyourorder.common.entity.ImageType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class ImageRepositoryTest {
    
    @Autowired
    private ImageRepository imageRepository;
    
    private Long restaurantId = 1L;
    private Long menuItemId = 1L;
    
    @BeforeEach
    public void setUp() {
        imageRepository.deleteAll();
    }
    
    private Image createTestImage(ImageRole role, ImageType type, Long entityId) {
        Image image = new Image();
        image.setImageRole(role);
        image.setImageType(type);
        image.setEntityId(entityId);
        image.setFileName("test_" + System.currentTimeMillis() + ".jpg");
        image.setUrl("https://s3.amazonaws.com/images/" + image.getFileName());
        image.setFileSize("512");
        image.setMimeType("image/jpeg");
        image.setDimensions("800x600");
        image.setDescription("Test image");
        image.setIsOptimized(false);
        return imageRepository.save(image);
    }
    
    @Test
    public void testCreateRestaurantLogo() {
        Image image = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        
        assertNotNull(image.getId());
        assertEquals(ImageRole.LOGO, image.getImageRole());
        assertEquals(ImageType.RESTAURANT, image.getImageType());
    }
    
    @Test
    public void testCreateMenuItemImage() {
        Image image = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        image.setEntityId(menuItemId);
        imageRepository.save(image);
        
        Optional<Image> retrieved = imageRepository.findById(image.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(ImageRole.PRODUCT_PHOTO, retrieved.get().getImageRole());
        assertEquals(ImageType.MENU_ITEM, retrieved.get().getImageType());
    }
    
    @Test
    public void testImageUploadMultipleFormats() {
        Image logoImage = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        Image bannerImage = createTestImage(ImageRole.BANNER, ImageType.RESTAURANT, restaurantId);
        Image coverImage = createTestImage(ImageRole.COVER, ImageType.RESTAURANT, restaurantId);
        Image productImage = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        
        List<Image> images = imageRepository.findAll();
        assertEquals(4, images.size());
    }
    
    @Test
    public void testImageRoleVariations() {
        createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        createTestImage(ImageRole.BANNER, ImageType.RESTAURANT, restaurantId);
        createTestImage(ImageRole.COVER, ImageType.RESTAURANT, restaurantId);
        createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        createTestImage(ImageRole.GALLERY, ImageType.RESTAURANT, restaurantId);
        
        List<Image> allImages = imageRepository.findAll();
        assertEquals(5, allImages.size());
    }
    
    @Test
    public void testImageMetadata() {
        Image image = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        
        assertEquals(ImageType.MENU_ITEM, image.getImageType());
        assertEquals(ImageRole.PRODUCT_PHOTO, image.getImageRole());
        assertEquals("512", image.getFileSize());
        assertEquals("image/jpeg", image.getMimeType());
        assertEquals("800x600", image.getDimensions());
        assertEquals("Test image", image.getDescription());
    }
    
    @Test
    public void testImageUrl() {
        Image image = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        
        Optional<Image> retrieved = imageRepository.findById(image.getId());
        assertTrue(retrieved.isPresent());
        assertNotNull(retrieved.get().getUrl());
        assertTrue(retrieved.get().getUrl().contains("s3.amazonaws.com"));
    }
    
    @Test
    public void testImageOptimizationFlag() {
        Image image = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        image.setIsOptimized(false);
        imageRepository.save(image);
        
        Optional<Image> retrieved = imageRepository.findById(image.getId());
        assertTrue(retrieved.isPresent());
        assertFalse(retrieved.get().getIsOptimized());
        
        retrieved.get().setIsOptimized(true);
        imageRepository.save(retrieved.get());
        
        retrieved = imageRepository.findById(image.getId());
        assertTrue(retrieved.get().getIsOptimized());
    }
    
    @Test
    public void testImageWithThumbnail() {
        Image image = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        image.setThumbUrl("https://s3.amazonaws.com/restaurants/1/logo_thumb.jpg");
        imageRepository.save(image);
        
        Optional<Image> retrieved = imageRepository.findById(image.getId());
        assertTrue(retrieved.isPresent());
        assertNotNull(retrieved.get().getThumbUrl());
    }
    
    @Test
    public void testMultipleImagesForEntity() {
        Image image1 = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        Image image2 = createTestImage(ImageRole.BANNER, ImageType.RESTAURANT, restaurantId);
        Image image3 = createTestImage(ImageRole.GALLERY, ImageType.RESTAURANT, restaurantId);
        
        List<Image> images = imageRepository.findAll();
        assertEquals(3, images.size());
    }
    
    @Test
    public void testImageDelete() {
        Image image = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        Long imageId = image.getId();
        
        Optional<Image> found = imageRepository.findById(imageId);
        assertTrue(found.isPresent());
        
        imageRepository.deleteById(imageId);
        
        found = imageRepository.findById(imageId);
        assertFalse(found.isPresent());
    }
    
    @Test
    public void testImageUpdate() {
        Image image = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        image.setDescription("Updated description");
        image.setDimensions("1200x1200");
        imageRepository.save(image);
        
        Optional<Image> updated = imageRepository.findById(image.getId());
        assertTrue(updated.isPresent());
        assertEquals("Updated description", updated.get().getDescription());
        assertEquals("1200x1200", updated.get().getDimensions());
    }
    
    @Test
    public void testImageFileSizeVariations() {
        Image smallImage = new Image();
        smallImage.setImageRole(ImageRole.LOGO);
        smallImage.setImageType(ImageType.RESTAURANT);
        smallImage.setEntityId(restaurantId);
        smallImage.setFileName("small.jpg");
        smallImage.setUrl("https://s3.amazonaws.com/small.jpg");
        smallImage.setFileSize("100");
        smallImage.setMimeType("image/jpeg");
        imageRepository.save(smallImage);
        
        Image largeImage = new Image();
        largeImage.setImageRole(ImageRole.BANNER);
        largeImage.setImageType(ImageType.RESTAURANT);
        largeImage.setEntityId(restaurantId);
        largeImage.setFileName("large.jpg");
        largeImage.setUrl("https://s3.amazonaws.com/large.jpg");
        largeImage.setFileSize("5000");
        largeImage.setMimeType("image/jpeg");
        imageRepository.save(largeImage);
        
        List<Image> images = imageRepository.findAll();
        assertTrue(images.stream().anyMatch(i -> "100".equals(i.getFileSize())));
        assertTrue(images.stream().anyMatch(i -> "5000".equals(i.getFileSize())));
    }
    
    @Test
    public void testImageDimensionVariations() {
        Image squareImage = new Image();
        squareImage.setImageRole(ImageRole.LOGO);
        squareImage.setImageType(ImageType.RESTAURANT);
        squareImage.setEntityId(restaurantId);
        squareImage.setFileName("square.jpg");
        squareImage.setUrl("https://s3.amazonaws.com/square.jpg");
        squareImage.setFileSize("256");
        squareImage.setMimeType("image/jpeg");
        squareImage.setDimensions("500x500");
        imageRepository.save(squareImage);
        
        Image landscapeImage = new Image();
        landscapeImage.setImageRole(ImageRole.BANNER);
        landscapeImage.setImageType(ImageType.RESTAURANT);
        landscapeImage.setEntityId(restaurantId);
        landscapeImage.setFileName("landscape.jpg");
        landscapeImage.setUrl("https://s3.amazonaws.com/landscape.jpg");
        landscapeImage.setFileSize("512");
        landscapeImage.setMimeType("image/jpeg");
        landscapeImage.setDimensions("1920x1080");
        imageRepository.save(landscapeImage);
        
        Image portraitImage = new Image();
        portraitImage.setImageRole(ImageRole.PRODUCT_PHOTO);
        portraitImage.setImageType(ImageType.MENU_ITEM);
        portraitImage.setEntityId(menuItemId);
        portraitImage.setFileName("portrait.jpg");
        portraitImage.setUrl("https://s3.amazonaws.com/portrait.jpg");
        portraitImage.setFileSize("256");
        portraitImage.setMimeType("image/jpeg");
        portraitImage.setDimensions("600x900");
        imageRepository.save(portraitImage);
        
        List<Image> images = imageRepository.findAll();
        assertTrue(images.stream().anyMatch(i -> "500x500".equals(i.getDimensions())));
        assertTrue(images.stream().anyMatch(i -> "1920x1080".equals(i.getDimensions())));
        assertTrue(images.stream().anyMatch(i -> "600x900".equals(i.getDimensions())));
    }
    
    @Test
    public void testImageEntityAssociation() {
        Image restaurantImage = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        Image menuItemImage = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        
        List<Image> images = imageRepository.findAll();
        assertTrue(images.stream().anyMatch(i -> i.getEntityId().equals(restaurantId)));
        assertTrue(images.stream().anyMatch(i -> i.getEntityId().equals(menuItemId)));
    }
    
    @Test
    public void testBulkImageUpload() {
        List<Image> imagesToSave = new java.util.ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            Image image = createTestImage(ImageRole.GALLERY, ImageType.RESTAURANT, restaurantId);
            imagesToSave.add(image);
        }
        
        List<Image> allImages = imageRepository.findAll();
        assertEquals(5, allImages.size());
    }
    
    @Test
    public void testImageTypeVariations() {
        Image restaurantImage = createTestImage(ImageRole.LOGO, ImageType.RESTAURANT, restaurantId);
        Image menuItemImage = createTestImage(ImageRole.PRODUCT_PHOTO, ImageType.MENU_ITEM, menuItemId);
        
        assertEquals(ImageType.RESTAURANT, restaurantImage.getImageType());
        assertEquals(ImageType.MENU_ITEM, menuItemImage.getImageType());
    }
}
