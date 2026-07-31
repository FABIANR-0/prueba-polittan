package com.coupon.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class PurchaseResponse {

    private Long id;

    private String clientName;

    private String productName;

    private String couponCode;

    private Integer quantity;

    private BigDecimal subtotal;

    private BigDecimal discount;

    private BigDecimal total;

    private LocalDateTime dateBuy;

}