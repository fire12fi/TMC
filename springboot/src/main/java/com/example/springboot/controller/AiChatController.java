package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.common.Result;
import com.example.springboot.entity.AiChatMessage;
import com.example.springboot.entity.AiChatSession;
import com.example.springboot.entity.User;
import com.example.springboot.entity.dto.AiChatRequest;
import com.example.springboot.mapper.AiChatMessageMapper;
import com.example.springboot.mapper.AiChatSessionMapper;
import com.example.springboot.service.AiChatService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private AiChatSessionMapper sessionMapper;

    @Autowired
    private AiChatMessageMapper messageMapper;

    @PostMapping(value = "/chat/stream", produces = "text/event-stream;charset=UTF-8")
    public SseEmitter streamChat(@RequestBody AiChatRequest request,
                                 jakarta.servlet.http.HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/event-stream;charset=UTF-8");

        User currentUser = TokenUtils.getCurrentUser();
        return aiChatService.streamChat(currentUser, request);
    }

    @GetMapping("/chat/sessions")
    public Result sessions() {
        User currentUser = TokenUtils.getCurrentUser();

        List<AiChatSession> list = sessionMapper.selectList(
                new LambdaQueryWrapper<AiChatSession>()
                        .eq(AiChatSession::getUserId, currentUser.getId())
                        .orderByDesc(AiChatSession::getUpdateTime)
        );

        return Result.success(list);
    }

    @GetMapping("/chat/messages/{sessionId}")
    public Result messages(@PathVariable String sessionId) {
        User currentUser = TokenUtils.getCurrentUser();

        List<AiChatMessage> list = messageMapper.selectList(
                new LambdaQueryWrapper<AiChatMessage>()
                        .eq(AiChatMessage::getUserId, currentUser.getId())
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .orderByAsc(AiChatMessage::getCreateTime)
        );

        return Result.success(list);
    }
}