package com.tea.mall.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;           // 下单用户ID
    private BigDecimal totalAmount; // 后端计算后的实付总金额
    private String status;         // 订单状态: 未支付/已支付
    private Boolean memberOrder;   // 下单时是否享受会员折扣
    private String recipient;      // 收货人
    private String phone;          // 收货电话
    private String address;        // 收货地址
    private LocalDateTime createdAt; // 下单时间

    @JsonManagedReference // 序列化订单时包含明细，避免和明细里的订单对象循环引用
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items; // 订单明细
}
