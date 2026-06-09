package com.demo.affiliate.controller;

import com.demo.affiliate.dto.GenerateClicksRequest;
import com.demo.affiliate.entity.ClickEvent;
import com.demo.affiliate.entity.ConversionEvent;
import com.demo.affiliate.repository.ClickEventRepository;
import com.demo.affiliate.repository.ConversionEventRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/mock")
public class MockDataController {
    private final ClickEventRepository clickRepo;
    private final ConversionEventRepository conversionRepo;
    private static final List<String> USER_AGENTS = List.of(
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) Safari/605.1",
        "Mozilla/5.0 (Linux; Android 14) Mobile Chrome/120.0",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0) Mobile Safari/604.1",
        "Mozilla/5.0 (X11; Linux x86_64) Firefox/121.0"
    );

    public MockDataController(ClickEventRepository clickRepo, ConversionEventRepository conversionRepo) {
        this.clickRepo = clickRepo;
        this.conversionRepo = conversionRepo;
    }

    @PostMapping("/generate-clicks")
    public ResponseEntity<?> generate(@RequestBody GenerateClicksRequest req) {
        int count = Math.min(req.count() != null ? req.count() : 100, 1000);
        var rng = ThreadLocalRandom.current();
        var clicks = new ArrayList<ClickEvent>();

        for (int i = 0; i < count; i++) {
            var c = new ClickEvent();
            c.setLinkId(req.linkId());
            c.setClickedAt(LocalDateTime.now().minusSeconds(rng.nextLong(30L * 24 * 3600)));
            c.setIpAddress(rng.nextInt(256) + "." + rng.nextInt(256) + "." + rng.nextInt(256) + "." + rng.nextInt(256));
            c.setUserAgent(USER_AGENTS.get(rng.nextInt(USER_AGENTS.size())));
            clicks.add(c);
        }
        var savedClicks = clickRepo.saveAll(clicks);

        // Generate conversions for a subset of clicks
        var conversions = new ArrayList<ConversionEvent>();
        int regs = 0, deps = 0, wds = 0;

        for (var click : savedClicks) {
            // ~40% of clicks get a registration
            if (rng.nextDouble() < 0.4) {
                var reg = new ConversionEvent();
                reg.setClickId(click.getId());
                reg.setType("REGISTRATION");
                reg.setCreatedAt(click.getClickedAt().plusMinutes(rng.nextInt(5, 60)));
                conversions.add(reg);
                regs++;

                // ~50% of registrations get a deposit
                if (rng.nextDouble() < 0.5) {
                    var dep = new ConversionEvent();
                    dep.setClickId(click.getId());
                    dep.setType("DEPOSIT");
                    dep.setAmount(BigDecimal.valueOf(rng.nextDouble(10, 500)).setScale(2, RoundingMode.HALF_UP));
                    dep.setCreatedAt(reg.getCreatedAt().plusMinutes(rng.nextInt(10, 1440)));
                    conversions.add(dep);
                    deps++;

                    // ~30% of depositors make a withdrawal
                    if (rng.nextDouble() < 0.3) {
                        var wd = new ConversionEvent();
                        wd.setClickId(click.getId());
                        wd.setType("WITHDRAWAL");
                        wd.setAmount(BigDecimal.valueOf(rng.nextDouble(5, 200)).setScale(2, RoundingMode.HALF_UP));
                        wd.setCreatedAt(dep.getCreatedAt().plusMinutes(rng.nextInt(60, 4320)));
                        conversions.add(wd);
                        wds++;
                    }
                }
            }
        }
        conversionRepo.saveAll(conversions);

        return ResponseEntity.ok(Map.of(
            "clicks", count,
            "registrations", regs,
            "deposits", deps,
            "withdrawals", wds
        ));
    }
}
