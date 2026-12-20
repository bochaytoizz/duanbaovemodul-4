package com.hieu.tuvung.entity;

import jakarta.persistence.*;

/** Tài khoản người dùng. Mật khẩu chỉ lưu bản đã băm BCrypt, không lưu gốc. */
@Entity
@Table(name = "app_users")
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    /** Tên hiển thị — điền ở Bước 2 sau khi tạo tài khoản, nên có thể null lúc đầu. */
    private String displayName;

    /** Điểm kinh nghiệm tích lũy khi học/quiz. */
    private int xp = 0;

    public AppUser() {}
    public AppUser(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public int getXp() { return xp; }
    public void addXp(int amount) { this.xp += Math.max(0, amount); }
}
