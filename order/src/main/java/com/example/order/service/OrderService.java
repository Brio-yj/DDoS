package com.example.order.service;

import com.example.order.domain.OrderEntity;
import com.example.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repo;
    private final ProductClient productClient;

    public OrderService(OrderRepository repo, ProductClient productClient) {
        this.repo = repo;
        this.productClient = productClient;
    }

    @Transactional
    public OrderEntity create(Long userId, Long productId, int qty) {
        log.info("OrderService.create 호출 - userId={}, productId={}, qty={}", userId, productId, qty);
        try {
            productClient.reserve(productId, qty);
            OrderEntity saved = repo.save(new OrderEntity(userId, productId, qty, "CREATED"));
            log.info("주문 생성 성공 - orderId={}, userId={}", saved.getId(), userId);
            return saved;
        } catch (Exception e) {
            OrderEntity saved = repo.save(new OrderEntity(userId, productId, qty, "FAILED"));
            log.error("주문 생성 실패 - userId={}, productId={}, reason={}", userId, productId, e.getMessage(), e);
            throw e;
        }
    }

    public OrderEntity get(Long id) {
        return repo.findById(id).orElseThrow();
    }
}
