package com.tea.mall.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username; // 登录或注册用户名
    private String password; // 登录或注册密码
    private String phone;    // 注册时填写的手机号
    private String address;  // 注册时填写的默认地址
}
