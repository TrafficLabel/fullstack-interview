package com.demo.affiliate.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_event")
public class ClickEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "link_id")
    private Integer linkId;
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt = LocalDateTime.now();
    @Column(name = "ip_address")
    private String ipAddress;
    @Column(name = "user_agent")
    private String userAgent;
    private String referrer;

    public Integer getId() { return id; }
    public Integer getLinkId() { return linkId; }
    public LocalDateTime getClickedAt() { return clickedAt; }
    public String getIpAddress() { return ipAddress; }
    public String getUserAgent() { return userAgent; }
    public String getReferrer() { return referrer; }
    public void setId(Integer id) { this.id = id; }
    public void setLinkId(Integer linkId) { this.linkId = linkId; }
    public void setClickedAt(LocalDateTime clickedAt) { this.clickedAt = clickedAt; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    public void setReferrer(String referrer) { this.referrer = referrer; }
}
