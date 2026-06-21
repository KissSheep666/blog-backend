package com.kisssheep.backend.common.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
//请求中存在两个变量 用户给出的 语句 以及 保存的历史对话
public class AiChatRequest {
    private String message;

    /**
     * 聊天历史记录列表
     * 每个元素是一个包含"role"(角色)和"content"(内容)的Map
     * 例如: [{"role": "user", "content": "你好"}, {"role": "assistant", "content": "你好！"}]
     */
    private List<Map<String, String>> history;
}
