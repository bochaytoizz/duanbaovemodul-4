package com.hieu.tuvung.dto;

import jakarta.validation.constraints.*;

/** Các DTO trao đổi với frontend (JSON). Tách DTO khỏi Entity là thói quen tốt. */
public class Dtos {
    public record RegisterRequest(
            @Email(message = "Email chưa đúng định dạng") @NotBlank String email,
            @Size(min = 6, message = "Mật khẩu cần ít nhất 6 ký tự") String password,
            String confirmPassword) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record ProfileRequest(@NotBlank(message = "Hãy nhập tên hiển thị") String displayName) {}

    public record UserResponse(String email, String displayName, int xp, int level) {}

    public record WordRequest(
            @NotBlank(message = "Hãy nhập từ tiếng Nhật") String term,
            String reading,
            @NotBlank(message = "Hãy nhập nghĩa tiếng Việt") String meaning,
            String exampleJp, String exampleVi,
            @NotBlank String theme) {}

    public record WordResponse(Long id, String term, String reading, String meaning,
                               String exampleJp, String exampleVi, String theme,
                               boolean learned, boolean favorite) {}

    public record StudyRequest(int xp) {}

    public record DayStat(String date, int activities, int xpEarned) {}
}
