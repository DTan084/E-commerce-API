package com.ecommerce.api.mapper;

import com.ecommerce.api.dto.request.CartItemRequest;
import com.ecommerce.api.dto.response.CartResponse;
import com.ecommerce.api.entity.Cart;
import com.ecommerce.api.entity.CartItem;
import com.ecommerce.api.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(config = MapperConfig.class)
public interface CartMapper {

    @Mapping(target = "id", source = "cart.id")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "totalPrice", source = "totalPrice")
    CartResponse toResponse(
            Cart cart,
            List<CartResponse.CartItemResponse> items,
            BigDecimal totalPrice);

    @Mapping(target = "id", source = "item.id")
    @Mapping(target = "productId", source = "item.product.id")
    @Mapping(target = "productName", source = "item.product.name")
    @Mapping(target = "unitPrice", source = "item.product.price")
    @Mapping(target = "quantity", source = "item.quantity")
    @Mapping(target = "subTotal", source = "subTotal")
    CartResponse.CartItemResponse toItemResponse(CartItem item, BigDecimal subTotal);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "quantity", source = "request.quantity")
    @Mapping(target = "cart", source = "cart")
    @Mapping(target = "product", source = "product")
    CartItem toEntity(CartItemRequest request, Cart cart, Product product);

}
