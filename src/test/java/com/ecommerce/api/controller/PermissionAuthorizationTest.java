package com.ecommerce.api.controller;

import com.ecommerce.api.security.Authorities;
import com.ecommerce.api.service.CartService;
import com.ecommerce.api.service.CategoryService;
import com.ecommerce.api.service.OrderService;
import com.ecommerce.api.service.ProductService;
import com.ecommerce.api.service.RbacAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PermissionAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private CartService cartService;

    @MockBean
    private OrderService orderService;

    @MockBean
    private RbacAdminService rbacAdminService;

    @Test
    void shouldRequireTheConfiguredAuthorityForEveryProtectedAction() throws Exception {
        for (ProtectedRequest protectedRequest : protectedRequests().toList()) {
            mockMvc.perform(protectedRequest.request()
                            .with(user("user").authorities(
                                    new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                            "UNRELATED_AUTHORITY"))))
                    .andExpect(status().isForbidden());

            mockMvc.perform(protectedRequest.request()
                            .with(user("user").authorities(
                                    new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                            protectedRequest.authority()))))
                    .andExpect(status().is2xxSuccessful());
        }
    }

    @Test
    void shouldKeepProductAndCategoryReadsPublic() throws Exception {
        when(productService.getAllProducts(anyInt(), anyInt(), anyString(), anyString()))
                .thenReturn(Page.empty());
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk());
    }

    private Stream<ProtectedRequest> protectedRequests() {
        String product = """
                {"name":"Phone","description":"Phone","price":100,"stockQuantity":5,"categoryId":1}
                """;
        String category = """
                {"name":"Electronics","description":"Devices"}
                """;
        String cartItem = """
                {"productId":1,"quantity":1}
                """;
        String role = """
                {"name":"SUPPORT","description":"Support team"}
                """;
        String permissions = """
                {"permissionNames":["CART_READ_OWN"]}
                """;
        String roles = """
                {"roleNames":["ROLE_CUSTOMER"]}
                """;

        return Stream.of(
                request(get("/api/v1/cart"), Authorities.CART_READ_OWN),
                request(json(post("/api/v1/cart/items"), cartItem), Authorities.CART_ITEM_ADD_OWN),
                request(delete("/api/v1/cart/items/1"), Authorities.CART_ITEM_REMOVE_OWN),
                request(post("/api/v1/orders/checkout"), Authorities.ORDER_CREATE_OWN),
                request(get("/api/v1/orders/history"), Authorities.ORDER_READ_OWN),
                request(json(post("/api/v1/products"), product), Authorities.PRODUCT_CREATE),
                request(json(put("/api/v1/products/1"), product), Authorities.PRODUCT_UPDATE),
                request(delete("/api/v1/products/1"), Authorities.PRODUCT_DELETE),
                request(json(post("/api/v1/categories"), category), Authorities.CATEGORY_CREATE),
                request(json(put("/api/v1/categories/1"), category), Authorities.CATEGORY_UPDATE),
                request(delete("/api/v1/categories/1"), Authorities.CATEGORY_DELETE),
                request(put("/api/v1/orders/1/status").param("status", "PAID"),
                        Authorities.ORDER_STATUS_UPDATE),
                request(get("/api/v1/admin/roles"), Authorities.ROLE_READ),
                request(json(post("/api/v1/admin/roles"), role), Authorities.ROLE_CREATE),
                request(json(put("/api/v1/admin/roles/1"), role), Authorities.ROLE_UPDATE),
                request(delete("/api/v1/admin/roles/1"), Authorities.ROLE_DELETE),
                request(get("/api/v1/admin/permissions"), Authorities.PERMISSION_READ),
                request(get("/api/v1/admin/users"), Authorities.USER_ROLE_READ),
                request(json(put("/api/v1/admin/users/1/roles"), roles), Authorities.USER_ROLE_ASSIGN)
        );
    }

    private ProtectedRequest request(
            MockHttpServletRequestBuilder request,
            String authority) {
        return new ProtectedRequest(request, authority);
    }

    private MockHttpServletRequestBuilder json(
            MockHttpServletRequestBuilder request,
            String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private record ProtectedRequest(
            MockHttpServletRequestBuilder request,
            String authority) {
    }
}
