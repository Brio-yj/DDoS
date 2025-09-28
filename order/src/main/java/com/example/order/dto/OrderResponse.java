package com.example.order.dto;

public class OrderResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private int qty;
    private String status;

    public OrderResponse() {}
    public OrderResponse(Long id, Long userId, Long productId, int qty, String status) {
        this.id=id; this.userId=userId; this.productId=productId; this.qty=qty; this.status=status;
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
