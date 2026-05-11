package com.tea.mall.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token; // 后端签发的访问令牌
    private UserDTO user; // 当前登录用户信息，已去除密码字段
}
