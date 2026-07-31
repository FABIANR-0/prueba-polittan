package com.coupon.exception;

import lombok.Getter;

@Getter
public class GeneralException extends RuntimeException {
    public GeneralException(String error) {
        super(error);
    }
}

