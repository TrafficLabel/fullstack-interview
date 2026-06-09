package com.demo.affiliate.controller;

import com.demo.affiliate.repository.ClickEventRepository;
import com.demo.affiliate.repository.ConversionEventRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final ClickEventRepository clickRepo;
    private final ConversionEventRepository conversionRepo;

    public DashboardController(ClickEventRepository clickRepo, ConversionEventRepository conversionRepo) {
        this.clickRepo = clickRepo;
        this.conversionRepo = conversionRepo;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        long clicksToday = clickRepo.countByClickedAtAfter(startOfToday);
        long clicksWeek = clickRepo.countByClickedAtAfter(now.minusDays(7));
        long clicksMonth = clickRepo.countByClickedAtAfter(now.minusDays(30));

        long regsToday = conversionRepo.countByTypeAndCreatedAtAfter("REGISTRATION", startOfToday);
        long regsWeek = conversionRepo.countByTypeAndCreatedAtAfter("REGISTRATION", now.minusDays(7));
        long regsMonth = conversionRepo.countByTypeAndCreatedAtAfter("REGISTRATION", now.minusDays(30));

        long depsToday = conversionRepo.countByTypeAndCreatedAtAfter("DEPOSIT", startOfToday);
        long depsWeek = conversionRepo.countByTypeAndCreatedAtAfter("DEPOSIT", now.minusDays(7));
        long depsMonth = conversionRepo.countByTypeAndCreatedAtAfter("DEPOSIT", now.minusDays(30));

        long wdToday = conversionRepo.countByTypeAndCreatedAtAfter("WITHDRAWAL", startOfToday);
        long wdWeek = conversionRepo.countByTypeAndCreatedAtAfter("WITHDRAWAL", now.minusDays(7));
        long wdMonth = conversionRepo.countByTypeAndCreatedAtAfter("WITHDRAWAL", now.minusDays(30));

        // Daily breakdown
        var dailyClicks = clickRepo.dailyClicksSince(now.minusDays(30));
        var clicksByDay = new LinkedHashMap<String, Long>();
        for (var row : dailyClicks) clicksByDay.put(row[0].toString(), (Long) row[1]);

        var dailyConversions = conversionRepo.dailyConversionsSince(now.minusDays(30));
        var regsByDay = new LinkedHashMap<String, Long>();
        var depsByDay = new LinkedHashMap<String, Object>();
        var wdByDay = new LinkedHashMap<String, Object>();
        for (var row : dailyConversions) {
            String day = row[0].toString();
            String type = (String) row[1];
            long count = (Long) row[2];
            var amount = row[3];
            switch (type) {
                case "REGISTRATION" -> regsByDay.put(day, count);
                case "DEPOSIT" -> depsByDay.put(day, Map.of("count", count, "amount", amount));
                case "WITHDRAWAL" -> wdByDay.put(day, Map.of("count", count, "amount", amount));
            }
        }

        return Map.of(
            "clicks", Map.of("today", clicksToday, "week", clicksWeek, "month", clicksMonth, "daily", clicksByDay),
            "registrations", Map.of("today", regsToday, "week", regsWeek, "month", regsMonth, "daily", regsByDay),
            "deposits", Map.of("today", depsToday, "week", depsWeek, "month", depsMonth, "daily", depsByDay),
            "withdrawals", Map.of("today", wdToday, "week", wdWeek, "month", wdMonth, "daily", wdByDay)
        );
    }
}
