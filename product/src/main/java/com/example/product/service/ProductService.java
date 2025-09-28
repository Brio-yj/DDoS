package com.example.product.service;

import com.example.product.domain.Product;
import com.example.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }

    public Product get(Long id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("Product not found"));
    }

    @Transactional
    public Product reserve(Long id, int qty) {
        log.info("ProductService.reserve 호출 - id={}, qty={}", id, qty);
        if (qty <= 0) {
            log.warn("reserve 인자 오류 - qty must be positive (given={})", qty);
            throw new IllegalArgumentException("qty must be positive");
        }
        Product p = repo.findByIdForUpdate(id).orElseThrow(() -> {
            log.warn("reserve 실패: 상품 없음 - id={}", id);
            return new NoSuchElementException("Product not found");
        });
        if (p.getStock() < qty) {
            log.warn("reserve 실패: 재고부족 - id={}, stock={}, requested={}", id, p.getStock(), qty);
            throw new IllegalStateException("insufficient stock");
        }
        p.setStock(p.getStock() - qty);
        log.info("reserve 완료(트랜잭션): id={}, remainStock={}", id, p.getStock());
        return p;
    }
}