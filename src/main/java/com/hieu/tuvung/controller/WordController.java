package com.hieu.tuvung.controller;

import com.hieu.tuvung.dto.Dtos.*;
import com.hieu.tuvung.entity.*;
import com.hieu.tuvung.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;

/** API từ vựng + ghi nhận học tập + thống kê. Mọi dữ liệu đều theo tài khoản đang đăng nhập. */
@RestController
@RequestMapping("/api")
public class WordController {
    private final WordRepository words;
    private final StudyLogRepository logs;
    private final AppUserRepository users;
    private final AuthController auth;

    public WordController(WordRepository words, StudyLogRepository logs,
                          AppUserRepository users, AuthController auth) {
        this.words = words; this.logs = logs; this.users = users; this.auth = auth;
    }

    private WordResponse toResponse(Word w) {
        return new WordResponse(w.getId(), w.getTerm(), w.getReading(), w.getMeaning(),
                w.getExampleJp(), w.getExampleVi(), w.getTheme(), w.isLearned(), w.isFavorite());
    }

    private Word ownWord(Long id) {
        return words.findByIdAndOwner(id, auth.currentUser())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy từ"));
    }

    @GetMapping("/words")
    public List<WordResponse> list() {
        return words.findByOwnerOrderByThemeAscIdAsc(auth.currentUser())
                .stream().map(this::toResponse).toList();
    }

    @PostMapping("/words")
    public WordResponse create(@Valid @RequestBody WordRequest req) {
        Word w = new Word(auth.currentUser(), req.term(), req.reading(), req.meaning(),
                req.exampleJp(), req.exampleVi(), req.theme());
        return toResponse(words.save(w));
    }

    @PutMapping("/words/{id}")
    public WordResponse update(@PathVariable Long id, @Valid @RequestBody WordRequest req) {
        Word w = ownWord(id);
        w.setTerm(req.term()); w.setReading(req.reading()); w.setMeaning(req.meaning());
        w.setExampleJp(req.exampleJp()); w.setExampleVi(req.exampleVi()); w.setTheme(req.theme());
        return toResponse(words.save(w));
    }

    @DeleteMapping("/words/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        words.delete(ownWord(id));
        return Map.of("message", "Đã xoá");
    }

    @PatchMapping("/words/{id}/learned")
    public WordResponse toggleLearned(@PathVariable Long id) {
        Word w = ownWord(id);
        w.setLearned(!w.isLearned());
        return toResponse(words.save(w));
    }

    @PatchMapping("/words/{id}/favorite")
    public WordResponse toggleFavorite(@PathVariable Long id) {
        Word w = ownWord(id);
        w.setFavorite(!w.isFavorite());
        return toResponse(words.save(w));
    }

    /** Ghi nhận một lượt học/quiz: cộng XP và đánh dấu ngày học hôm nay. */
    @PostMapping("/study")
    public UserResponse study(@RequestBody StudyRequest req) {
        AppUser user = auth.currentUser();
        int xp = Math.max(0, Math.min(req.xp(), 200)); // chặn cộng XP bất thường
        user.addXp(xp);
        users.save(user);
        StudyLog log = logs.findByUserAndStudyDate(user, LocalDate.now())
                .orElseGet(() -> new StudyLog(user, LocalDate.now()));
        log.record(xp);
        logs.save(log);
        return AuthController.toResponse(user);
    }

    /** Nhật ký 60 ngày gần nhất để frontend vẽ biểu đồ 7 ngày + lịch 30 ngày + chuỗi ngày. */
    @GetMapping("/stats")
    public List<DayStat> stats() {
        return logs.findByUserAndStudyDateAfterOrderByStudyDateAsc(
                        auth.currentUser(), LocalDate.now().minusDays(60))
                .stream()
                .map(l -> new DayStat(l.getStudyDate().toString(), l.getActivities(), l.getXpEarned()))
                .toList();
    }
}
