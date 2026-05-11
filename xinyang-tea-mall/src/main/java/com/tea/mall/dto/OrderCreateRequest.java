package com.tea.mall.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequest {
    private String recipient;       // 收货人
    private String phone;           // 收货电话
    private String address;         // 收货地址
    private List<Item> items;       // 前端只提交商品ID和数量，价格由后端重新计算

    @Data
    public static class Item {
        private Long productId;     // 商品ID
        private Integer quantity;   // 购买数量
    }
}
