package com.ecommerce.api.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ecommerce.api.dto.request.ProductSearchRequest;
import com.ecommerce.api.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    void shouldDocumentSearchRequestAsIndividualQueryParameters() throws Exception {
        String response = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode parameters = objectMapper.readTree(response)
                .path("paths")
                .path("/api/v1/products/search")
                .path("get")
                .path("parameters");

        List<String> parameterNames = new ArrayList<>();
        parameters.forEach(parameter -> parameterNames.add(parameter.path("name").asText()));

        assertFalse(parameterNames.contains("request"));
        assertFalse(parameterNames.contains("categoryId"));
        assertTrue(parameterNames.containsAll(List.of(
                "name", "categoryIds", "minPrice", "maxPrice",
                "page", "size", "sortBy", "direction")));

        JsonNode categoryIds = findParameter(parameters, "categoryIds");
        assertEquals("query", categoryIds.path("in").asText());
        assertEquals("form", categoryIds.path("style").asText());
        assertFalse(categoryIds.path("explode").asBoolean());
        assertEquals("array", categoryIds.path("schema").path("type").asText());
    }

    @Test
    void shouldBindCommaSeparatedCategoryIds() throws Exception {
        when(productService.getFilteredProducts(any())).thenReturn(Page.empty());

        mockMvc.perform(get("/api/v1/products/search")
                        .param("categoryIds", "1,2"))
                .andExpect(status().isOk());

        ArgumentCaptor<ProductSearchRequest> requestCaptor =
                ArgumentCaptor.forClass(ProductSearchRequest.class);
        verify(productService).getFilteredProducts(requestCaptor.capture());
        assertEquals(List.of(1L, 2L), requestCaptor.getValue().getCategoryIds());
    }

    @Test
    void shouldDocumentRbacAdministrationEndpoints() throws Exception {
        JsonNode paths = objectMapper.readTree(mockMvc.perform(get("/v3/api-docs"))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString())
                .path("paths");

        assertTrue(paths.has("/api/v1/admin/permissions"));
        assertTrue(paths.has("/api/v1/admin/roles"));
        assertTrue(paths.has("/api/v1/admin/roles/{roleId}"));
        assertTrue(paths.has("/api/v1/admin/roles/{roleId}/permissions"));
        assertTrue(paths.has("/api/v1/admin/users"));
        assertTrue(paths.has("/api/v1/admin/users/{userId}/roles"));
    }

    private JsonNode findParameter(JsonNode parameters, String name) {
        for (JsonNode parameter : parameters) {
            if (name.equals(parameter.path("name").asText())) {
                return parameter;
            }
        }
        return objectMapper.createObjectNode();
    }
}
