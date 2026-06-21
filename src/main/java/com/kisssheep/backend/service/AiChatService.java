package com.kisssheep.backend.service;

import com.kisssheep.backend.common.dto.AiChatRequest;

import java.util.function.Consumer;

public interface AiChatService {
    String chat(AiChatRequest request);

    /**
     * 流式聊天 — 通过回调将增量文本逐个推给调用方
     */
    void chatStream(AiChatRequest request, Consumer<String> onChunk) throws Exception;
}
