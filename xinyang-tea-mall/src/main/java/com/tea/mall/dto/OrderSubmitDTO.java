package com.tea.mall.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderSubmitDTO {
    private BigDecimal totalPrice;
    private List<ProductItem> items; // 注意这里

    // Getters and Setters
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public List<ProductItem> getItems() { return items; }
    public void setItems(List<ProductItem> items) { this.items = items; }

    // 必须定义这个内部类，否则 Service 里找不到 ProductItem
    public static class ProductItem {
        private Long productId;
        private String productName;
        private Integer count;
        private BigDecimal price;

        // Getters and Setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
    }
}