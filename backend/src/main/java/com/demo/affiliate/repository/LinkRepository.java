package com.demo.affiliate.repository;

import com.demo.affiliate.entity.Link;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LinkRepository extends JpaRepository<Link, Integer> {
    Page<Link> findByAffiliateId(Integer affiliateId, Pageable pageable);
    Optional<Link> findByKey(String key);
    boolean existsByKey(String key);
}
