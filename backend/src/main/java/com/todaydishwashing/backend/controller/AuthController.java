package com.todaydishwashing.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        // TODO: 调用微信登录接口换取 openid，生成 JWT
        return ResponseEntity.ok(Map.of(
                "token", "mock-jwt-token",
                "nickName", "mock-user",
                "avatarUrl", ""
        ));
    }
}

