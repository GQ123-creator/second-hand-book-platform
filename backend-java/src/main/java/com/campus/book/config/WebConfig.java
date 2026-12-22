package com.campus.book.config;

import com.campus.book.common.AdminInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 登录认证拦截器
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register"
                );

        // 管理员权限拦截器 —— 匹配所有 controller 中的 admin 路径
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns(
                        "/api/user/list", "/api/user/audit/**", "/api/user/toggle/**", "/api/user/reset-password/**",
                        "/api/category/add", "/api/category/update/**", "/api/category/delete/**",
                        "/api/book/admin/**",
                        "/api/order/admin/**",
                        "/api/message/admin/**"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
