package com.demo.affiliate.controller;

import com.demo.affiliate.dto.CreateLinkRequest;
import com.demo.affiliate.dto.PageResponse;
import com.demo.affiliate.entity.Link;
import com.demo.affiliate.repository.ClickEventRepository;
import com.demo.affiliate.repository.LinkRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LinkController {
    private final LinkRepository linkRepo;
    private final ClickEventRepository clickRepo;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";

    public LinkController(LinkRepository linkRepo, ClickEventRepository clickRepo) {
        this.linkRepo = linkRepo;
        this.clickRepo = clickRepo;
    }

    @GetMapping("/affiliates/{affiliateId}/links")
    public PageResponse<?> list(@PathVariable Integer affiliateId,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        var p = linkRepo.findByAffiliateId(affiliateId, PageRequest.of(page, size));
        var content = p.getContent().stream().map(l -> Map.of(
            "id", (Object) l.getId(), "name", l.getName(), "key", l.getKey(),
            "targetUrl", l.getTargetUrl(), "createdAt", l.getCreatedAt(),
            "clickCount", clickRepo.countByLinkId(l.getId())
        )).toList();
        return new PageResponse<>(content, p.getTotalElements(), p.getTotalPages(), page, size);
    }

    @PostMapping("/affiliates/{affiliateId}/links")
    public ResponseEntity<?> create(@PathVariable Integer affiliateId, @Valid @RequestBody CreateLinkRequest req) {
        var link = new Link();
        link.setAffiliateId(affiliateId);
        link.setName(req.name());
        link.setTargetUrl(req.targetUrl());
        link.setKey(generateKey());
        return ResponseEntity.ok(linkRepo.save(link));
    }

    @GetMapping("/links/{id}")
    public ResponseEntity<?> get(@PathVariable Integer id,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "50") int size) {
        return linkRepo.findById(id).map(l -> {
            var clicks = clickRepo.findByLinkIdOrderByClickedAtDesc(l.getId(), PageRequest.of(page, size));
            return ResponseEntity.ok(Map.of(
                "id", (Object) l.getId(), "name", l.getName(), "key", l.getKey(),
                "targetUrl", l.getTargetUrl(), "createdAt", l.getCreatedAt(),
                "affiliateId", l.getAffiliateId(),
                "clickCount", clickRepo.countByLinkId(l.getId()),
                "clicks", new PageResponse<>(clicks.getContent(), clicks.getTotalElements(), clicks.getTotalPages(), page, size)
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    private String generateKey() {
        String key;
        do {
            StringBuilder sb = new StringBuilder(8);
            for (int i = 0; i < 8; i++) sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
            key = sb.toString();
        } while (linkRepo.existsByKey(key));
        return key;
    }
}
