package com.demo.affiliate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Link {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "affiliate_id")
    private Integer affiliateId;
    private String name;
    private String key;
    @Column(name = "target_url")
    private String targetUrl;
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Integer getId() { return id; }
    public Integer getAffiliateId() { return affiliateId; }
    public String getName() { return name; }
    public String getKey() { return key; }
    public String getTargetUrl() { return targetUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setId(Integer id) { this.id = id; }
    public void setAffiliateId(Integer affiliateId) { this.affiliateId = affiliateId; }
    public void setName(String name) { this.name = name; }
    public void setKey(String key) { this.key = key; }
    public void setTargetUrl(String targetUrl) { this.targetUrl = targetUrl; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
