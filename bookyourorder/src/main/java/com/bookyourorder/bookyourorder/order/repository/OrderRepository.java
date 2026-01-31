package com.bookyourorder.bookyourorder.order.repository;

import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    // Find orders by user ID
    List<Order> findByUserId(Long userId);
    
    // Find orders by restaurant ID
    List<Order> findByRestaurantId(Long restaurantId);
    
    // Find orders by status
    List<Order> findByStatus(OrderStatus status);
    
    // Find orders by restaurant and status
    List<Order> findByRestaurantIdAndStatus(Long restaurantId, OrderStatus status);
    
    // Find order by order number
    Optional<Order> findByOrderNumber(String orderNumber);
    
    // Find orders by user and restaurant
    List<Order> findByUserIdAndRestaurantId(Long userId, Long restaurantId);
}
