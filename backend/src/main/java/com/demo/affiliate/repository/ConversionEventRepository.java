package com.demo.affiliate.repository;

import com.demo.affiliate.entity.ConversionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ConversionEventRepository extends JpaRepository<ConversionEvent, Integer> {
    long countByTypeAndCreatedAtAfter(String type, LocalDateTime after);

    @Query("SELECT CAST(c.createdAt AS LocalDate) as day, c.type, COUNT(c) as cnt, COALESCE(SUM(c.amount),0) as total " +
           "FROM ConversionEvent c WHERE c.createdAt >= :since GROUP BY CAST(c.createdAt AS LocalDate), c.type ORDER BY day")
    List<Object[]> dailyConversionsSince(@Param("since") LocalDateTime since);

    @Query("SELECT c FROM ConversionEvent c WHERE c.clickId IN (SELECT ce.id FROM ClickEvent ce WHERE ce.linkId = :linkId) ORDER BY c.createdAt DESC")
    List<ConversionEvent> findByLinkId(@Param("linkId") Integer linkId);
}
