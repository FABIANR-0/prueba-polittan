package com.coupon.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@AllArgsConstructor
@Getter
public class ApplyCouponResponse {

    private Long purchaseId;

    private String client;

    private String product;

    private BigDecimal subtotal;

    private BigDecimal discount;

    private BigDecimal total;

    private String couponCode;

}
