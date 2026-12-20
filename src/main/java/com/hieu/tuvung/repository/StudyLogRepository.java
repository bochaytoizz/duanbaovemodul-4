package com.hieu.tuvung.repository;

import com.hieu.tuvung.entity.AppUser;
import com.hieu.tuvung.entity.StudyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyLogRepository extends JpaRepository<StudyLog, Long> {
    Optional<StudyLog> findByUserAndStudyDate(AppUser user, LocalDate studyDate);
    List<StudyLog> findByUserAndStudyDateAfterOrderByStudyDateAsc(AppUser user, LocalDate after);
}
