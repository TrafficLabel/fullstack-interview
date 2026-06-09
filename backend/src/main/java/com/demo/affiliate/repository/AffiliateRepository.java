package com.demo.affiliate.repository;

import com.demo.affiliate.entity.Affiliate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffiliateRepository extends JpaRepository<Affiliate, Integer> {
}
