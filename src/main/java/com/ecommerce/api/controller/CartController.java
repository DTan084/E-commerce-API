package com.ecommerce.api.controller;

import com.ecommerce.api.constant.ApiConstants;
import com.ecommerce.api.dto.request.CartItemRequest;
import com.ecommerce.api.dto.response.ApiResponse;
import com.ecommerce.api.dto.response.CartResponse;
import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('" + Authorities.CART_READ_OWN + "')")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(Authentication authentication) {
        CartResponse cart = cartService.getCart(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(cart, ApiConstants.CART_RETRIEVED));
    }

    @PostMapping("/items")
    @PreAuthorize("hasAuthority('" + Authorities.CART_ITEM_ADD_OWN + "')")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            Authentication authentication,
            @Valid @RequestBody CartItemRequest request) {
        
        CartResponse cart = cartService.addToCart(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success(cart, ApiConstants.ITEM_ADDED_TO_CART));
    }

    @DeleteMapping("/items/{productId}")
    @PreAuthorize("hasAuthority('" + Authorities.CART_ITEM_REMOVE_OWN + "')")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            Authentication authentication,
            @PathVariable Long productId) {
        
        CartResponse cart = cartService.removeProductFromCart(authentication.getName(), productId);
        return ResponseEntity.ok(ApiResponse.success(cart, ApiConstants.ITEM_REMOVED_FROM_CART));
    }
}
