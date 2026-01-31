package com.bookyourorder.bookyourorder.order.service;

import com.bookyourorder.bookyourorder.order.entity.Order;
import com.bookyourorder.bookyourorder.order.entity.OrderStatus;
import com.bookyourorder.bookyourorder.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class OrderServiceTest {
    
    @Autowired
    private OrderRepository orderRepository;
    
    private Long restaurantId = 1L;
    private Long userId = 1L;
    
    @BeforeEach
    public void setUp() {
        orderRepository.deleteAll();
    }
    
    @Test
    public void testCreateOrder() {
        Order order = new Order();
        order.setRestaurantId(restaurantId);
        order.setUserId(userId);
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8));
        order.setStatus(OrderStatus.ACCEPTED);
        order.setSubtotal(1000.0);
        order.setTotalDiscount(0.0);
        order.setTotalAmount(1000.0);
        order.setPlatformFee(50.0);
        order.setGatewayFee(20.0);
        order.setFeesGst(12.60);
        order.setRestaurantGst(50.0);
        order.setCustomerTotal(1082.60);
        
        Order savedOrder = orderRepository.save(order);
        
        assertNotNull(savedOrder.getId());
        assertEquals(restaurantId, savedOrder.getRestaurantId());
        assertEquals(userId, savedOrder.getUserId());
        assertEquals(1000.0, savedOrder.getSubtotal());
    }
    
    @Test
    public void testOrderStatusTransitions() {
        Order order = new Order();
        order.setRestaurantId(restaurantId);
        order.setUserId(userId);
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8));
        order.setStatus(OrderStatus.ACCEPTED);
        order.setSubtotal(500.0);
        order.setTotalDiscount(0.0);
        order.setTotalAmount(500.0);
        order.setPlatformFee(25.0);
        order.setGatewayFee(10.0);
        order.setFeesGst(6.30);
        order.setRestaurantGst(25.0);
        order.setCustomerTotal(541.30);
        
        Order savedOrder = orderRepository.save(order);
        Long orderId = savedOrder.getId();
        
        savedOrder.setStatus(OrderStatus.PREPARING);
        orderRepository.save(savedOrder);
        
        Optional<Order> retrieved = orderRepository.findById(orderId);
        assertTrue(retrieved.isPresent());
        assertEquals(OrderStatus.PREPARING, retrieved.get().getStatus());
    }
    
    @Test
    public void testWaiterNotes() {
        Order order = new Order();
        order.setRestaurantId(restaurantId);
        order.setUserId(userId);
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8));
        order.setStatus(OrderStatus.ACCEPTED);
        order.setSubtotal(500.0);
        order.setTotalDiscount(0.0);
        order.setTotalAmount(500.0);
        order.setPlatformFee(25.0);
        order.setGatewayFee(10.0);
        order.setFeesGst(6.30);
        order.setRestaurantGst(25.0);
        order.setCustomerTotal(541.30);
        order.setWaiterNotes("Extra spicy, no onions");
        
        Order savedOrder = orderRepository.save(order);
        assertEquals("Extra spicy, no onions", savedOrder.getWaiterNotes());
    }
    
    @Test
    public void testGetOrdersByRestaurant() {
        for (int i = 0; i < 3; i++) {
            Order order = new Order();
            order.setRestaurantId(restaurantId);
            order.setUserId(userId + i);
            order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8));
            order.setStatus(OrderStatus.ACCEPTED);
            order.setSubtotal(500.0);
            order.setTotalDiscount(0.0);
            order.setTotalAmount(500.0);
            order.setPlatformFee(25.0);
            order.setGatewayFee(10.0);
            order.setFeesGst(6.30);
            order.setRestaurantGst(25.0);
            order.setCustomerTotal(541.30);
            orderRepository.save(order);
        }
        
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
        assertEquals(3, orders.size());
    }
    
    @Test
    public void testGetOrdersByUser() {
        for (int i = 0; i < 2; i++) {
            Order order = new Order();
            order.setRestaurantId(restaurantId + i);
            order.setUserId(userId);
            order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8));
            order.setStatus(OrderStatus.ACCEPTED);
            order.setSubtotal(500.0);
            order.setTotalDiscount(0.0);
            order.setTotalAmount(500.0);
            order.setPlatformFee(25.0);
            order.setGatewayFee(10.0);
            order.setFeesGst(6.30);
            order.setRestaurantGst(25.0);
            order.setCustomerTotal(541.30);
            orderRepository.save(order);
        }
        
        List<Order> orders = orderRepository.findByUserId(userId);
        assertEquals(2, orders.size());
    }
}
