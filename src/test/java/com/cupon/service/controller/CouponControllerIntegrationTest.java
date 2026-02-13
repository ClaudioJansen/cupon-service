package com.cupon.service.controller;

import com.cupon.service.api.dto.CouponResponse;
import com.cupon.service.domain.CouponStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CouponControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final Instant FUTURE = Instant.now().plusSeconds(86400);

    @Test
    void createCoupon() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "code", "XYZ-99",
                "description", "Cupom de teste",
                "discountValue", 1.5,
                "expirationDate", FUTURE.toString(),
                "published", false
        ));

        ResultActions result = mockMvc.perform(post("/coupon")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));

        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("XYZ990"))
                .andExpect(jsonPath("$.description").value("Cupom de teste"))
                .andExpect(jsonPath("$.discountValue").value(1.5))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.published").value(false))
                .andExpect(jsonPath("$.redeemed").value(false))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void createCouponInvalidDiscount() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "code", "ABC123",
                "description", "Desc",
                "discountValue", 0.3,
                "expirationDate", FUTURE.toString(),
                "published", false
        ));

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCouponPastExpiration() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "code", "ABC123",
                "description", "Desc",
                "discountValue", 1,
                "expirationDate", Instant.now().minusSeconds(3600).toString(),
                "published", false
        ));

        mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "code", "GET123",
                "description", "Para GET",
                "discountValue", 2,
                "expirationDate", FUTURE.toString(),
                "published", true
        ));
        String createResponse = mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID id = objectMapper.readValue(createResponse, CouponResponse.class).id();

        mockMvc.perform(get("/coupon/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("GET123"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.published").value(true));
    }

    @Test
    void getByIdNotFound() throws Exception {
        mockMvc.perform(get("/coupon/{id}", UUID.randomUUID()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteById() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "code", "DEL123",
                "description", "Para DELETE",
                "discountValue", 1,
                "expirationDate", FUTURE.toString(),
                "published", false
        ));
        String createResponse = mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID id = objectMapper.readValue(createResponse, CouponResponse.class).id();

        mockMvc.perform(delete("/coupon/{id}", id))
                .andExpect(status().isNoContent());

        String getResponse = mockMvc.perform(get("/coupon/{id}", id))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        CouponResponse after = objectMapper.readValue(getResponse, CouponResponse.class);
        assertThat(after.status()).isEqualTo(CouponStatus.DELETED);
    }

    @Test
    void deleteAlreadyDeleted() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
                "code", "DUP123",
                "description", "Delete duas vezes",
                "discountValue", 1,
                "expirationDate", FUTURE.toString(),
                "published", false
        ));
        String createResponse = mockMvc.perform(post("/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        UUID id = objectMapper.readValue(createResponse, CouponResponse.class).id();

        mockMvc.perform(delete("/coupon/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/coupon/{id}", id)).andExpect(status().isConflict());
    }
}
