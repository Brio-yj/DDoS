package com.example.order.dto;

public class CreateOrderRequest {
    private Long productId;
    private int qty;

    public CreateOrderRequest() {}
    public Long getProductId() { return productId; }
    public int getQty() { return qty; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setQty(int qty) { this.qty = qty; }
}
