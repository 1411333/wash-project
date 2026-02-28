package com.todaydishwashing.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    @PostMapping("/ai/start")
    public ResponseEntity<Map<String, Object>> startAiMatch(@RequestBody Map<String, Object> body) {
        // TODO: 根据 aiLevel / digitLength 等初始化 AI 对战
        return ResponseEntity.ok(Map.of("matchId", "mock-ai-match-id"));
    }

    @PostMapping("/ai/{matchId}/guess")
    public ResponseEntity<Map<String, Object>> submitAiGuess(@PathVariable String matchId,
                                                             @RequestBody Map<String, String> body) {
        // TODO: 处理玩家对 AI 的一次猜测，返回命中结果和 AI 的回合（若需要）
        return ResponseEntity.ok(Map.of("hitCount", 0));
    }

    @GetMapping("/history")
    public ResponseEntity<List<Map<String, Object>>> getHistory() {
        // TODO: 返回当前用户的对战记录（AI + 好友）
        return ResponseEntity.ok(List.of());
    }
}

