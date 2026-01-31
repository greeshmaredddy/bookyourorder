package com.bookyourorder.bookyourorder.payment.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RazorpayConfig {
    
    @Value("${razorpay.key.id:#{null}}")
    public String razorpayKeyId;
    
    @Value("${razorpay.key.secret:#{null}}")
    public String razorpayKeySecret;
    
    @Value("${razorpay.payment.capture:true}")
    public boolean paymentCapture;
    
    @Value("${app.platform.fee.percentage:5}")
    public Double platformFeePercentage;
    
    @Value("${app.gateway.fee.percentage:2}")
    public Double gatewayFeePercentage;
    
    @Value("${app.fees.gst.percentage:18}")
    public Double feesGstPercentage; // GST on platform + gateway fees (18%)
}
