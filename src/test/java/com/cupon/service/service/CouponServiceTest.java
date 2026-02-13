package com.cupon.service.service;

import com.cupon.service.api.dto.CreateCouponRequest;
import com.cupon.service.api.dto.CouponResponse;
import com.cupon.service.domain.Coupon;
import com.cupon.service.repository.CouponRepository;
 import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    private static final Instant FUTURE = Instant.now().plusSeconds(86400);

    @Mock
    private CouponRepository repository;

    @InjectMocks
    private CouponService service;

    @Test
    void create() {
        CreateCouponRequest request = new CreateCouponRequest(
                "AB-C12",
                "Descrição",
                new BigDecimal("1.5"),
                FUTURE,
                false
        );
        Coupon.create("AB-C12", "Descrição", new BigDecimal("1.5"), FUTURE, false);
        when(repository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            return c;
        });

        CouponResponse response = service.create(request);

        assertThat(response.code()).isEqualTo("ABC120");
        assertThat(response.description()).isEqualTo("Descrição");
        assertThat(response.discountValue()).isEqualByComparingTo(new BigDecimal("1.5"));
        assertThat(response.published()).isFalse();
        verify(repository).save(any(Coupon.class));
    }

    @Test
    void getByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não encontrado");
    }

    @Test
    void getByIdOk() {
        UUID id = UUID.randomUUID();
        Coupon coupon = Coupon.create("CODE12", "Desc", new BigDecimal("2"), FUTURE, true);
        when(repository.findById(id)).thenReturn(Optional.of(coupon));

        CouponResponse response = service.getById(id);

        assertThat(response.code()).isEqualTo("CODE12");
        assertThat(response.published()).isTrue();
    }

    @Test
    void deleteById() {
        UUID id = UUID.randomUUID();
        Coupon coupon = Coupon.create("CODE12", "Desc", new BigDecimal("1"), FUTURE, false);
        when(repository.findById(id)).thenReturn(Optional.of(coupon));
        when(repository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        service.deleteById(id);

        assertThat(coupon.isDeleted()).isTrue();
        verify(repository).save(coupon);
    }

    @Test
    void deleteByIdNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteById(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não encontrado");
    }
}
