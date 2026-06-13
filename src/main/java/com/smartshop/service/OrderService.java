package com.smartshop.service;

import com.smartshop.dto.OrderDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OrderService {
    OrderDTO placeOrder(Long userId);
    OrderDTO getOrderById(Long id);
    Page<OrderDTO> getUserOrders(Long userId, Pageable pageable);
    Page<OrderDTO> getAllOrders(Pageable pageable);
    OrderDTO updateOrderStatus(Long id, String status);
}
