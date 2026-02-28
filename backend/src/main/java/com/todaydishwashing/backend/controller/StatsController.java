package com.todaydishwashing.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> getOverview() {
        // TODO: 返回总体战绩、AI 各等级胜率和好友对战胜率
        return ResponseEntity.ok(Map.of(
                "totalMatches", 0,
                "totalWins", 0,
                "totalLosses", 0,
                "winRate", 0,
                "ai", Map.of(),
                "friend", Map.of()
        ));
    }
}

