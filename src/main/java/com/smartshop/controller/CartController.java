package com.smartshop.controller;

import com.smartshop.dto.CartDTO;
import com.smartshop.dto.CartItemDTO;
import com.smartshop.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping Cart Management API")
@PreAuthorize("hasRole('USER')")
@SecurityRequirement(name = "Bearer Authentication")
public class CartController {

    private final CartService cartService;

    @Operation(summary = "Get user cart", description = "Retrieve the shopping cart for the authenticated user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping
    public ResponseEntity<CartDTO> getCart() {
        log.info("Get cart request");
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(cart);
    }

    @Operation(summary = "Add product to cart", description = "Add a product to the shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product added to cart successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or insufficient stock"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Product or user not found")
    })
    @PostMapping("/add")
    public ResponseEntity<CartDTO> addToCart(@Valid @RequestBody CartItemDTO cartItemDTO) {
        log.info("Add to cart request - productId: {}, quantity: {}", cartItemDTO.getProductId(), cartItemDTO.getQuantity());
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.addToCart(userId, cartItemDTO);
        return ResponseEntity.ok(cart);
    }

    @Operation(summary = "Update cart item quantity", description = "Update the quantity of a product in the cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quantity updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid quantity or insufficient stock"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @PutMapping("/update/{itemId}")
    public ResponseEntity<CartDTO> updateQuantity(
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        log.info("Update cart quantity request - itemId: {}, quantity: {}", itemId, quantity);
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.updateCartItemQuantity(userId, itemId, quantity);
        return ResponseEntity.ok(cart);
    }

    @Operation(summary = "Remove product from cart", description = "Remove a product from the shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product removed from cart"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Cart item not found")
    })
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<CartDTO> removeFromCart(@PathVariable Long itemId) {
        log.info("Remove from cart request - itemId: {}", itemId);
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.removeFromCart(userId, itemId);
        return ResponseEntity.ok(cart);
    }

    @Operation(summary = "Clear cart", description = "Remove all products from the shopping cart")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cart cleared successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Cart not found")
    })
    @DeleteMapping("/clear")
    public ResponseEntity<CartDTO> clearCart() {
        log.info("Clear cart request");
        Long userId = getCurrentUserId();
        CartDTO cart = cartService.clearCart(userId);
        return ResponseEntity.ok(cart);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        // In a real scenario, you would fetch the user ID from the database using the username
        // For now, we'll return a placeholder - this should be implemented based on your user management
        return 1L; // This should be replaced with actual user ID retrieval
    }
}
