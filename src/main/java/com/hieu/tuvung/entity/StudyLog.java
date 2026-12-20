package com.hieu.tuvung.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/** Nhật ký học theo ngày — dùng cho chuỗi ngày học, biểu đồ 7 ngày, lịch 30 ngày. */
@Entity
@Table(name = "study_logs", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "study_date"}))
public class StudyLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "study_date", nullable = false)
    private LocalDate studyDate;

    private int activities = 0; // số lượt học/quiz trong ngày
    private int xpEarned = 0;

    public StudyLog() {}
    public StudyLog(AppUser user, LocalDate studyDate) {
        this.user = user; this.studyDate = studyDate;
    }

    public LocalDate getStudyDate() { return studyDate; }
    public int getActivities() { return activities; }
    public int getXpEarned() { return xpEarned; }
    public void record(int xp) { this.activities++; this.xpEarned += Math.max(0, xp); }
}
