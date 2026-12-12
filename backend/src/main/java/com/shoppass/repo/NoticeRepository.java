package com.shoppass.repo;

import com.shoppass.model.Notice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    long countByMemberIdAndReadFlagFalse(Long memberId);
}
