package com.coupon.dto;

import com.coupon.model.type.DiscountType;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateCouponRequest {

    @NotBlank(message = "Code is required")
    @Size(max = 50, message = "length max is 50 ")
    private String code;

    @Size(max = 255,  message = "length max is 255 ")
    private String description;

    @NotNull(message = "Discount type is required")
    private DiscountType discountType;

    @NotNull(message = "Discount value is required")
    @DecimalMin(value = "0.01", message = "Discount value must be greater than 0")
    private BigDecimal discountValue;

    @DecimalMin(value = "0.00", message = "minimal is 0.00")
    private BigDecimal maxDiscountAmount;

    @DecimalMin(value = "0.00", message = "minimal is 0.00")
    private BigDecimal minPurchaseAmount = BigDecimal.ZERO;

    @Positive(message = "Usage limit must be greater than 0")
    private Integer usageLimit;

    @NotNull(message = "Valid from is required")
    private LocalDateTime validFrom;

    @NotNull(message = "Valid until is required")
    private LocalDateTime validUntil;

}
