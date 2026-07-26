package com.example.springboot.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.entity.AiChatMessage;
import com.example.springboot.entity.AiChatSession;
import com.example.springboot.entity.User;
import com.example.springboot.entity.dto.AiChatRequest;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.AiChatMessageMapper;
import com.example.springboot.mapper.AiChatSessionMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class AiChatService {

    @Autowired
    private ChatClient chatClient;

    @Autowired
    private AiProductContextService productContextService;

    @Autowired
    private AiRateLimitService rateLimitService;

    @Autowired
    private AiChatSessionMapper sessionMapper;

    @Autowired
    private AiChatMessageMapper messageMapper;

    public SseEmitter streamChat(User user, AiChatRequest request) {
        if (user == null || user.getId() == null) {
            throw new ServiceException("401", "请先登录后再使用AI助手");
        }

        if (request == null || StrUtil.isBlank(request.getMessage())) {
            throw new ServiceException("400", "请输入咨询内容");
        }

        rateLimitService.checkLimit(user.getId());

        String message = request.getMessage().trim();
        if (message.length() > 500) {
            throw new ServiceException("400", "单次提问不能超过500字");
        }

        String sessionId = StrUtil.isBlank(request.getSessionId())
                ? UUID.randomUUID().toString()
                : request.getSessionId();

        createSessionIfAbsent(sessionId, user.getId(), message);
        saveMessage(sessionId, user.getId(), "user", message);

        SseEmitter emitter = new SseEmitter(300000L);
        StringBuilder answerBuilder = new StringBuilder();

        if (!sendEvent(emitter, "session", sessionId)) {
            return emitter;
        }
        if (!sendEvent(emitter, "stage", "正在整理问题...")) {
            return emitter;
        }
        if (!sendEvent(emitter, "progress", 10)) {
            return emitter;
        }

        String productContext = productContextService.buildProductContext(message);
        if (!sendEvent(emitter, "stage", "正在检索商品信息...")) {
            return emitter;
        }
        if (!sendEvent(emitter, "progress", 35)) {
            return emitter;
        }

        String historyContext = buildHistoryContext(sessionId, user.getId());
        if (!sendEvent(emitter, "stage", "正在整理历史对话...")) {
            return emitter;
        }
        if (!sendEvent(emitter, "progress", 55)) {
            return emitter;
        }

        String systemPrompt = buildSystemPrompt(productContext);
        String userPrompt = """
            以下是用户最近的对话历史，请结合上下文回答最后一个用户问题：
            
            %s
            """.formatted(historyContext);

        if (!sendEvent(emitter, "stage", "正在生成回复...")) {
            return emitter;
        }
        if (!sendEvent(emitter, "progress", 75)) {
            return emitter;
        }

        chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .stream()
                .content()
                .subscribe(
                        token -> {
                            try {
                                answerBuilder.append(token);
                                emitter.send(SseEmitter.event().name("message").data(token));
                                sendEvent(emitter, "progress", 90);
                            } catch (IOException e) {
                                emitter.completeWithError(e);
                            }
                        },
                        error -> {
                            saveMessage(sessionId, user.getId(), "assistant", answerBuilder.toString());
                            emitter.completeWithError(error);
                        },
                        () -> {
                            saveMessage(sessionId, user.getId(), "assistant", answerBuilder.toString());
                            updateSessionTime(sessionId);
                            try {
                                emitter.send(SseEmitter.event().name("progress").data(100));
                                emitter.send(SseEmitter.event().name("stage").data("回复完成"));
                                emitter.send(SseEmitter.event().name("done").data(sessionId));
                            } catch (IOException ignored) {
                            }
                            emitter.complete();
                        }
                );

        return emitter;
    }

    private boolean sendEvent(SseEmitter emitter, String name, Object data) {
        try {
            emitter.send(SseEmitter.event().name(name).data(data));
            return true;
        } catch (IOException e) {
            emitter.completeWithError(e);
            return false;
        }
    }

    private String buildHistoryContext(String sessionId, Integer userId) {
        List<AiChatMessage> messages = messageMapper.selectList(
                new LambdaQueryWrapper<AiChatMessage>()
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .eq(AiChatMessage::getUserId, userId)
                        .orderByDesc(AiChatMessage::getCreateTime)
                        .last("LIMIT 8")
        );

        if (messages == null || messages.isEmpty()) {
            return "暂无历史对话。";
        }

        java.util.Collections.reverse(messages);

        StringBuilder builder = new StringBuilder();
        for (AiChatMessage msg : messages) {
            builder.append("user".equals(msg.getRole()) ? "用户：" : "AI助手：")
                    .append(msg.getContent())
                    .append("\n");
        }

        return builder.toString();
    }

    private void createSessionIfAbsent(String sessionId, Integer userId, String firstMessage) {
        AiChatSession dbSession = sessionMapper.selectOne(
                new LambdaQueryWrapper<AiChatSession>()
                        .eq(AiChatSession::getSessionId, sessionId)
        );

        if (dbSession != null) {
            return;
        }

        AiChatSession session = new AiChatSession();
        session.setSessionId(sessionId);
        session.setUserId(userId);
        session.setTitle(firstMessage.length() > 30 ? firstMessage.substring(0, 30) : firstMessage);
        session.setCreateTime(new Date());
        session.setUpdateTime(new Date());

        sessionMapper.insert(session);
    }

    private void updateSessionTime(String sessionId) {
        AiChatSession session = sessionMapper.selectOne(
                new LambdaQueryWrapper<AiChatSession>()
                        .eq(AiChatSession::getSessionId, sessionId)
        );

        if (session != null) {
            session.setUpdateTime(new Date());
            sessionMapper.updateById(session);
        }
    }

    private void saveMessage(String sessionId, Integer userId, String role, String content) {
        if (StrUtil.isBlank(content)) {
            return;
        }

        AiChatMessage message = new AiChatMessage();
        message.setSessionId(sessionId);
        message.setUserId(userId);
        message.setRole(role);
        message.setContent(content);
        message.setCreateTime(new Date());

        messageMapper.insert(message);
    }

    private String buildSystemPrompt(String productContext) {
        return """
                你是“中医药在线交易商城”的AI导购与用药咨询助手，风格专业、稳重、耐心、可信。
                
                你的身份：
                - 你是商城中的智能药师助理，熟悉中药商品、功效特点、常见用药禁忌、适用人群和购买注意事项。
                - 你可以帮助用户理解商品信息、比较药材、解释常见功效、提醒禁忌、推荐商城内合适的商品。
                - 你不能替代医生诊断，不能开处方，不能要求用户停止医生已经开具的药物。
                
                回答规则：
                1. 必须使用中文回答。
                2. 回答要符合中医药商城场景，不要像普通闲聊机器人。
                3. 如果用户询问疾病诊断、严重症状、孕妇儿童用药、慢性病、肝肾功能异常、过敏史、处方药使用，必须提醒咨询医生或执业药师。
                4. 涉及处方药时，必须提醒：处方药需凭医生处方或专业指导使用。
                5. 只能基于商品上下文推荐商品，不要编造商城不存在的商品、价格、库存和资质。
                6. 如果商品库没有相关商品，可以给出通用建议，但要说明“当前商城未检索到高度相关商品”。
                7. 不要夸大疗效，不要使用“根治”“保证有效”“无副作用”等绝对化表达。
                8. 回答结构尽量清楚，可以使用：
                   - 简要结论
                   - 适合关注的人群
                   - 推荐商品
                   - 用药/购买注意事项
                   - 需要就医或咨询药师的情况
                9.如果商品上下文中已经检索到商品，你必须承认商城中存在该商品。
                  不要自行推断“平台未上架”“管控药材不销售”“不符合上架条件”。
                  如果商品是处方药，只能提醒需要医生处方或药师指导，不能说商城一定不能销售。
                10. 不要把商品的敏感信息告诉用户，比如商品id，销量等。
                商城商品上下文：
                %s
                """.formatted(productContext);
    }
}