package com.coupon.service;

import com.coupon.dto.PurchaseResponse;
import com.coupon.model.Purchase;
import com.coupon.repository.PurchaseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;

    @Transactional
    public List<PurchaseResponse> getAll() {
        String uti = UUID.randomUUID().toString();

        log.info("[{}] Retrieving all purchases.", uti);

        List<PurchaseResponse> response = purchaseRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();

        log.info("[{}] Purchases retrieved successfully. Total={}",
                uti,
                response.size());

        return response;
    }

    private PurchaseResponse toResponse(Purchase purchase) {
        return PurchaseResponse.builder()
                .id(purchase.getId())
                .clientName(
                        purchase.getClient().getFirstName() + " " +
                                purchase.getClient().getLastName()
                )
                .productName(purchase.getProduct().getName())
                .couponCode(
                        purchase.getCoupon() != null
                                ? purchase.getCoupon().getCode()
                                : null
                )
                .quantity(purchase.getQuantity())
                .subtotal(purchase.getSubtotal())
                .discount(purchase.getDiscount())
                .total(purchase.getTotal())
                .dateBuy(purchase.getCreatedAt())
                .build();
    }
}