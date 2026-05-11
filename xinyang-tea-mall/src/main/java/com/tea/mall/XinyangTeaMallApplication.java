package com.tea.mall;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// 重点看下面这行注解，把原来的替换成这个：
@SpringBootApplication(scanBasePackages = "com.tea.mall")
public class XinyangTeaMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(XinyangTeaMallApplication.class, args);
    }
}