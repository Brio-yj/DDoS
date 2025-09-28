package com.example.order.controller;

import com.example.order.config.AuthInterceptor;
import com.example.order.domain.OrderEntity;
import com.example.order.dto.ApiResponse;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService svc;
    public OrderController(OrderService svc) { this.svc = svc; }

    @PostMapping("/order")
    public ResponseEntity<ApiResponse<OrderResponse>> create(@RequestBody CreateOrderRequest req, HttpServletRequest httpReq) {
        log.info("POST /order 요청 - payload productId={}, qty={}", req.getProductId(), req.getQty());
        Long userId = (Long) httpReq.getAttribute(AuthInterceptor.ATTR_USER_ID);
        if (userId == null) {
            log.warn("POST /order 인증 누락");
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthenticated", null));
        }
        try {
            OrderEntity e = svc.create(userId, req.getProductId(), req.getQty());
            log.info("POST /order 성공 - orderId={}", e.getId());
            return ResponseEntity.ok(new ApiResponse<>(true, "CREATED", new OrderResponse(
                    e.getId(), e.getUserId(), e.getProductId(), e.getQty(), e.getStatus()
            )));
        } catch (Exception e) {
            log.error("POST /order 내부 처리 실패", e);
            return ResponseEntity.status(500).body(new ApiResponse<>(false, "Order creation failed", null));
        }
    }

    @GetMapping("/order/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> get(@PathVariable Long id) {
        log.info("GET /order/{} 요청", id);
        OrderEntity e = svc.get(id);
        log.info("GET /order/{} 성공 - status={}", id, e.getStatus());
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", new OrderResponse(
                e.getId(), e.getUserId(), e.getProductId(), e.getQty(), e.getStatus()
        )));
    }

    @GetMapping("/health")
    public Object health() { return java.util.Map.of("status","UP"); }
}
