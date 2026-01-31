package com.bookyourorder.bookyourorder.order.controller;

import com.bookyourorder.bookyourorder.order.dto.AddWaiterNotesRequest;
import com.bookyourorder.bookyourorder.order.dto.CreateOrderRequest;
import com.bookyourorder.bookyourorder.order.dto.OrderDTO;
import com.bookyourorder.bookyourorder.order.dto.UpdateOrderStatusRequest;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/order")
@CrossOrigin(origins = "*")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * Create a new order (CUSTOMER ONLY)
     * POST /v1/order/create
     * 
     * Authentication: Required (CUSTOMER only)
     * Authorization: CUSTOMER can only create orders for themselves
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Map<String, Object>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        try {
            // Get authenticated user's ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long authenticatedUserId = extractUserIdFromAuthentication(authentication);
            
            // CUSTOMER can only create orders for themselves
            if (!request.getUserId().equals(authenticatedUserId)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Access denied: You can only create orders for yourself");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            // Process order
            OrderDTO createdOrder = orderService.createOrder(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", request.getOrderId() != null ? 
                "Order modified successfully" : "Order created successfully");
            response.put("data", createdOrder);
            
            return ResponseEntity.status(request.getOrderId() != null ? 
                HttpStatus.OK : HttpStatus.CREATED).body(response);
                
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to process order: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Extract user ID from Authentication object
     * Assumes the principal contains the user ID or username that maps to user ID
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        try {
            // If principal is a number (user ID)
            String principal = authentication.getPrincipal().toString();
            try {
                return Long.parseLong(principal);
            } catch (NumberFormatException e) {
                // If principal is username/email, you would need to query user repository
                // For now, return null - should be implemented based on your User structure
                throw new IllegalStateException("Cannot extract user ID from authentication principal: " + principal);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to extract user ID from authentication: " + e.getMessage());
        }
    }
    
    /**
     * Get order by ID
     * GET /v1/order/{orderId}
     */
    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getOrder(@PathVariable Long orderId) {
        try {
            OrderDTO order = orderService.getOrderById(orderId);
            
            // CUSTOMER can only view their own orders
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long authenticatedUserId = extractUserIdFromAuthentication(authentication);
            boolean isAdminOrWaiter = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN") || auth.equals("ROLE_WAITER"));
            
            if (!isAdminOrWaiter && !order.getUserId().equals(authenticatedUserId)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Access denied: You can only view your own orders");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", order);
            return ResponseEntity.ok(response);
            
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
    
    /**
     * Get all orders for a user (Order History)
     * GET /v1/order/history/user/{userId}
     */
    @GetMapping("/history/user/{userId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserOrderHistory(@PathVariable Long userId) {
        try {
            // CUSTOMER can only view their own history
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long authenticatedUserId = extractUserIdFromAuthentication(authentication);
            boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
            
            if (!isAdmin && !userId.equals(authenticatedUserId)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Access denied: You can only view your own order history");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            List<OrderDTO> orders = orderService.getUserOrderHistory(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("total", orders.size());
            response.put("data", orders);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retrieve order history: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get all orders by user ID for a specific restaurant
     * GET /v1/order/user/{userId}/restaurant/{restaurantId}
     */
    @GetMapping("/user/{userId}/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getUserOrdersByRestaurant(
            @PathVariable Long userId,
            @PathVariable Long restaurantId) {
        try {
            // CUSTOMER can only view their own orders
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long authenticatedUserId = extractUserIdFromAuthentication(authentication);
            boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
            
            if (!isAdmin && !userId.equals(authenticatedUserId)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Access denied: You can only view your own orders");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            List<OrderDTO> orders = orderService.getOrdersByUserId(userId)
                .stream()
                .filter(order -> order.getRestaurantId().equals(restaurantId))
                .toList();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("total", orders.size());
            response.put("data", orders);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retrieve orders: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get all orders for a restaurant
     * GET /v1/order/restaurant/{restaurantId}
     * Authentication: Required (Admin/Owner only)
     */
    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getRestaurantOrders(@PathVariable Long restaurantId) {
        try {
            List<OrderDTO> orders = orderService.getOrdersByRestaurantId(restaurantId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Restaurant orders retrieved successfully");
            response.put("total", orders.size());
            response.put("data", orders);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retrieve restaurant orders: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get active orders for a restaurant (non-delivered)
     * GET /v1/order/restaurant/{restaurantId}/active
     * Authentication: Required (Admin/Waiter only)
     */
    @GetMapping("/restaurant/{restaurantId}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getActiveOrders(@PathVariable Long restaurantId) {
        try {
            List<OrderDTO> orders = orderService.getActiveOrdersForRestaurant(restaurantId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Active orders retrieved successfully");
            response.put("total", orders.size());
            response.put("data", orders);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retrieve active orders: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Get orders by status for a restaurant
     * GET /v1/order/restaurant/{restaurantId}/status/{status}
     * Authentication: Required (Admin/Waiter only)
     */
    @GetMapping("/restaurant/{restaurantId}/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getOrdersByStatus(
            @PathVariable Long restaurantId,
            @PathVariable OrderStatus status) {
        try {
            List<OrderDTO> orders = orderService.getOrdersByRestaurantAndStatus(restaurantId, status);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("status", status.getDisplayName());
            response.put("total", orders.size());
            response.put("data", orders);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to retrieve orders: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Update order status (Admin only)
     * PUT /v1/order/{orderId}/status
     * Authentication: Required (Admin only)
     */
    @PutMapping("/{orderId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateOrderStatusRequest request) {
        try {
            OrderDTO updatedOrder = orderService.updateOrderStatus(orderId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order status updated to " + updatedOrder.getStatus().getDisplayName());
            response.put("data", updatedOrder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Invalid status update: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to update order status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Add waiter notes to order
     * PUT /v1/order/{orderId}/waiter-notes
     * Authentication: Required (Waiter/Admin only)
     */
    @PutMapping("/{orderId}/waiter-notes")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> addWaiterNotes(
            @PathVariable Long orderId,
            @RequestBody AddWaiterNotesRequest request) {
        try {
            OrderDTO updatedOrder = orderService.addWaiterNotes(orderId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Waiter notes added successfully");
            response.put("data", updatedOrder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to add waiter notes: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Clear all items from order (reset to empty)
     * POST /v1/order/{orderId}/clear
     * Authentication: Required (Customer/Admin only)
     * Can only clear in ACCEPTED/CONFIRMED status
     * IDOR Protected: Customer can only clear their own orders
     */
    @PostMapping("/{orderId}/clear")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> clearOrder(@PathVariable Long orderId) {
        try {
            // IDOR Prevention: Customer can only clear their own orders
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long authenticatedUserId = extractUserIdFromAuthentication(authentication);
            boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(auth -> auth.equals("ROLE_ADMIN"));
            
            if (!isAdmin) {
                // Verify the order belongs to the authenticated user
                OrderDTO existingOrder = orderService.getOrderById(orderId);
                if (!existingOrder.getUserId().equals(authenticatedUserId)) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("success", false);
                    response.put("message", "Access denied: You can only clear your own orders");
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
                }
            }
            
            OrderDTO clearedOrder = orderService.clearOrder(orderId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order cleared successfully");
            response.put("data", clearedOrder);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Failed to clear order: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
