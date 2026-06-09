package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.response.OrderResponse;
import com.ecommerce.api.entity.Order;
import com.ecommerce.api.entity.OrderItem;
import com.ecommerce.api.entity.Product;
import com.ecommerce.api.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {

    private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

    @Test
    void shouldMapOrderDateNestedItemsAndLists() {
        Product product = Product.builder().id(2L).name("Monitor").build();
        OrderItem item = OrderItem.builder()
                .product(product)
                .quantity(2)
                .priceAtTime(new BigDecimal("200.00"))
                .build();
        Order order = Order.builder()
                .id(1L)
                .totalAmount(new BigDecimal("400.00"))
                .status(OrderStatus.PENDING)
                .build();
        LocalDateTime orderDate = LocalDateTime.of(2026, 6, 8, 12, 0);
        order.setCreatedAt(orderDate);
        order.setItems(List.of(item));

        OrderResponse response = mapper.toResponse(order);

        assertNull(mapper.toResponse(null));
        assertAll(
                () -> assertEquals(orderDate, response.getOrderDate()),
                () -> assertEquals(2L, response.getItems().get(0).getProductId()),
                () -> assertEquals("Monitor", response.getItems().get(0).getProductName()),
                () -> assertEquals(1, mapper.toResponseList(List.of(order)).size())
        );
    }
}
