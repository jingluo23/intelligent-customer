package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.ChatSessionStatusEnums;
import com.jingluo.customer.domain.entity.ChatMessage;
import com.jingluo.customer.domain.entity.ChatSession;
import com.jingluo.customer.domain.response.ChatAnswerResult;
import com.jingluo.customer.mapper.chat.ChatMessageMapper;
import com.jingluo.customer.mapper.chat.ChatSessionMapper;
import com.jingluo.customer.service.AiChatClient;
import com.jingluo.customer.service.IChatMessageService;
import com.jingluo.customer.service.IChatSessionService;
import com.jingluo.customer.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 16:57
 * @Desc: 客户会话消息 业务处理类
 */
@Service
public class ChatMessageServiceImpl implements IChatMessageService {

    //消息数据访问层: 客户消息与AI消息的落库、历史查询
    private final ChatMessageMapper chatMessageMapper;

    //会话数据访问层: 会话统计回写与回查
    private final ChatSessionMapper chatSessionMapper;

    //会话业务处理层: 会话归属校验复用
    private final IChatSessionService chatSessionService;

    //智能问答 AI 客户端: 同步调用 FastAPI 获取答案
    private final AiChatClient aiChatClient;

    //JSON 解析器: AI 消息的来源引用序列化
    private final ObjectMapper objectMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public ChatMessageServiceImpl(ChatMessageMapper chatMessageMapper, ChatSessionMapper chatSessionMapper,
        IChatSessionService chatSessionService, AiChatClient aiChatClient, ObjectMapper objectMapper) {
        this.chatMessageMapper = chatMessageMapper;
        this.chatSessionMapper = chatSessionMapper;
        this.chatSessionService = chatSessionService;
        this.aiChatClient = aiChatClient;
        this.objectMapper = objectMapper;
    }

    /**
     * 查询指定会话的全部消息(校验归属当前登录客户, 按消息ID升序)
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @Override
    public List<ChatMessage> selectMessagesBySessionId(Long sessionId) {
        //先校验归属: 不存在或非本人会话统一抛"会话不存在"
        chatSessionService.selectSessionBySessionId(sessionId);

        //按消息ID升序返回完整历史, 已结束会话同样可回看
        return chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getMessageId));
    }

    /**
     * 发送消息: 落库客户消息 -> 调用 AI 问答 -> 落库 AI 消息 -> 回写会话统计
     * @param sessionId 会话ID
     * @param content 客户问题
     * @return 会话、客户消息与 AI 消息
     */
    @Override
    @Transactional
    public Map<String, Object> sendMessage(Long sessionId, String content) {
        // ---------- 1. 内容校验: 去空白后为空不允许发送, 超长截断与 FastAPI 一致 ----------
        String text = !StringUtils.hasText(content) ? BaseConstants.STRING_EMPTY : content.trim();
        if (!StringUtils.hasText(text)) {
            throw new RuntimeException(BaseConstants.STRING_MSG_CHAT_CONTENT_REQUIRED);
        }

        if (text.length() > BaseConstants.INTEGER_MAX_CONTENT_CHARS) {
            text = text.substring(0, BaseConstants.INTEGER_MAX_CONTENT_CHARS);
        }

        // ---------- 2. 会话校验: 归属当前客户, 已结束会话拒绝发送 ----------
        ChatSession session = chatSessionService.selectSessionBySessionId(sessionId);
        if (ChatSessionStatusEnums.STATUS_ENDED.getStatus().equals(session.getSessionStatus())) {
            throw new RuntimeException(BaseConstants.STRING_MSG_CHAT_SESSION_ENDED);
        }

        // ---------- 3. 历史组装: 最近 10 条按时间倒序取出后再反转为升序, 本轮问题不入 history ----------
        List<ChatMessage> recentMessages = chatMessageMapper.selectList(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId)
                .orderByDesc(ChatMessage::getMessageId)
                .last(BaseConstants.STRING_SQL_LIMIT_10));

        List<Map<String, String>> history = new ArrayList<>();
        for (int i = recentMessages.size() - 1; i >= 0; i--) {
            ChatMessage item = recentMessages.get(i);
            Map<String, String> historyItem = new LinkedHashMap<>();
            historyItem.put(BaseConstants.STRING_KEY_ROLE, item.getRole());
            historyItem.put(BaseConstants.STRING_KEY_CONTENT, item.getContent());
            history.add(historyItem);
        }

