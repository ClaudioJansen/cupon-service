package com.cupon.service.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponRequest(
        @NotBlank(message = "code é obrigatório")
        String code,

        @NotBlank(message = "description é obrigatório")
        String description,

        @NotNull(message = "discountValue é obrigatório")
        @DecimalMin(value = "0.5", message = "O valor de desconto deve ser no mínimo 0,5")
        BigDecimal discountValue,

        @NotNull(message = "expirationDate é obrigatório")
        Instant expirationDate,

        boolean published
) {
}
