package com.example.product.controller;

import com.example.product.domain.Product;
import com.example.product.dto.ApiResponse;
import com.example.product.dto.ReserveRequest;
import com.example.product.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);

    private final ProductService svc;
    public ProductController(ProductService svc) { this.svc = svc; }

    @GetMapping("/product/{id}")
    public ResponseEntity<ApiResponse<Product>> get(@PathVariable Long id) {
        log.info("GET /product/{} 요청", id);
        try {
            Product p = svc.get(id);
            log.info("GET /product/{} 성공 - name={}, stock={}", id, p.getName(), p.getStock());
            return ResponseEntity.ok(new ApiResponse<>(true, "OK", p));
        } catch (Exception e) {
            log.error("GET /product/{} 실패", id, e);
            return ResponseEntity.status(404).body(new ApiResponse<>(false, "Not found", null));
        }
    }

    @PostMapping("/product/{id}/reserve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reserve(@PathVariable Long id, @RequestBody ReserveRequest req) {
        log.info("POST /product/{}/reserve 요청 - qty={}", id, req.getQty());
        try {
            Product p = svc.reserve(id, req.getQty());
            log.info("reserve 성공 - productId={}, remainStock={}", p.getId(), p.getStock());
            return ResponseEntity.ok(new ApiResponse<>(true, "Reserved", Map.of(
                    "productId", p.getId(),
                    "remainStock", p.getStock()
            )));
        } catch (IllegalArgumentException e) {
            log.warn("reserve 실패(잘못된 인자) - productId={}, qty={}, reason={}", id, req.getQty(), e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (IllegalStateException e) {
            log.warn("reserve 실패(재고부족) - productId={}, qty={}, reason={}", id, req.getQty(), e.getMessage());
            return ResponseEntity.status(409).body(new ApiResponse<>(false, e.getMessage(), null));
        } catch (Exception e) {
            log.error("reserve 실패 - productId={}, qty={}", id, req.getQty(), e);
            return ResponseEntity.status(500).body(new ApiResponse<>(false, "Internal error", null));
        }
    }

    @GetMapping("/health")
    public Map<String,String> health() { return Map.of("status","UP"); }
}
