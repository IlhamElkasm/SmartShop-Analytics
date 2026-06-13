package com.smartshop.repository;

import com.smartshop.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    List<OrderItem> findByOrderId(Long orderId);
    
    @Query(value = "SELECT oi.product_id, SUM(oi.quantity) as totalSold FROM order_items oi GROUP BY oi.product_id ORDER BY totalSold DESC LIMIT 10", nativeQuery = true)
    List<Object[]> findTopSellingProducts();
}