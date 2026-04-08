package org.webrys.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductAggregationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAggregatedResponseWithPersonalization() throws Exception {
        mockMvc.perform(get("/api/v1/products/P-100")
                        .param("market", "pl-PL")
                        .param("customerId", "C-77"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value("P-100"))
                .andExpect(jsonPath("$.market").value("pl-PL"))
                .andExpect(jsonPath("$.catalog.name").value("Bearing P-100"))
                .andExpect(jsonPath("$.price.available").value(true))
                .andExpect(jsonPath("$.availability.known").value(true))
                .andExpect(jsonPath("$.customer.personalized").value(true))
                .andExpect(jsonPath("$.customer.customerId").value("C-77"));
    }

    @Test
    void shouldReturnStandardResponseWhenCustomerIdMissing() throws Exception {
        mockMvc.perform(get("/api/v1/products/P-100")
                        .param("market", "pl-PL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customer.personalized").value(false))
                .andExpect(jsonPath("$.customer.customerId").isEmpty())
                .andExpect(jsonPath("$.customer.segment").value("standard"));
    }

    @Test
    void shouldReturnBadRequestForInvalidMarketFormat() throws Exception {
        mockMvc.perform(get("/api/v1/products/P-100")
                        .param("market", "pl_PL"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"));
    }
}
