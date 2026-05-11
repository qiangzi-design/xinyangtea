package com.tea.mall.controller; // 注意包名要和你的一致

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/hello")
    public String sayHello() {
        return "后端启动成功！Hello World!";
    }
}