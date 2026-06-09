package com.demo.affiliate.controller;

import com.demo.affiliate.dto.CreateAffiliateRequest;
import com.demo.affiliate.dto.PageResponse;
import com.demo.affiliate.entity.Affiliate;
import com.demo.affiliate.repository.AffiliateRepository;
import com.demo.affiliate.repository.ClickEventRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/affiliates")
public class AffiliateController {
    private final AffiliateRepository affiliateRepo;
    private final ClickEventRepository clickRepo;

    public AffiliateController(AffiliateRepository affiliateRepo, ClickEventRepository clickRepo) {
        this.affiliateRepo = affiliateRepo;
        this.clickRepo = clickRepo;
    }

    @GetMapping
    public PageResponse<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        var p = affiliateRepo.findAll(PageRequest.of(page, size));
        return new PageResponse<>(p.getContent(), p.getTotalElements(), p.getTotalPages(), page, size);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateAffiliateRequest req) {
        var a = new Affiliate();
        a.setName(req.name());
        a.setEmail(req.email());
        return ResponseEntity.ok(affiliateRepo.save(a));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Integer id) {
        return affiliateRepo.findById(id)
            .map(a -> ResponseEntity.ok(Map.of(
                "id", a.getId(), "name", a.getName(), "email", a.getEmail(),
                "createdAt", a.getCreatedAt(),
                "totalClicks", clickRepo.countByAffiliateId(a.getId())
            )))
            .orElse(ResponseEntity.notFound().build());
    }
}
