package com.hieu.tuvung.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Đăng ký rõ ràng nơi lấy file giao diện tĩnh (HTML/CSS/JS/ảnh).
 *
 * Bình thường Spring Boot tự phục vụ thư mục classpath:/static/,
 * nhưng khai báo tường minh ở đây giúp app chạy ổn định khi mở
 * bằng IntelliJ IDEA (tránh lỗi Whitelabel Error Page 404 ở trang chủ
 * nếu cấu hình module/resources chưa được nhận diện đúng).
 *
 * Mỗi handler có 2 nơi tìm file:
 * 1. classpath:/static/ — khi build bằng Maven / IntelliJ copy resources đúng.
 * 2. file:src/main/resources/static/ — dự phòng đọc thẳng từ thư mục
 *    project trên đĩa khi IntelliJ chưa copy resources vào classpath.
 *
 * Lưu ý: các đường dẫn /api/** vẫn do controller xử lý như cũ,
 * resource handler chỉ phục vụ file tĩnh.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/index.html", "/app.js", "/style.css", "/favicon.ico")
                .addResourceLocations("classpath:/static/", "file:src/main/resources/static/");
        registry.addResourceHandler("/assets/**")
                .addResourceLocations("classpath:/static/assets/", "file:src/main/resources/static/assets/");
    }
}
