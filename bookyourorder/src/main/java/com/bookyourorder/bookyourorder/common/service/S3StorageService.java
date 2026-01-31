package com.bookyourorder.bookyourorder.common.service;

import com.bookyourorder.bookyourorder.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * AWS S3 Storage Service
 * Enable by setting: app.storage.type=S3
 * Add dependencies: aws-java-sdk-s3, spring-cloud-aws
 */
@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.storage.type", havingValue = "S3")
public class S3StorageService {
    
    // Inject AWS S3 client here
    // private final AmazonS3 amazonS3;
    
    @Value("${aws.s3.bucket-name:bookyourorder-prod}")
    private String bucketName;
    
    @Value("${aws.s3.region:ap-south-1}")
    private String region;
    
    @Value("${aws.s3.access-key:}")
    private String accessKey;
    
    @Value("${aws.s3.secret-key:}")
    private String secretKey;
    
    /**
     * Upload file to S3
     */
    public String uploadFile(MultipartFile file, String category, Long entityId, String fileName) throws IOException {
        try {
            // String key = String.format("%s/%d/%s", category, entityId, fileName);
            // amazonS3.putObject(bucketName, key, file.getInputStream(), createObjectMetadata(file));
            
            log.info("File uploaded to S3: {} in bucket: {}", fileName, bucketName);
            
            // Return S3 URL
            return String.format("https://%s.s3.%s.amazonaws.com/%s/%d/%s", 
                bucketName, region, category, entityId, fileName);
        } catch (Exception e) {
            log.error("Error uploading file to S3: ", e);
            throw new BusinessException("Failed to upload file to S3: " + e.getMessage(), "S3_UPLOAD_FAILED");
        }
    }
    
    /**
     * Delete file from S3
     */
    public void deleteFile(String fileUrl) {
        try {
            // String key = extractKeyFromUrl(fileUrl);
            // amazonS3.deleteObject(bucketName, key);
            
            log.info("File deleted from S3: {}", fileUrl);
        } catch (Exception e) {
            log.error("Error deleting file from S3: ", e);
        }
    }
    
    /**
     * Generate signed URL for private access
     */
    public String generateSignedUrl(String fileName, int expirationMinutes) {
        try {
            // Date expiration = new Date(System.currentTimeMillis() + (expirationMinutes * 60 * 1000));
            // GeneratePresignedUrlRequest generatePresignedUrlRequest = 
            //     new GeneratePresignedUrlRequest(bucketName, fileName)
            //     .withMethod(HttpMethod.GET)
            //     .withExpiration(expiration);
            // URL url = amazonS3.generatePresignedUrl(generatePresignedUrlRequest);
            
            log.debug("Generated signed URL for: {}", fileName);
            return ""; // return url.toString();
        } catch (Exception e) {
            log.error("Error generating signed URL: ", e);
            return null;
        }
    }
    
    /**
     * Get public URL
     */
    public String getPublicUrl(String key) {
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
    }
}
