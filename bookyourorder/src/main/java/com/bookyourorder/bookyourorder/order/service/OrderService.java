package com.bookyourorder.bookyourorder.order.service;

import com.bookyourorder.bookyourorder.order.dto.AddWaiterNotesRequest;
import com.bookyourorder.bookyourorder.order.dto.CreateOrderRequest;
import com.bookyourorder.bookyourorder.order.dto.OrderDTO;
import com.bookyourorder.bookyourorder.order.dto.OrderItemDTO;
import com.bookyourorder.bookyourorder.order.dto.UpdateOrderStatusRequest;
import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderItem;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.repository.OrderItemRepository;
import com.bookyourorder.bookyourorder.order.repository.OrderRepository;
import com.bookyourorder.bookyourorder.payment.config.RazorpayConfig;
import com.bookyourorder.bookyourorder.restaurant.entity.Restaurant;
import com.bookyourorder.bookyourorder.restaurant.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private RestaurantRepository restaurantRepository;
    
    @Autowired
    private RazorpayConfig razorpayConfig;
    
    /**
     * Create a new order with items OR modify existing order
     * Backend validates discount percentages and recalculates totals
     * 
     * If request.orderId is provided: MODIFIES existing order
     * If request.orderId is null: CREATES new order
     */
    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        // Validate request
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        
        // Check if this is a modification request (orderId provided)
        if (request.getOrderId() != null) {
            return modifyExistingOrder(request);
        }
        
        // Otherwise, create new order
        return createNewOrder(request);
    }
    
    /**
     * Create a new order
     */
    private OrderDTO createNewOrder(CreateOrderRequest request) {
        if (request.getRestaurantId() == null || request.getUserId() == null) {
            throw new IllegalArgumentException("Restaurant ID and User ID are required");
        }
        
        // Create order
        Order order = new Order();
        order.setRestaurantId(request.getRestaurantId());
        order.setUserId(request.getUserId());
        order.setOrderNumber(generateOrderNumber());
        order.setStatus(OrderStatus.ACCEPTED);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        
        // Process items and calculate totals
        Double subtotal = 0.0;
        Double totalDiscount = 0.0;
        
        List<OrderItem> orderItems = new java.util.ArrayList<>();
        
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setMenuItemId(itemRequest.getMenuItemId());
            item.setMenuItemName(itemRequest.getMenuItemName());
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(itemRequest.getUnitPrice());
            
            // Validate and set discount percentage (max 100%)
            Double discountPercentage = itemRequest.getDiscountPercentage() != null ? 
                itemRequest.getDiscountPercentage() : 0.0;
            
            if (discountPercentage < 0 || discountPercentage > 100) {
                throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
            }
            
            item.setDiscountPercentage(discountPercentage);
            
            // Calculate item subtotal
            Double itemSubtotal = itemRequest.getUnitPrice() * itemRequest.getQuantity();
            item.setSubtotal(itemSubtotal);
            
            // Calculate discount amount for this item
            Double discountAmount = itemSubtotal * (discountPercentage / 100.0);
            item.setDiscountAmount(discountAmount);
            
            // Calculate final total for this item
            Double itemTotal = itemSubtotal - discountAmount;
            item.setTotal(itemTotal);
            
            item.setSpecialInstructions(itemRequest.getSpecialInstructions());
            
            subtotal += itemSubtotal;
            totalDiscount += discountAmount;
            
            orderItems.add(item);
        }
        
        // Set order totals
        order.setSubtotal(subtotal);
        order.setTotalDiscount(totalDiscount);
        order.setTotalAmount(subtotal - totalDiscount);
        order.setItems(orderItems);
        
        // Calculate and set fees
        calculateAndSetOrderFees(order);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Associate items with saved order and save them
        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
            orderItemRepository.save(item);
        }
        
        return convertToDTO(savedOrder);
    }
    
    /**
     * Modify existing order with new items list
     * Replaces all items with provided items and recalculates totals
     */
    private OrderDTO modifyExistingOrder(CreateOrderRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + request.getOrderId()));
        
        // Can only modify in ACCEPTED or CONFIRMED status
        if (order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                "Cannot modify order in " + order.getStatus() + " status. Only ACCEPTED or CONFIRMED orders can be modified.");
        }
        
        // Delete existing items
        orderItemRepository.deleteAll(order.getItems());
        order.getItems().clear();
        
        // Add new items
        Double subtotal = 0.0;
        Double totalDiscount = 0.0;
        
        List<OrderItem> newItems = new java.util.ArrayList<>();
        
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setMenuItemId(itemRequest.getMenuItemId());
            item.setMenuItemName(itemRequest.getMenuItemName());
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(itemRequest.getUnitPrice());
            
            // Validate discount
            Double discountPercentage = itemRequest.getDiscountPercentage() != null ? 
                itemRequest.getDiscountPercentage() : 0.0;
            
            if (discountPercentage < 0 || discountPercentage > 100) {
                throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
            }
            
            item.setDiscountPercentage(discountPercentage);
            
            // Calculate item totals
            Double itemSubtotal = itemRequest.getUnitPrice() * itemRequest.getQuantity();
            item.setSubtotal(itemSubtotal);
            
            Double discountAmount = itemSubtotal * (discountPercentage / 100.0);
            item.setDiscountAmount(discountAmount);
            item.setTotal(itemSubtotal - discountAmount);
            item.setSpecialInstructions(itemRequest.getSpecialInstructions());
            
            subtotal += itemSubtotal;
            totalDiscount += discountAmount;
            
            newItems.add(item);
            orderItemRepository.save(item);
        }
        
        // Update order totals
        order.setSubtotal(subtotal);
        order.setTotalDiscount(totalDiscount);
        order.setTotalAmount(subtotal - totalDiscount);
        order.setItems(newItems);
        order.setUpdatedAt(LocalDateTime.now());
        
        // Calculate and set fees
        calculateAndSetOrderFees(order);
        
        Order updatedOrder = orderRepository.save(order);
        
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
        return convertToDTO(order);
    }
    
    /**
     * Get all orders by user ID
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUserId(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get all orders by restaurant ID
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByRestaurantId(Long restaurantId) {
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
        return orders.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Get all orders by restaurant and status
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByRestaurantAndStatus(Long restaurantId, OrderStatus status) {
        List<Order> orders = orderRepository.findByRestaurantIdAndStatus(restaurantId, status);
        return orders.stream().map(this::convertToDTO).collect(Collectors.toList());
    }
    
    /**
     * Update order status (Admin only)
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
        
        // Validate status transition
        validateStatusTransition(order.getStatus(), request.getStatus());
        
        order.setStatus(request.getStatus());
        order.setUpdatedByAdminId(request.getAdminId());
        order.setLastStatusUpdateTime(LocalDateTime.now());
        
        if (request.getAdminNotes() != null && !request.getAdminNotes().isBlank()) {
            order.setAdminNotes(request.getAdminNotes());
        }
        
        // If order is delivered, mark completion time
        if (request.getStatus() == OrderStatus.DELIVERED) {
            order.setCompletedAt(LocalDateTime.now());
        }
        
        order.setUpdatedAt(LocalDateTime.now());
        Order updatedOrder = orderRepository.save(order);
        
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Add waiter notes to order
     */
    @Transactional
    public OrderDTO addWaiterNotes(Long orderId, AddWaiterNotesRequest request) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
        
        order.setWaiterNotes(request.getWaiterNotes());
        order.setUpdatedAt(LocalDateTime.now());
        
        Order updatedOrder = orderRepository.save(order);
        return convertToDTO(updatedOrder);
    }
    
    /**
     * Clear all items from order (reset to empty)
     * Only in ACCEPTED/CONFIRMED status
     */
    @Transactional
    public OrderDTO clearOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
        
        // Can only clear in ACCEPTED or CONFIRMED status
        if (order.getStatus() != OrderStatus.ACCEPTED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                "Cannot clear order in " + order.getStatus() + " status. Only ACCEPTED or CONFIRMED orders can be cleared.");
        }
        
        // Delete all items
        orderItemRepository.deleteAll(order.getItems());
        order.getItems().clear();
        
        // Reset totals to 0
        order.setSubtotal(0.0);
        order.setTotalDiscount(0.0);
        order.setTotalAmount(0.0);
        order.setUpdatedAt(LocalDateTime.now());
        
        Order clearedOrder = orderRepository.save(order);
        return convertToDTO(clearedOrder);
    }
    
    /**
     * Get order history for a user
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrderHistory(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream()
            .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt())) // Latest first
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Get active orders (non-completed) for a restaurant
     */
    @Transactional(readOnly = true)
    public List<OrderDTO> getActiveOrdersForRestaurant(Long restaurantId) {
        return orderRepository.findByRestaurantId(restaurantId)
            .stream()
            .filter(order -> order.getStatus() != OrderStatus.DELIVERED)
            .sorted((o1, o2) -> o2.getLastStatusUpdateTime() != null ? 
                o2.getLastStatusUpdateTime().compareTo(o1.getLastStatusUpdateTime()) :
                o2.getCreatedAt().compareTo(o1.getCreatedAt()))
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    
    // ===== Helper Methods =====
    
    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis();
    }
    
    /**
     * Validate status transition
     */
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Valid transitions
        switch (currentStatus) {
            case ACCEPTED:
                if (newStatus != OrderStatus.CONFIRMED && newStatus != OrderStatus.ACCEPTED) {
                    throw new IllegalArgumentException(
                        "Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case CONFIRMED:
                if (newStatus != OrderStatus.PREPARING && newStatus != OrderStatus.CONFIRMED) {
                    throw new IllegalArgumentException(
                        "Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case PREPARING:
                if (newStatus != OrderStatus.READY_TO_PICK && newStatus != OrderStatus.PREPARING) {
                    throw new IllegalArgumentException(
                        "Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case READY_TO_PICK:
                if (newStatus != OrderStatus.DELIVERED && newStatus != OrderStatus.READY_TO_PICK) {
                    throw new IllegalArgumentException(
                        "Cannot transition from " + currentStatus + " to " + newStatus);
                }
                break;
            case DELIVERED:
                throw new IllegalArgumentException("Cannot update status of a delivered order");
        }
    }
    
    /**
     * Convert Order entity to DTO
     */
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setRestaurantId(order.getRestaurantId());
        dto.setUserId(order.getUserId());
        dto.setStatus(order.getStatus());
        dto.setSubtotal(order.getSubtotal());
        dto.setTotalDiscount(order.getTotalDiscount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setPlatformFee(order.getPlatformFee());
        dto.setGatewayFee(order.getGatewayFee());
        dto.setFeesGst(order.getFeesGst());
        dto.setRestaurantGst(order.getRestaurantGst());
        dto.setCustomerTotal(order.getCustomerTotal());
        dto.setWaiterNotes(order.getWaiterNotes());
        dto.setAdminNotes(order.getAdminNotes());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setCompletedAt(order.getCompletedAt());
        dto.setLastStatusUpdateTime(order.getLastStatusUpdateTime());
        
        // Convert items to DTOs
        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    /**
     * Calculate and set order fees
     * Platform Fee (5%) + Gateway Fee (2%) + GST on Fees (18%) + Restaurant GST (varies)
     * Customer Total = Order Amount + Platform Fee + Gateway Fee + GST on Fees
     */
    private void calculateAndSetOrderFees(Order order) {
        // Get restaurant to fetch GST percentage
        Restaurant restaurant = restaurantRepository.findById(order.getRestaurantId())
            .orElseThrow(() -> new IllegalArgumentException("Restaurant not found"));
        
        Double orderAmount = order.getTotalAmount(); // After discount
        
        // Platform Fee (5% of order amount)
        Double platformFee = orderAmount * (razorpayConfig.platformFeePercentage / 100.0);
        
        // Gateway Fee (2% of order amount)
        Double gatewayFee = orderAmount * (razorpayConfig.gatewayFeePercentage / 100.0);
        
        // GST on fees (18% of platform + gateway fees)
        Double feesSubtotal = platformFee + gatewayFee;
        Double feesGst = feesSubtotal * (razorpayConfig.feesGstPercentage / 100.0);
        
        // Restaurant GST (from their registered percentage)
        Double restaurantGst = orderAmount * (restaurant.getGstPercentage() / 100.0);
        
        // Customer pays: Order amount + Platform fee + Gateway fee + GST on fees
        Double customerTotal = orderAmount + platformFee + gatewayFee + feesGst;
        
        // Set on order
        order.setPlatformFee(platformFee);
        order.setGatewayFee(gatewayFee);
        order.setFeesGst(feesGst);
        order.setRestaurantGst(restaurantGst);
        order.setCustomerTotal(customerTotal);
    }
    
    /**
     * Convert OrderItem entity to DTO
     */
    private OrderItemDTO convertItemToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setMenuItemId(item.getMenuItemId());
        dto.setMenuItemName(item.getMenuItemName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setSubtotal(item.getSubtotal());
        dto.setDiscountPercentage(item.getDiscountPercentage());
        dto.setDiscountAmount(item.getDiscountAmount());
        dto.setTotal(item.getTotal());
        dto.setSpecialInstructions(item.getSpecialInstructions());
        return dto;
    }
}
