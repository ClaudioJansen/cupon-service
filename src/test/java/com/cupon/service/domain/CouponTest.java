package com.cupon.service.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CouponTest {

    private static final Instant FUTURE = Instant.now().plusSeconds(86400);
    private static final BigDecimal VALID_DISCOUNT = new BigDecimal("1.00");

    @Nested
    class NormalizeCode {

        @Test
        void removeCaracteresEspeciais() {
            assertThat(Coupon.normalizeCode("ABC-123")).isEqualTo("ABC123");
            assertThat(Coupon.normalizeCode("A@B#C$")).isEqualTo("ABC000");
        }

        @Test
        void retornaExatamente6Caracteres() {
            assertThat(Coupon.normalizeCode("AB")).hasSize(6).isEqualTo("AB0000");
            assertThat(Coupon.normalizeCode("ABCDEF123")).isEqualTo("ABCDEF");
        }

        @Test
        void converteParaMaiusculas() {
            assertThat(Coupon.normalizeCode("abc123")).isEqualTo("ABC123");
        }

        @Test
        void rejeitaCodigoNulo() {
            assertThatThrownBy(() -> Coupon.normalizeCode(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("obrigatório");
        }

        @Test
        void rejeitaCodigoEmBranco() {
            assertThatThrownBy(() -> Coupon.normalizeCode("   "))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"@@@", "---", "!!!"})
        void rejeitaApenasCaracteresEspeciais(String code) {
            assertThatThrownBy(() -> Coupon.normalizeCode(code))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("alfanumérico");
        }
    }

    @Nested
    class ValidateDiscountValue {

        @Test
        void aceitaValorMinimo() {
            Coupon.validateDiscountValue(new BigDecimal("0.5"));
        }

        @Test
        void aceitaValorMaiorQueMinimo() {
            Coupon.validateDiscountValue(new BigDecimal("100"));
        }

        @Test
        void rejeitaValorMenorQue05() {
            assertThatThrownBy(() -> Coupon.validateDiscountValue(new BigDecimal("0.4")))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("0.5");
        }

        @Test
        void rejeitaValorNulo() {
            assertThatThrownBy(() -> Coupon.validateDiscountValue(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class ValidateExpirationDate {

        @Test
        void aceitaDataNoFuturo() {
            Coupon.validateExpirationDate(FUTURE);
        }

        @Test
        void rejeitaDataNoPassado() {
            Instant past = Instant.now().minusSeconds(3600);
            assertThatThrownBy(() -> Coupon.validateExpirationDate(past))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("passado");
        }

        @Test
        void rejeitaDataNula() {
            assertThatThrownBy(() -> Coupon.validateExpirationDate(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    class Create {

        @Test
        void criaCupomComDadosValidos() {
            Coupon coupon = Coupon.create("XY-99", "Desc", VALID_DISCOUNT, FUTURE, false);
            assertThat(coupon.getCode()).isEqualTo("XY9900");
            assertThat(coupon.getDescription()).isEqualTo("Desc");
            assertThat(coupon.getDiscountValue()).isEqualByComparingTo(VALID_DISCOUNT);
            assertThat(coupon.getExpirationDate()).isEqualTo(FUTURE);
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.ACTIVE);
            assertThat(coupon.isPublished()).isFalse();
            assertThat(coupon.isRedeemed()).isFalse();
            assertThat(coupon.isDeleted()).isFalse();
        }

        @Test
        void criaCupomJaPublicado() {
            Coupon coupon = Coupon.create("A1B2C3", "Desc", VALID_DISCOUNT, FUTURE, true);
            assertThat(coupon.isPublished()).isTrue();
        }
    }

    @Nested
    class Delete {

        @Test
        void softDeleteMarcaDeletedAtEStatus() {
            Coupon coupon = Coupon.create("CODE12", "Desc", VALID_DISCOUNT, FUTURE, false);
            assertThat(coupon.isDeleted()).isFalse();
            coupon.delete();
            assertThat(coupon.isDeleted()).isTrue();
            assertThat(coupon.getDeletedAt()).isNotNull();
            assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
        }

        @Test
        void naoPermiteDeletarCupomJaDeletado() {
            Coupon coupon = Coupon.create("CODE12", "Desc", VALID_DISCOUNT, FUTURE, false);
            coupon.delete();
            assertThatThrownBy(coupon::delete)
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("já deletado");
        }
    }
}
