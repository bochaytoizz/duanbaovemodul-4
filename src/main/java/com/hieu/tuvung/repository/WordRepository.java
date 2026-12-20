package com.hieu.tuvung.repository;

import com.hieu.tuvung.entity.AppUser;
import com.hieu.tuvung.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, Long> {
    List<Word> findByOwnerOrderByThemeAscIdAsc(AppUser owner);
    Optional<Word> findByIdAndOwner(Long id, AppUser owner);
}
