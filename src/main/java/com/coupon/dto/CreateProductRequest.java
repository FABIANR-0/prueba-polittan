package com.coupon.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateProductRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotNull(message = "price in not null")
    @DecimalMin(value = "0.01", message = "price min is 0.01")
    private BigDecimal price;

    @NotNull(message = "stock is not null")
    private Integer stock;

}