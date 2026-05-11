package com.tea.mall.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;   // 商品ID
    private String productName; // 下单时的商品名称快照
    private Integer quantity; // 数量
    private BigDecimal unitPrice; // 下单时的商品单价快照
    private BigDecimal subtotal;  // 明细小计
    private String image;     // 下单时的商品图片快照

    @JsonBackReference // 明细返回给前端时不再反向展开订单，避免 JSON 循环
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;      // 所属订单
}
