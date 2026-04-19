package com.example.ordermgmt.product;

import com.example.ordermgmt.common.exception.ConflictException;
import com.example.ordermgmt.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ProductRepository productRepository;

    public InventoryService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void reserve(String sku, int quantity) {
        Objects.requireNonNull(sku, "sku must not be null");
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", sku));
        try {
            product.reserveStock(quantity);
        } catch (IllegalStateException ex) {
            log.warn("Insufficient stock: sku={} requested={} available={}",
                    sku, quantity, product.getStockQuantity());
            throw new ConflictException(ex.getMessage());
        }
        log.info("Reserved stock: sku={} quantity={} remaining={}",
                sku, quantity, product.getStockQuantity());
    }

    public void release(String sku, int quantity) {
        Objects.requireNonNull(sku, "sku must not be null");
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", sku));
        product.releaseStock(quantity);
        log.info("Released stock: sku={} quantity={} available={}",
                sku, quantity, product.getStockQuantity());
    }
}
