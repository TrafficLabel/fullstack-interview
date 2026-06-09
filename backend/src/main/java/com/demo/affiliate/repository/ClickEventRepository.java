package com.demo.affiliate.repository;

import com.demo.affiliate.entity.ClickEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ClickEventRepository extends JpaRepository<ClickEvent, Integer> {
    long countByLinkId(Integer linkId);
    Page<ClickEvent> findByLinkIdOrderByClickedAtDesc(Integer linkId, Pageable pageable);
    long countByClickedAtAfter(LocalDateTime after);

    @Query("SELECT CAST(c.clickedAt AS LocalDate) as day, COUNT(c) as cnt FROM ClickEvent c WHERE c.clickedAt >= :since GROUP BY CAST(c.clickedAt AS LocalDate) ORDER BY day")
    List<Object[]> dailyClicksSince(@Param("since") LocalDateTime since);

    @Query("SELECT COUNT(c) FROM ClickEvent c WHERE c.linkId IN (SELECT l.id FROM Link l WHERE l.affiliateId = :affiliateId)")
    long countByAffiliateId(@Param("affiliateId") Integer affiliateId);
}
