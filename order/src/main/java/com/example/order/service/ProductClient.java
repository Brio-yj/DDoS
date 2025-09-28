package com.example.order.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class ProductClient {
    private static final Logger log = LoggerFactory.getLogger(ProductClient.class);

    private final RestTemplate rt;
    private final String productBaseUrl;

    public ProductClient(RestTemplate rt, @Value("${product.baseUrl}") String productBaseUrl) {
        this.rt = rt;
        this.productBaseUrl = productBaseUrl;
    }

    public void reserve(Long productId, int qty) {
        String url = productBaseUrl + "/product/" + productId + "/reserve";
        Map<String, Object> body = Map.of("qty", qty);
        log.info("ProductClient: reserve 호출 - url={}, body={}", url, body);
        ResponseEntity<Map> r = rt.postForEntity(url, body, Map.class);
        log.info("ProductClient: reserve 응답 - status={}, body={}", r.getStatusCode(), r.getBody());
        if (!r.getStatusCode().is2xxSuccessful()) {
            log.error("ProductClient: reserve 실패 - status={}", r.getStatusCode());
            throw new IllegalStateException("reserve failed with status " + r.getStatusCode());
        }
    }
}
