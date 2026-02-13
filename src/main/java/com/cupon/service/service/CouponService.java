package com.cupon.service.service;

import com.cupon.service.api.dto.CreateCouponRequest;
import com.cupon.service.api.dto.CouponResponse;
import com.cupon.service.domain.Coupon;
import com.cupon.service.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CouponService {

    private final CouponRepository repository;

    public CouponService(CouponRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CouponResponse create(CreateCouponRequest request) {
        Coupon coupon = Coupon.create(
                request.code(),
                request.description(),
                request.discountValue(),
                request.expirationDate(),
                request.published()
        );
        coupon = repository.save(coupon);
        return CouponResponse.from(coupon);
    }

    public CouponResponse getById(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cupom não encontrado: " + id));
        return CouponResponse.from(coupon);
    }

    @Transactional
    public void deleteById(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cupom não encontrado: " + id));
        coupon.delete();
        repository.save(coupon);
    }
}
