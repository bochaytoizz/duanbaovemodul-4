package com.hieu.tuvung;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi động của app.
 * Trong IntelliJ: bấm nút Run (tam giác xanh) cạnh class này là chạy.
 */
@SpringBootApplication
public class TuVungApplication {
    public static void main(String[] args) {
        SpringApplication.run(TuVungApplication.class, args);
        System.out.println(">>> App đã chạy! Mở trình duyệt: http://localhost:8081");
    }
}
