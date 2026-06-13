package com.smartshop.service;

import com.smartshop.dto.CartDTO;
import com.smartshop.dto.CartItemDTO;

public interface CartService {
    CartDTO getCartByUserId(Long userId);
    CartDTO addToCart(Long userId, CartItemDTO cartItemDTO);
    CartDTO removeFromCart(Long userId, Long cartItemId);
    CartDTO updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity);
    CartDTO clearCart(Long userId);
}
