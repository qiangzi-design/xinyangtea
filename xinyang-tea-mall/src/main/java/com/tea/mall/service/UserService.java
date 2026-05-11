package com.tea.mall.service;

import com.tea.mall.dto.AuthRequest;
import com.tea.mall.dto.AuthResponse;
import com.tea.mall.dto.UserDTO;
import com.tea.mall.entity.User;
import com.tea.mall.exception.BusinessException;
import com.tea.mall.repository.UserRepository;
import com.tea.mall.security.CurrentUser;
import com.tea.mall.security.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 注册用户
    public AuthResponse register(AuthRequest request) {
        validateAccount(request.getUsername(), request.getPassword());
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setIsMember(true);
        user.setRole("USER");

        User savedUser = userRepository.save(user);
        String token = tokenService.issueToken(savedUser);
        return new AuthResponse(token, UserDTO.from(savedUser));
    }

    // 登录验证
    public AuthResponse login(String username, String password) {
        validateAccount(username, password);
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if(optionalUser.isPresent()) {
            User user = optionalUser.get();
            if(passwordEncoder.matches(password, user.getPassword())) {
                String token = tokenService.issueToken(user);
                return new AuthResponse(token, UserDTO.from(user)); // 登录成功
            }
        }
        throw new BusinessException("用户名或密码错误");
    }

    // 查询所有用户
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map(UserDTO::from).collect(Collectors.toList());
    }

    // 根据ID查询用户
    public UserDTO getUserById(Long id) {
        User currentUser = CurrentUser.get();
        if (!CurrentUser.isAdmin() && (currentUser == null || !currentUser.getId().equals(id))) {
            throw new BusinessException("只能查看自己的用户信息");
        }
        return userRepository.findById(id).map(UserDTO::from).orElseThrow(() -> new BusinessException("用户不存在"));
    }

    // 更新用户信息
    public UserDTO updateUser(Long id, User user) {
        User currentUser = CurrentUser.get();
        if (!CurrentUser.isAdmin() && (currentUser == null || !currentUser.getId().equals(id))) {
            throw new BusinessException("只能修改自己的用户信息");
        }

        User oldUser = userRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
        oldUser.setPhone(user.getPhone());
        oldUser.setAddress(user.getAddress());
        oldUser.setIsMember(user.getIsMember() == null ? oldUser.getIsMember() : user.getIsMember());
        if (CurrentUser.isAdmin() && user.getRole() != null && !user.getRole().isBlank()) {
            oldUser.setRole(user.getRole());
        }
        return UserDTO.from(userRepository.save(oldUser));
    }

    // 删除用户
    public boolean deleteUser(Long id) {
        if(userRepository.existsById(id)){
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public UserDTO getCurrentUser() {
        User currentUser = CurrentUser.get();
        if (currentUser == null) {
            throw new BusinessException("请先登录");
        }
        return UserDTO.from(currentUser);
    }

    private void validateAccount(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new BusinessException("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            throw new BusinessException("密码至少需要 6 位");
        }
    }
}
