package com.hieu.tuvung.controller;

import com.hieu.tuvung.dto.Dtos.*;
import com.hieu.tuvung.entity.AppUser;
import com.hieu.tuvung.repository.AppUserRepository;
import com.hieu.tuvung.service.SeedService;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

/**
 * API tài khoản. Luồng đúng thứ tự Hieu chốt:
 * Bước 1: tạo tài khoản / đăng nhập bằng email + mật khẩu.
 * Bước 2: điền tên hiển thị (PUT /api/auth/profile).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final SeedService seeder;

    public AuthController(AppUserRepository users, PasswordEncoder encoder,
                          AuthenticationManager authManager, SeedService seeder) {
        this.users = users; this.encoder = encoder;
        this.authManager = authManager; this.seeder = seeder;
    }

    static UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getEmail(), u.getDisplayName(), u.getXp(), u.getXp() / 100 + 1);
    }

    /** Lấy user đang đăng nhập từ session; chưa đăng nhập thì ném 401. */
    AppUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập");
        }
        return users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập"));
    }

    private void loginSession(String email, String rawPassword, HttpServletRequest request) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, rawPassword));
        SecurityContextHolder.getContext().setAuthentication(auth);
        // Lưu vào session để các request sau vẫn đăng nhập (cookie JSESSIONID)
        request.getSession(true).setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req, HttpServletRequest request) {
        String email = req.email().trim().toLowerCase();
        if (req.confirmPassword() != null && !req.confirmPassword().equals(req.password())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu nhập lại chưa khớp."));
        }
        if (users.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Email này đã có tài khoản. Hãy đăng nhập nhé."));
        }
        AppUser user = users.save(new AppUser(email, encoder.encode(req.password())));
        seeder.seedFor(user); // tặng sẵn 48 từ mẫu cho tài khoản mới
        loginSession(email, req.password(), request);
        return ResponseEntity.ok(toResponse(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {
        try {
            loginSession(req.email().trim().toLowerCase(), req.password(), request);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Email hoặc mật khẩu chưa đúng."));
        }
        return ResponseEntity.ok(toResponse(currentUser()));
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return Map.of("message", "Đã đăng xuất");
    }

    @GetMapping("/me")
    public UserResponse me() {
        return toResponse(currentUser());
    }

    /** Bước 2: điền / đổi tên hiển thị sau khi đã có tài khoản. */
    @PutMapping("/profile")
    public UserResponse profile(@Valid @RequestBody ProfileRequest req) {
        AppUser user = currentUser();
        user.setDisplayName(req.displayName().trim());
        return toResponse(users.save(user));
    }
}
