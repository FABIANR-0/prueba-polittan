package com.coupon.dto;

import com.coupon.model.Coupon;
import com.coupon.model.type.CouponStatus;
import com.coupon.model.type.DiscountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CouponResponse {

    private Long id;

    private String code;

    private String description;

    private DiscountType discountType;

    private BigDecimal discountValue;

    private BigDecimal maxDiscountAmount;

    private BigDecimal minPurchaseAmount;

    private Integer usageLimit;

    private Integer usageCount;

    private LocalDateTime validFrom;

    private LocalDateTime validUntil;

    private CouponStatus status;

    public static CouponResponse fromEntity(Coupon coupon) {
        return CouponResponse.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountType(coupon.getDiscountType())
                .discountValue(coupon.getDiscountValue().setScale(2, RoundingMode.HALF_UP))
                .maxDiscountAmount(coupon.getMaxDiscountAmount() != null
                        ? coupon.getMaxDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                        : null)
                .minPurchaseAmount(coupon.getMinPurchaseAmount().setScale(2, RoundingMode.HALF_UP))
                .usageLimit(coupon.getUsageLimit())
                .usageCount(coupon.getUsageCount())
                .validFrom(coupon.getValidFrom())
                .validUntil(coupon.getValidUntil())
                .status(coupon.getStatus())
                .build();
    }
}
