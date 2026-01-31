package com.bookyourorder.bookyourorder.settlement.controller;

import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import com.bookyourorder.bookyourorder.settlement.dto.SettlementDTO;
import com.bookyourorder.bookyourorder.settlement.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/settlement")
@CrossOrigin(origins = "*")
public class SettlementController {
    
    @Autowired
    private SettlementService settlementService;
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    /**
     * Generate settlement report for a restaurant for a specific period
     * POST /v1/settlement/generate?restaurantId=123&startDate=2026-01-01&endDate=2026-01-31
     * 
     * Response shows:
     * - Total food revenue
     * - Platform + Gateway fees collected
     * - Restaurant GST owed
     * - Final amounts
     */
    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> generateSettlement(
        @RequestParam Long restaurantId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            SettlementDTO settlement = settlementService.generateSettlement(restaurantId, startDate, endDate);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Settlement generated successfully");
            response.put("data", settlement);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("success", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to generate settlement: " + e.getMessage()));
        }
    }
    
    /**
     * Get settlement details by ID
     * GET /v1/settlement/123
     * IDOR Protected: Restaurant owner can only view their own restaurant's settlements
     */
    @GetMapping("/{settlementId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
    public ResponseEntity<?> getSettlement(@PathVariable Long settlementId) {
        try {
            SettlementDTO settlement = settlementService.getSettlement(settlementId);
            
            // IDOR Prevention: Restaurant owner can only view their own settlements
            if (!isAdminOrOwnsRestaurant(settlement.getRestaurantId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied: You can only view your own restaurant's settlements"));
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", settlement);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to fetch settlement: " + e.getMessage()));
        }
    }
    
    /**
     * Get all settlements for a restaurant
     * GET /v1/settlement/restaurant/123
     * IDOR Protected: Restaurant owner can only view their own restaurant's settlements
     */
    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
    public ResponseEntity<?> getSettlementsByRestaurant(@PathVariable Long restaurantId) {
        try {
            // IDOR Prevention: Restaurant owner can only view their own settlements
            if (!isAdminOrOwnsRestaurant(restaurantId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied: You can only view your own restaurant's settlements"));
            }
            
            List<SettlementDTO> settlements = settlementService.getSettlementsByRestaurant(restaurantId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", settlements.size());
            response.put("data", settlements);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to fetch settlements: " + e.getMessage()));
        }
    }
    
    /**
     * Get settlements for restaurant in date range
     * GET /v1/settlement/restaurant/123/date-range?startDate=2026-01-01&endDate=2026-01-31
     * IDOR Protected: Restaurant owner can only view their own restaurant's settlements
     */
    @GetMapping("/restaurant/{restaurantId}/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'RESTAURANT_OWNER')")
    public ResponseEntity<?> getSettlementsByDateRange(
        @PathVariable Long restaurantId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            // IDOR Prevention: Restaurant owner can only view their own settlements
            if (!isAdminOrOwnsRestaurant(restaurantId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied: You can only view your own restaurant's settlements"));
            }
            
            List<SettlementDTO> settlements = settlementService.getSettlementsByRestaurantAndDateRange(
                restaurantId, startDate, endDate
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", settlements.size());
            response.put("data", settlements);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to fetch settlements: " + e.getMessage()));
        }
    }
    
    /**
     * Get all pending settlements
     * GET /v1/settlement/pending
     */
    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getPendingSettlements() {
        try {
            List<SettlementDTO> settlements = settlementService.getPendingSettlements();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", settlements.size());
            response.put("data", settlements);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to fetch pending settlements: " + e.getMessage()));
        }
    }
    
    /**
     * Mark settlement as settled (payment sent to restaurant)
     * PUT /v1/settlement/123/mark-settled
     */
    @PutMapping("/{settlementId}/mark-settled")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markSettlementAsSettled(@PathVariable Long settlementId) {
        try {
            SettlementDTO settlement = settlementService.markAsSettled(settlementId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Settlement marked as settled");
            response.put("data", settlement);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to update settlement: " + e.getMessage()));
        }
    }
    
    /**
     * Mark settlement as paid (restaurant paid GST)
     * PUT /v1/settlement/123/mark-paid
     */
    @PutMapping("/{settlementId}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> markSettlementAsPaid(@PathVariable Long settlementId) {
        try {
            SettlementDTO settlement = settlementService.markAsPaid(settlementId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Settlement marked as paid");
            response.put("data", settlement);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to update settlement: " + e.getMessage()));
        }
    }
    
    /**
     * Dispute settlement
     * PUT /v1/settlement/123/dispute
     * IDOR Protected: Restaurant owner can only dispute their own restaurant's settlements
     */
    @PutMapping("/{settlementId}/dispute")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<?> disputeSettlement(
        @PathVariable Long settlementId,
        @RequestParam String reason) {
        
        try {
            // First get the settlement to check ownership
            SettlementDTO existingSettlement = settlementService.getSettlement(settlementId);
            
            // IDOR Prevention: Restaurant owner can only dispute their own settlements
            if (!isAdminOrOwnsRestaurant(existingSettlement.getRestaurantId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("success", false, "error", "Access denied: You can only dispute your own restaurant's settlements"));
            }
            
            SettlementDTO settlement = settlementService.disputeSettlement(settlementId, reason);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Settlement marked as disputed");
            response.put("data", settlement);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("success", false, "error", "Failed to dispute settlement: " + e.getMessage()));
        }
    }
    
    /**
     * Helper method to check if current user is admin or owns the specified restaurant
     * IDOR Prevention utility
     */
    private boolean isAdminOrOwnsRestaurant(Long restaurantId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // Admin can access everything
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (isAdmin) {
            return true;
        }
        
        // For restaurant owner, verify they own this restaurant
        // auth.getName() returns userId from JWT token (set in JwtAuthenticationFilter)
        try {
            Long userId = Long.parseLong(auth.getName());
            
            // Check if the restaurant belongs to this user
            return restaurantRepository.findByIdAndOwnerId(restaurantId, userId).isPresent();
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
