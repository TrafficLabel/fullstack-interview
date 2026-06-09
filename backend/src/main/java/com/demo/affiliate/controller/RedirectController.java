package com.demo.affiliate.controller;

import com.demo.affiliate.entity.ClickEvent;
import com.demo.affiliate.repository.ClickEventRepository;
import com.demo.affiliate.repository.LinkRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class RedirectController {
    private final LinkRepository linkRepo;
    private final ClickRecorder clickRecorder;

    public RedirectController(LinkRepository linkRepo, ClickRecorder clickRecorder) {
        this.linkRepo = linkRepo;
        this.clickRecorder = clickRecorder;
    }

    @GetMapping("/r/{key}")
    public ResponseEntity<Void> redirect(@PathVariable String key, HttpServletRequest request) {
        var linkOpt = linkRepo.findByKey(key);
        if (linkOpt.isEmpty()) return ResponseEntity.notFound().build();
        var link = linkOpt.get();
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) ip = request.getRemoteAddr();
        clickRecorder.record(link.getId(), ip, request.getHeader("User-Agent"), request.getHeader("Referer"));
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(link.getTargetUrl())).build();
    }

    @Service
    public static class ClickRecorder {
        private final ClickEventRepository clickRepo;
        public ClickRecorder(ClickEventRepository clickRepo) { this.clickRepo = clickRepo; }

        @Async
        public void record(Integer linkId, String ip, String userAgent, String referrer) {
            var click = new ClickEvent();
            click.setLinkId(linkId);
            click.setIpAddress(ip);
            click.setUserAgent(userAgent);
            click.setReferrer(referrer);
            clickRepo.save(click);
        }
    }
}