        // ---------- 4. 落库客户消息(客户ID一律取当前登录用户) ----------
        Long userId = SecurityUtils.getUserId();
        ChatMessage userMessage = new ChatMessage();
        userMessage.setSessionId(sessionId);
        userMessage.setUserId(userId);
        userMessage.setRole(BaseConstants.STRING_ROLE_USER);
        userMessage.setContent(text);
        userMessage.setCreateTime(new Date());
        chatMessageMapper.insert(userMessage);

        // ---------- 5. 调用 AI 问答: 异常直接向上抛, 整轮由事务回滚 ----------
        ChatAnswerResult.ChatAnswer answer = aiChatClient.chat(text, history);

        // ---------- 6. 落库 AI 消息: 答案 + 来源引用(JSON) + 意图元数据 ----------
        String sourcesJson;
        try {
            //无来源时序列化为空数组, 前端统一按数组解析
            sourcesJson = objectMapper.writeValueAsString(
                    CollectionUtils.isEmpty(answer.getSources()) ? new ArrayList<>() : answer.getSources());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(BaseConstants.STRING_MSG_CHAT_SOURCES_SERIALIZE_FAILED);
        }

        String fallbackReason = answer.getFallbackReason();
        if (StringUtils.hasText(fallbackReason)
            && fallbackReason.length() > BaseConstants.INTEGER_MAX_FALLBACK_REASON_CHARS) {
            fallbackReason = fallbackReason.substring(0, BaseConstants.INTEGER_MAX_FALLBACK_REASON_CHARS);
        }

        ChatMessage aiMessage = new ChatMessage();
        aiMessage.setSessionId(sessionId);
        aiMessage.setUserId(userId);
        aiMessage.setRole(BaseConstants.STRING_ROLE_ASSISTANT);
        aiMessage.setContent(answer.getAnswer());
        aiMessage.setSources(sourcesJson);
        if (Objects.nonNull(answer.getIntent())) {
            aiMessage.setIntentCode(answer.getIntent().getIntentCode());
            aiMessage.setIntentName(answer.getIntent().getIntentName());
            aiMessage.setConfidence(answer.getIntent().getConfidence());
            aiMessage.setEmotion(answer.getIntent().getEmotion());
            aiMessage.setUrgency(answer.getIntent().getUrgency());
        }
        aiMessage.setHit(Boolean.TRUE.equals(answer.getHit()) ? BaseConstants.INTEGER_1 : BaseConstants.INTEGER_0);
        aiMessage.setRetrievalTotal(answer.getRetrievalTotal());
        aiMessage.setFallback(Boolean.TRUE.equals(answer.getFallback()) ? BaseConstants.INTEGER_1 : BaseConstants.INTEGER_0);
        aiMessage.setFallbackReason(fallbackReason);
        aiMessage.setAiElapsedMs(answer.getElapsedMs());
        aiMessage.setCreateTime(new Date());
        chatMessageMapper.insert(aiMessage);

        // ---------- 7. 回写会话三列: 消息条数 +2、最后消息时间; 首条消息时用问题生成标题 ----------
        LambdaUpdateWrapper<ChatSession> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ChatSession::getSessionId, sessionId)
                .setSql(BaseConstants.STRING_SQL_MESSAGE_COUNT_PLUS_2)
                .set(ChatSession::getLastMessageTime, new Date());
        if (BaseConstants.INTEGER_0.equals(session.getMessageCount())) {
            String title = text.length() > BaseConstants.INTEGER_MAX_TITLE_CHARS
                ? text.substring(0, BaseConstants.INTEGER_MAX_TITLE_CHARS) : text;
            updateWrapper.set(ChatSession::getSessionTitle, title);
        }
        chatSessionMapper.update(null, updateWrapper);

        // ---------- 8. 返回: 回查更新后会话 + 本轮两条消息, 供前端回填标题与追加气泡 ----------
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(BaseConstants.STRING_KEY_SESSION, chatSessionMapper.selectById(sessionId));
        result.put(BaseConstants.STRING_KEY_USER_MESSAGE, userMessage);
        result.put(BaseConstants.STRING_KEY_AI_MESSAGE, aiMessage);

        return result;
    }
}
