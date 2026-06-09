package com.ecommerce.api.service;

import com.ecommerce.api.entity.Cart;
import com.ecommerce.api.entity.CartItem;
import com.ecommerce.api.entity.Product;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CartPriceCalculatorTest {

    private final CartPriceCalculator calculator = new CartPriceCalculator();

    @Test
    void shouldCalculateSubTotalAndCartTotal() {
        Product product = Product.builder()
                .price(new BigDecimal("25.50"))
                .build();
        CartItem item = CartItem.builder()
                .product(product)
                .quantity(2)
                .build();
        Cart cart = Cart.builder().build();
        cart.setItems(List.of(item));

        assertEquals(new BigDecimal("51.00"), calculator.calculateSubTotal(item));
        assertEquals(new BigDecimal("51.00"), calculator.calculateTotal(cart));
    }

    @Test
    void shouldReturnZeroForMissingPriceData() {
        Cart emptyCart = Cart.builder().build();

        assertEquals(BigDecimal.ZERO, calculator.calculateTotal(null));
        assertEquals(BigDecimal.ZERO, calculator.calculateTotal(emptyCart));
        assertEquals(BigDecimal.ZERO, calculator.calculateSubTotal(null));
    }
}
