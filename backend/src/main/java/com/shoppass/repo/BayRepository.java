package com.shoppass.repo;

import com.shoppass.model.Bay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface BayRepository extends JpaRepository<Bay, Long> {
    boolean existsByNameIgnoreCase(String name);
    Optional<Bay> findByNameIgnoreCase(String name);
    List<Bay> findByActiveTrueOrderByNameAsc();

    @Query("""
        select distinct b from Bay b left join fetch b.tools t
        where b.active = true
        and (:tool is null or :tool = '' or lower(t.name) like lower(concat('%', :tool, '%')))
        order by b.name
        """)
    List<Bay> findActiveFiltered(@Param("tool") String tool);

    @Query("select b from Bay b left join fetch b.tools where b.id = :id")
    Optional<Bay> findByIdWithTools(@Param("id") Long id);

    @Query("select distinct b from Bay b left join fetch b.tools order by b.name")
    List<Bay> findAllWithTools();
}
