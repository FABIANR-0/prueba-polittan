package com.coupon.service;

import com.coupon.dto.CreateProductRequest;
import com.coupon.dto.ProductResponse;
import com.coupon.model.Product;
import com.coupon.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public void create(CreateProductRequest request) {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Starting product creation. Name={} Price={} Stock={}",
                uti,
                request.getName(),
                request.getPrice(),
                request.getStock());

        Product product = new Product();

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());

        productRepository.save(product);

        log.info("[{}] Product created successfully. Id={} Name={}",
                uti,
                product.getId(),
                product.getName());
    }

    public List<ProductResponse> getAll() {

        String uti = UUID.randomUUID().toString();

        log.info("[{}] Retrieving all products.", uti);

        List<ProductResponse> response = productRepository.findAll()
                .stream()
                .map(product -> ProductResponse.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .price(product.getPrice())
                        .stock(product.getStock())
                        .build())
                .toList();

        log.info("[{}] Products retrieved successfully. Total={}",
                uti,
                response.size());

        return response;
    }
}