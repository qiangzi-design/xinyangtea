// src/main/java/com/tea/mall/config/WebConfig.java
package com.tea.mall.config;

import com.tea.mall.security.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration // 标记为配置类
public class WebConfig implements WebMvcConfigurer {
    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 允许本地前端开发服务访问后端接口，生产环境应替换成正式域名
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录、注册、商品浏览和静态图片不需要登录，其余业务接口统一检查令牌
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/users/register",
                        "/api/users/login"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录
        String projectPath = System.getProperty("user.dir");
        // 拼接 uploads 文件夹路径，注意结尾的斜杠
        String uploadPath = "file:" + projectPath + File.separator + "uploads" + File.separator;

        // 访问 /images/** 时，去 uploads 文件夹找文件
        registry.addResourceHandler("/images/**")
                .addResourceLocations(uploadPath);
    }
}
