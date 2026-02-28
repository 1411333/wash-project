package com.todaydishwashing.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @PostMapping
    public ResponseEntity<Map<String, Object>> createRoom(@RequestBody Map<String, Object> body) {
        // TODO: 基于当前用户创建房间，持久化到数据库
        String roomNo = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return ResponseEntity.ok(Map.of("roomNo", roomNo));
    }

    @PostMapping("/{roomNo}/join")
    public ResponseEntity<Void> joinRoom(@PathVariable String roomNo) {
        // TODO: 校验房间存在/未超时/未满员，将当前用户加入
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{roomNo}/dismiss")
    public ResponseEntity<Void> dismissRoom(@PathVariable String roomNo) {
        // TODO: 校验房主权限，解散房间
        return ResponseEntity.ok().build();
    }
}

