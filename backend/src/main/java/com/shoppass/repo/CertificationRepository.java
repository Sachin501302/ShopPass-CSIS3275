package com.shoppass.repo;

import com.shoppass.model.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CertificationRepository extends JpaRepository<Certification, Long> {
    List<Certification> findByMemberIdOrderByExpiresOnAsc(Long memberId);
}
