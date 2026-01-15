package com.ducmanh.order_service.repository;

import com.ducmanh.order_service.dto.request.OrderRequest;
import com.ducmanh.order_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    @Query(value = "SELECT * FROM `orders` where order_id = :orderId", nativeQuery = true)
    Order findByOrderId(String orderId);
    @Query(value = "INSERT INTO `orders` (order_date, status, total_amount, user_id) VALUES (:orderRequest.orderDate, :orderRequest.status, :orderRequest.totalAmount, :orderRequest.userId)", nativeQuery = true)
    Order save(OrderRequest orderRequest);
}
