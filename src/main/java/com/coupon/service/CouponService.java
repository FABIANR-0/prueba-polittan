package com.coupon.service;

import com.coupon.dto.*;
import com.coupon.exception.GeneralException;
import com.coupon.exception.NotFoundException;
import com.coupon.model.Client;
import com.coupon.model.Coupon;
import com.coupon.model.Product;
import com.coupon.model.Purchase;
import com.coupon.model.type.CouponStatus;
import com.coupon.model.type.DiscountType;
import com.coupon.repository.ClientRepository;
import com.coupon.repository.CouponRepository;
import com.coupon.repository.ProductRepository;
import com.coupon.repository.PurchaseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CouponService {

    private final CouponRepository couponRepository;
    private final ProductRepository productRepository;
    private final PurchaseRepository purchaseRepository;
    private final ClientRepository clientRepository;

    public void create(CreateCouponRequest request) {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Starting coupon creation. Code={}", uti, request.getCode());

        if (couponRepository.existsByCode(request.getCode())) {
            log.warn("[{}] Coupon code already exists. Code={}", uti, request.getCode());
            throw new GeneralException("Code coupon already exists");
        }

        Coupon coupon = new Coupon();

        coupon.setCode(request.getCode());
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinPurchaseAmount(request.getMinPurchaseAmount());
        coupon.setMaxDiscountAmount(request.getMaxDiscountAmount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setUsageCount(0);
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidUntil(request.getValidUntil());
        coupon.setStatus(CouponStatus.ACTIVE);

        couponRepository.save(coupon);

        log.info("[{}] Coupon created successfully. Id={} Code={}", uti, coupon.getId(), coupon.getCode());
    }

    public CouponResponse getByd(Long id) {
        String uti = UUID.randomUUID().toString();
        log.info("[{}] Searching coupon. Id={}", uti, id);

        Coupon coupon = findById(id);
        log.info("[{}] Coupon found. Id={} Code={}", uti, coupon.getId(), coupon.getCode());

        return CouponResponse.fromEntity(coupon);
    }


    public List<CouponResponse> getAll() {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Retrieving all coupons.", uti);

        List<CouponResponse> response = couponRepository.findAll()
                .stream()
                .map(CouponResponse::fromEntity)
                .toList();

        log.info("[{}] Coupons found={}", uti, response.size());

        return response;
    }

    public ApplyCouponResponse apply(ApplyCouponRequest request) {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Applying coupon. Client={} Product={} Coupon={} Quantity={}",
                uti,
                request.getClientId(),
                request.getProductId(),
                request.getCouponCode(),
                request.getQuantity());

        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> {
                    log.warn("[{}] Client not found. Id={}", uti, request.getClientId());
                    return new NotFoundException("Client not found");
                });

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> {
                    log.warn("[{}] Product not found. Id={}", uti, request.getProductId());
                    return new NotFoundException("Product not found");
                });

        Coupon coupon = couponRepository.findByCode(request.getCouponCode())
                .orElseThrow(() -> {
                    log.warn("[{}] Coupon not found. Code={}", uti, request.getCouponCode());
                    return new NotFoundException("Coupon not found");
                });

        log.info("[{}] Coupon validated. Code={}", uti, coupon.getCode());

        validateCoupon(coupon);

        if (product.getStock() < request.getQuantity()) {
            log.warn("[{}] Insufficient stock. Stock={} Requested={}",
                    uti,
                    product.getStock(),
                    request.getQuantity());

            throw new GeneralException("The quantity exceeds the product's inventory");
        }

        BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        log.info("[{}] Purchase subtotal={}", uti, subtotal);

        if (subtotal.compareTo(coupon.getMinPurchaseAmount()) < 0) {
            log.warn("[{}] Minimum purchase amount not reached. Required={} Current={}",
                    uti,
                    coupon.getMinPurchaseAmount(),
                    subtotal);

            throw new GeneralException("Minimum purchase amount not reached");
        }

        BigDecimal discount = calculateDiscount(coupon, subtotal);

        BigDecimal total = subtotal.subtract(discount);

        log.info("[{}] Discount={} Total={}", uti, discount, total);

        Purchase purchase = new Purchase();

        purchase.setClient(client);
        purchase.setProduct(product);
        purchase.setCoupon(coupon);
        purchase.setQuantity(request.getQuantity());
        purchase.setSubtotal(subtotal);
        purchase.setDiscount(discount);
        purchase.setTotal(total);

        purchaseRepository.save(purchase);

        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);

        product.setStock(product.getStock() - request.getQuantity());
        productRepository.save(product);

        log.info("[{}] Purchase completed successfully. PurchaseId={} RemainingStock={} CouponUses={}",
                uti,
                purchase.getId(),
                product.getStock(),
                coupon.getUsageCount());

        return new ApplyCouponResponse(
                purchase.getId(),
                client.getFirstName(),
                product.getName(),
                subtotal,
                discount,
                total,
                coupon.getCode()
        );
    }

    public CouponResponse deactivate(Long id) {

        String uti = UUID.randomUUID().toString();
        log.info("[{}] Deactivating coupon. Id={}", uti, id);

        Coupon coupon = findById(id);

        coupon.setStatus(CouponStatus.INACTIVE);

        Coupon saved = couponRepository.save(coupon);
        log.info("[{}] Coupon deactivated successfully. Id={} Code={}", uti, saved.getId(), saved.getCode());

        return CouponResponse.fromEntity(saved);
    }

    private Coupon findById(Long id) {
        return couponRepository.findById(id).orElseThrow(() -> new NotFoundException("Coupon not found"));
    }

    private void validateCoupon(Coupon coupon) {

        LocalDateTime now = LocalDateTime.now();

        if (coupon.getStatus() != CouponStatus.ACTIVE) {
            throw new GeneralException("Coupon inactive or expired");
        }

        if (now.isBefore(coupon.getValidFrom()) || now.isAfter(coupon.getValidUntil())) {

            throw new GeneralException("Coupon expired");
        }

        if (coupon.getUsageLimit() != null &&
                coupon.getUsageCount() >= coupon.getUsageLimit()) {

            throw new GeneralException("Coupon usage exceeded");
        }

    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {

        if (coupon.getDiscountType() == DiscountType.FIXED_AMOUNT) {
            return coupon.getDiscountValue();
        }

        BigDecimal discount = subtotal
                .multiply(coupon.getDiscountValue())
                .divide(BigDecimal.valueOf(100),  2, RoundingMode.HALF_UP);

        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
            discount = coupon.getMaxDiscountAmount();
        }
        return discount;
    }

}
