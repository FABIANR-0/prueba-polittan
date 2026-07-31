package com.coupon.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Data
public class ApplyCouponRequest {

    private Long clientId;

    private Long productId;

    private Integer quantity;

    private String couponCode;

}
