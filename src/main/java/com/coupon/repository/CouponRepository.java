package com.coupon.repository;

import com.coupon.model.Coupon;
import com.coupon.model.type.CouponStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon>  findByCode(String couponCode);

    boolean existsByCode(String code);

    List<Coupon> findByStatus(CouponStatus couponStatus);
}
