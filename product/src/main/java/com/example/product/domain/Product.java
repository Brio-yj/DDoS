package com.example.product.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "PRODUCT")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String name;

    @Column(nullable=false)
    private int stock;

    public Product() {}
    public Product(String name, int stock) { this.name = name; this.stock = stock; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getStock() { return stock; }
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setStock(int stock) { this.stock = stock; }
}
