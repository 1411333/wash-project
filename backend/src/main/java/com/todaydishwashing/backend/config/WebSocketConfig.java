package com.todaydishwashing.backend.config;

import com.todaydishwashing.backend.ws.RoomWebSocketHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(roomWebSocketHandler(), "/ws/rooms")
                .setAllowedOrigins("*");
    }

    @Bean
    public WebSocketHandler roomWebSocketHandler() {
        return new RoomWebSocketHandler();
    }
}

