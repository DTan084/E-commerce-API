package com.ecommerce.api.service;

import com.ecommerce.api.entity.Cart;
import com.ecommerce.api.entity.CartItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CartPriceCalculator {

    public BigDecimal calculateTotal(Cart cart) {
        if (cart == null || cart.getItems() == null) {
            return BigDecimal.ZERO;
        }
        return cart.getItems().stream()
                .map(this::calculateSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateSubTotal(CartItem item) {
        if (item == null || item.getProduct() == null
                || item.getProduct().getPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }
        return item.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
    }
}
