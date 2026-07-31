package com.coupon.scheduler;

import com.coupon.model.Coupon;
import com.coupon.model.type.CouponStatus;
import com.coupon.repository.CouponRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CouponStatusScheduler {

    private final CouponRepository couponRepository;

    @Transactional
    @Scheduled(fixedRate = 300000) // Cada 5 minutos se ejecuta para validar status de cupones
    public void expireCoupons() {

        LocalDateTime now = LocalDateTime.now();

        List<Coupon> activeCoupons = couponRepository.findByStatus(CouponStatus.ACTIVE);

        int updated = 0;

        for (Coupon coupon : activeCoupons) {
            if (coupon.getValidUntil().isBefore(now)) {
                coupon.setStatus(CouponStatus.EXPIRED);
                updated++;
            }
        }

        log.info("Expired {} coupons.", updated);
    }
}