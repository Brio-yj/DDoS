package com.example.order.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "ORDERS")
public class OrderEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Long userId;

    @Column(nullable=false)
    private Long productId;

    @Column(nullable=false)
    private int qty;

    @Column(nullable=false)
    private String status; // CREATED, FAILED

    public OrderEntity() {}
    public OrderEntity(Long userId, Long productId, int qty, String status) {
        this.userId = userId; this.productId = productId; this.qty = qty; this.status = status;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getProductId() { return productId; }
    public int getQty() { return qty; }
    public String getStatus() { return status; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setQty(int qty) { this.qty = qty; }
    public void setStatus(String status) { this.status = status; }
}
