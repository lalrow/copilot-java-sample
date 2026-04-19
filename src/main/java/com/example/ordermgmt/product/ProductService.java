package com.example.ordermgmt.product;

import com.example.ordermgmt.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductDTO getBySku(String sku) {
        Objects.requireNonNull(sku, "sku must not be null");
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product", sku));
        return toDTO(product);
    }

    public List<ProductDTO> listProducts() {
        return productRepository.findAll().stream()
                .map(ProductService::toDTO)
                .toList();
    }

    static ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getUnitPrice(),
                product.getStockQuantity()
        );
    }
}
