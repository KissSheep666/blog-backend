package com.kisssheep.backend.controller;

import com.kisssheep.backend.common.Result;
import com.kisssheep.backend.common.dto.AiChatRequest;
import com.kisssheep.backend.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@RestController
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 非流式 AI 聊天（保留兼容）
     */
    @PostMapping("/ai/chat")
    public Result<Map<String, String>> chat(@RequestBody AiChatRequest request) {
        String reply = aiChatService.chat(request);
        return Result.success(Map.of("reply", reply));
    }

    /**
     * 流式 AI 聊天 — 逐 token 推送到前端
     */
    @PostMapping("/ai/chat/stream")
    public ResponseEntity<StreamingResponseBody> chatStream(@RequestBody AiChatRequest request) {
        StreamingResponseBody body = out -> {
            try {
                aiChatService.chatStream(request, chunk -> {
                    try {
                        out.write(chunk.getBytes(StandardCharsets.UTF_8));
                        out.flush();
                    } catch (Exception ignored) {
                    }
                });
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body(body);
    }
}
