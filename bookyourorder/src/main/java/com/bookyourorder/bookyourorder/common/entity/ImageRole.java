package com.bookyourorder.bookyourorder.common.entity;

/**
 * Image Role Enum - Identifies the role/purpose of the image
 * Used to determine which image to display based on context
 */
public enum ImageRole {
    LOGO,           // Restaurant logo (primary identifier)
    BANNER,         // Restaurant banner (header image)
    COVER,          // Restaurant cover photo (hero image)
    PRODUCT_PHOTO,  // Menu item product photo
    GALLERY         // Gallery image (supplementary)
}
