package com.hieu.tuvung.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.File;

/**
 * Trang chủ: trả thẳng file index.html.
 *
 * Đăng ký rõ ràng ở đây (thay vì chỉ dựa vào cơ chế tự phục vụ
 * static resource mặc định của Spring Boot) để http://localhost:8080
 * luôn mở được giao diện, kể cả khi chạy trực tiếp từ IntelliJ.
 *
 * Thứ tự tìm file:
 * 1. classpath:/static/index.html (khi build bằng Maven hoặc IntelliJ
 *    đã copy thư mục resources vào classpath — trường hợp bình thường).
 * 2. src/main/resources/static/index.html trên đĩa (dự phòng khi IntelliJ
 *    chưa copy resources vào classpath, nguyên nhân thường gặp của
 *    lỗi Whitelabel Error Page 404 ở trang chủ).
 */
@Controller
public class HomeController {

    @GetMapping(value = {"/", "/index.html"}, produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> home() {
        Resource index = new ClassPathResource("static/index.html");
        if (!index.exists()) {
            File fallback = new File("src/main/resources/static/index.html");
            if (fallback.isFile()) {
                index = new FileSystemResource(fallback);
            }
        }
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(index);
    }
}
