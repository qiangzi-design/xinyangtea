package com.tea.mall;

import com.tea.mall.dto.AuthRequest;
import com.tea.mall.dto.AuthResponse;
import com.tea.mall.dto.OrderCreateRequest;
import com.tea.mall.entity.Order;
import com.tea.mall.entity.Product;
import com.tea.mall.entity.User;
import com.tea.mall.repository.ProductRepository;
import com.tea.mall.repository.UserRepository;
import com.tea.mall.security.CurrentUser;
import com.tea.mall.service.OrderService;
import com.tea.mall.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class MallServiceTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderService orderService;

    @AfterEach
    void cleanCurrentUser() {
        // 测试之间清空线程用户，避免登录态互相污染
        CurrentUser.clear();
    }

    @Test
    void registerShouldHashPasswordAndReturnToken() {
        AuthRequest request = new AuthRequest();
        request.setUsername("test_user");
        request.setPassword("123456");
        request.setPhone("13800138000");

        AuthResponse response = userService.register(request);
        User savedUser = userRepository.findByUsername("test_user").orElseThrow();

        assertNotNull(response.getToken());
        assertNotEquals("123456", savedUser.getPassword());
        assertTrue(new BCryptPasswordEncoder().matches("123456", savedUser.getPassword()));
        assertEquals("USER", response.getUser().getRole());
    }

    @Test
    void createOrderShouldCalculateAmountAndReduceStock() {
        User user = new User();
        user.setUsername("buyer");
        user.setPassword("hashed-password");
        user.setIsMember(true);
        user.setRole("USER");
        user = userRepository.save(user);
        CurrentUser.set(user);

        Product product = new Product();
        product.setName("测试毛尖");
        product.setPrice(new BigDecimal("100.00"));
        product.setStock(5);
        product.setGrade("特级");
        product.setSeason("明前");
        product = productRepository.save(product);

        OrderCreateRequest.Item item = new OrderCreateRequest.Item();
        item.setProductId(product.getId());
        item.setQuantity(2);

        OrderCreateRequest request = new OrderCreateRequest();
        request.setRecipient("张三");
        request.setPhone("13800138000");
        request.setAddress("河南省信阳市");
        request.setItems(List.of(item));

        Order order = orderService.createOrder(request);
        Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

        assertEquals(new BigDecimal("180.0000").stripTrailingZeros(), order.getTotalAmount().stripTrailingZeros());
        assertEquals(3, updatedProduct.getStock());
        assertEquals(1, order.getItems().size());
        assertEquals("测试毛尖", order.getItems().get(0).getProductName());
    }
}
