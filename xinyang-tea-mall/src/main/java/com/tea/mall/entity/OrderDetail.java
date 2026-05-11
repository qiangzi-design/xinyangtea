package com.tea.mall.entity;

import java.math.BigDecimal;

public class OrderDetail {
    private Long id;
    private Long orderId;      // 关联的订单ID
    private Long productId;    // 商品ID
    private String productName;
    private BigDecimal price;
    private Integer count;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}