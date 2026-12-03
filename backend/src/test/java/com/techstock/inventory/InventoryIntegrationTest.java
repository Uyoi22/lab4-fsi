package com.techstock.inventory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class InventoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnDashboardSummaryWithSeededData() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period").value("2026-12"))
                .andExpect(jsonPath("$.totalProducts").value(20))
                .andExpect(jsonPath("$.criticalCount").value(6))
                .andExpect(jsonPath("$.staleCount").value(4))
                .andExpect(jsonPath("$.reorderCapacity").value(19300.00));
    }

    @Test
    void shouldFilterCriticalAndStaleProducts() throws Exception {
        mockMvc.perform(get("/api/products").param("criticalOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[*].critical", everyItem(is(true))));

        mockMvc.perform(get("/api/products").param("staleOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[*].stale", everyItem(is(true))));
    }

    @Test
    void shouldRejectInvalidProductWithHttp400() throws Exception {
        String invalidPayload = """
                {
                  "sku": "",
                  "name": "Test",
                  "brand": "Dell",
                  "category": "Portátiles",
                  "unitCost": -10,
                  "salePrice": 100,
                  "currentStock": 5,
                  "minStock": 10,
                  "idealStock": 4,
                  "daysInInventory": 10,
                  "supplierId": 1
                }
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.sku").exists());
    }

    @Test
    void shouldGenerateSuggestionsAndApproveOrderUpdatingCommitments() throws Exception {
        mockMvc.perform(get("/api/purchase-orders/suggestions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestions", hasSize(6)))
                .andExpect(jsonPath("$.reorderCapacity").value(19300.00));

        String orderPayload = """
                {
                  "productId": 3,
                  "supplierId": 3,
                  "quantity": 10
                }
                """;

        mockMvc.perform(post("/api/purchase-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalCost").value(1200.00))
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentCommitments").value(30400.00))
                .andExpect(jsonPath("$.reorderCapacity").value(18100.00));
    }
}
