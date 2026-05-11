package com.tea.mall.controller;

import com.tea.mall.dto.ApiResponse;
import com.tea.mall.dto.AuthRequest;
import com.tea.mall.dto.AuthResponse;
import com.tea.mall.dto.UserDTO;
import com.tea.mall.entity.User;
import com.tea.mall.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    // 用户注册
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@RequestBody AuthRequest request){
        return ApiResponse.ok("注册成功", userService.register(request));
    }

    // 用户登录
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@RequestBody AuthRequest request){
        return ApiResponse.ok("登录成功", userService.login(request.getUsername(), request.getPassword()));
    }

    // 查询当前登录用户
    @GetMapping("/me")
    public ApiResponse<UserDTO> getCurrentUser(){
        return ApiResponse.ok(userService.getCurrentUser());
    }

    // 查询所有用户（管理员）
    @GetMapping
    public ApiResponse<List<UserDTO>> getAllUsers(){
        return ApiResponse.ok(userService.getAllUsers());
    }

    // 查询指定用户
    @GetMapping("/{id}")
    public ApiResponse<UserDTO> getUserById(@PathVariable Long id){
        return ApiResponse.ok(userService.getUserById(id));
    }

    // 更新用户信息
    @PutMapping("/{id}")
    public ApiResponse<UserDTO> updateUser(@PathVariable Long id, @RequestBody User user){
        return ApiResponse.ok("用户信息更新成功", userService.updateUser(id, user));
    }

    // 删除用户
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id){
        boolean success = userService.deleteUser(id);
        return success ? ApiResponse.ok("用户删除成功", null) : ApiResponse.fail("用户不存在");
    }
}
