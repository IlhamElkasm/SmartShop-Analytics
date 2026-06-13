package com.smartshop.service.impl;

import com.smartshop.dto.CartDTO;
import com.smartshop.dto.CartItemDTO;
import com.smartshop.entity.Cart;
import com.smartshop.entity.CartItem;
import com.smartshop.entity.Product;
import com.smartshop.entity.User;
import com.smartshop.exception.InvalidOperationException;
import com.smartshop.exception.ResourceNotFoundException;
import com.smartshop.repository.*;
import com.smartshop.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CartDTO getCartByUserId(Long userId) {
        log.info("Fetching cart for user id: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createNewCart(user));

        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO addToCart(Long userId, CartItemDTO cartItemDTO) {
        log.info("Adding product {} to cart for user {}", cartItemDTO.getProductId(), userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Product product = productRepository.findById(cartItemDTO.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", cartItemDTO.getProductId()));

        if (product.getStockQuantity() < cartItemDTO.getQuantity()) {
            throw new InvalidOperationException("Insufficient stock for product: " + product.getName());
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> createNewCart(user));

        CartItem existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + cartItemDTO.getQuantity());
            existingItem.calculateSubtotal();
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = CartItem.builder()
                    .quantity(cartItemDTO.getQuantity())
                    .cart(cart)
                    .product(product)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            newItem.calculateSubtotal();
            cart.getItems().add(newItem);
        }

        cart.calculateTotal();
        cartRepository.save(cart);

        log.info("Product added to cart successfully for user {}", userId);
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO removeFromCart(Long userId, Long cartItemId) {
        log.info("Removing cart item {} from cart for user {}", cartItemId, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);
        cart.calculateTotal();
        cartRepository.save(cart);

        log.info("Cart item removed successfully for user {}", userId);
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO updateCartItemQuantity(Long userId, Long cartItemId, Integer quantity) {
        log.info("Updating quantity for cart item {} to {} for user {}", cartItemId, quantity, userId);

        if (quantity <= 0) {
            throw new InvalidOperationException("Quantity must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        if (cartItem.getProduct().getStockQuantity() < quantity) {
            throw new InvalidOperationException("Insufficient stock for product: " + cartItem.getProduct().getName());
        }

        cartItem.setQuantity(quantity);
        cartItem.calculateSubtotal();
        cartItemRepository.save(cartItem);
        cart.calculateTotal();
        cartRepository.save(cart);

        log.info("Cart item quantity updated successfully for user {}", userId);
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO clearCart(Long userId) {
        log.info("Clearing cart for user {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "userId", userId));

        cart.getItems().clear();
        cart.setTotalPrice(BigDecimal.ZERO);
        cartRepository.save(cart);

        log.info("Cart cleared successfully for user {}", userId);
        return mapCartToDTO(cart);
    }

    private Cart createNewCart(User user) {
        Cart cart = Cart.builder()
                .user(user)
                .totalPrice(BigDecimal.ZERO)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        return cartRepository.save(cart);
    }

    private CartDTO mapCartToDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setTotalPrice(cart.getTotalPrice());
        dto.setItemCount(cart.getItems().size());
        dto.setItems(cart.getItems().stream().map(item -> {
            CartItemDTO itemDTO = new CartItemDTO();
            itemDTO.setId(item.getId());
            itemDTO.setProductId(item.getProduct().getId());
            itemDTO.setProductName(item.getProduct().getName());
            itemDTO.setProductPrice(item.getProduct().getPrice());
            itemDTO.setQuantity(item.getQuantity());
            itemDTO.setSubtotal(item.getSubtotal());
            return itemDTO;
        }).collect(Collectors.toList()));
        return dto;
    }
}
