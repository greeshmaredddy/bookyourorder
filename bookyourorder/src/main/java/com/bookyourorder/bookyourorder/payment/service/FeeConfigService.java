package com.bookyourorder.bookyourorder.payment.service;

import com.bookyourorder.bookyourorder.payment.config.RazorpayConfig;
import com.bookyourorder.bookyourorder.payment.dto.FeeConfigDTO;
import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FeeConfigService {
    
    @Autowired
    private RazorpayConfig razorpayConfig;
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Value("${app.currency:INR}")
    private String currency;
    
    /**
     * Get fee configuration for a specific restaurant
     * Includes platform fee, gateway fee, GST on fees, and restaurant-specific GST
     */
    public FeeConfigDTO getFeeConfiguration(Long restaurantId) {
        // Fetch restaurant to get their GST percentage
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
            .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        
        FeeConfigDTO config = new FeeConfigDTO();
        
        config.setPlatformFeePercentage(razorpayConfig.platformFeePercentage);
        config.setGatewayFeePercentage(razorpayConfig.gatewayFeePercentage);
        config.setFeesGstPercentage(razorpayConfig.feesGstPercentage);
        config.setRestaurantGstPercentage(restaurant.getGstPercentage());
        config.setCurrency(currency);
        
        // Generate description for frontend display
        String description = String.format(
            "Order Total = (Item Subtotal + Platform Fee %.1f%% + Gateway Fee %.1f%% + GST on Fees %.1f%%) | " +
            "Restaurant GST %.1f%% charged to restaurant, not customer",
            config.getPlatformFeePercentage(),
            config.getGatewayFeePercentage(),
            config.getFeesGstPercentage(),
            config.getRestaurantGstPercentage()
        );
        config.setDescription(description);
        
        return config;
    }
}
