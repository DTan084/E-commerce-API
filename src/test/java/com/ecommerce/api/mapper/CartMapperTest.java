package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.CartItemRequest;
import com.ecommerce.api.dto.response.CartResponse;
import com.ecommerce.api.entity.Cart;
import com.ecommerce.api.entity.CartItem;
import com.ecommerce.api.entity.Product;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartMapperTest {

    private final CartMapper mapper = Mappers.getMapper(CartMapper.class);

    @Test
    void shouldMapNestedItemsAndProvidedTotals() {
        Product product = Product.builder()
                .id(4L)
                .name("Keyboard")
                .price(new BigDecimal("25.50"))
                .build();
        CartItem item = CartItem.builder()
                .id(3L)
                .product(product)
                .quantity(2)
                .build();
        Cart cart = Cart.builder().id(1L).build();
        cart.setItems(List.of(item));

        CartResponse.CartItemResponse itemResponse =
                mapper.toItemResponse(item, new BigDecimal("51.00"));
        CartResponse response =
                mapper.toResponse(cart, List.of(itemResponse), new BigDecimal("51.00"));

        assertAll(
                () -> assertEquals(new BigDecimal("51.00"), response.getTotalPrice()),
                () -> assertEquals(4L, itemResponse.getProductId()),
                () -> assertEquals("Keyboard", itemResponse.getProductName()),
                () -> assertEquals(new BigDecimal("25.50"), itemResponse.getUnitPrice()),
                () -> assertEquals(new BigDecimal("51.00"), itemResponse.getSubTotal())
        );
    }

    @Test
    void shouldHandleNullAndEmptyCartAndCreateCartItem() {
        Cart cart = Cart.builder().id(1L).build();
        Product product = Product.builder().id(2L).name("Mouse").price(BigDecimal.TEN).build();

        CartItem item = mapper.toEntity(new CartItemRequest(2L, 3), cart, product);

        assertNull(mapper.toResponse(null, null, null));
        assertAll(
                () -> assertSame(cart, item.getCart()),
                () -> assertSame(product, item.getProduct()),
                () -> assertEquals(3, item.getQuantity()),
                () -> assertNull(item.getId())
        );
    }
}
