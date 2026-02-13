package com.cupon.service.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coupon")
public class Coupon {

    private static final int CODE_LENGTH = 6;
    private static final BigDecimal MIN_DISCOUNT_VALUE = new BigDecimal("0.5");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = CODE_LENGTH)
    private String code;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private Instant expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponStatus status = CouponStatus.ACTIVE;

    @Column(nullable = false)
    private boolean published;

    @Column(nullable = false)
    private boolean redeemed;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Coupon() {
    }

    public static Coupon create(String code, String description, BigDecimal discountValue,
                               Instant expirationDate, boolean published) {
        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);
        String normalizedCode = normalizeCode(code);

        Coupon coupon = new Coupon();
        coupon.code = normalizedCode;
        coupon.description = description;
        coupon.discountValue = discountValue;
        coupon.expirationDate = expirationDate;
        coupon.published = published;
        coupon.redeemed = false;
        coupon.status = CouponStatus.ACTIVE;
        return coupon;
    }

    public static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue == null || discountValue.compareTo(MIN_DISCOUNT_VALUE) < 0) {
            throw new IllegalArgumentException("O valor de desconto deve ser no mínimo " + MIN_DISCOUNT_VALUE);
        }
    }

    public static void validateExpirationDate(Instant expirationDate) {
        if (expirationDate == null || expirationDate.isBefore(Instant.now())) {
            throw new IllegalArgumentException("A data de expiração não pode ser no passado");
        }
    }

    public static String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("O código do cupom é obrigatório");
        }
        String alphanumeric = code.replaceAll("[^A-Za-z0-9]", "");
        if (alphanumeric.isEmpty()) {
            throw new IllegalArgumentException("O código deve conter ao menos um caractere alfanumérico");
        }
        if (alphanumeric.length() >= CODE_LENGTH) {
            return alphanumeric.substring(0, CODE_LENGTH).toUpperCase();
        }
        return alphanumeric.toUpperCase() + "0".repeat(CODE_LENGTH - alphanumeric.length());
    }

    public void delete() {
        if (isDeleted()) {
            throw new IllegalStateException("Não é possível deletar um cupom já deletado");
        }
        this.deletedAt = Instant.now();
        this.status = CouponStatus.DELETED;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public Instant getExpirationDate() {
        return expirationDate;
    }

    public CouponStatus getStatus() {
        return status;
    }

    public boolean isPublished() {
        return published;
    }

    public boolean isRedeemed() {
        return redeemed;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }
}
