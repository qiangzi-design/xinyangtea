package com.tea.mall.dto;

import com.tea.mall.entity.User;
import lombok.Data;

@Data
public class UserDTO {
    private Long id;          // 用户ID
    private String username;  // 用户名
    private String phone;     // 联系电话
    private String address;   // 收货地址
    private Boolean isMember; // 是否会员
    private String role;      // 用户角色

    public static UserDTO from(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setPhone(user.getPhone());
        dto.setAddress(user.getAddress());
        dto.setIsMember(user.getIsMember());
        dto.setRole(user.getRole());
        return dto;
    }
}
