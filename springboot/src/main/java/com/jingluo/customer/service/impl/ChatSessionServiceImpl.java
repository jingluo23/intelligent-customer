package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.ChatSessionStatusEnums;
import com.jingluo.customer.domain.entity.ChatSession;
import com.jingluo.customer.mapper.chat.ChatSessionMapper;
import com.jingluo.customer.service.IChatSessionService;
import com.jingluo.customer.utils.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 17:07
 * @Desc: 客户会话 业务处理类
 */
@Service
public class ChatSessionServiceImpl implements IChatSessionService {

    //会话数据访问层: 会话的增删改查
    private final ChatSessionMapper chatSessionMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public ChatSessionServiceImpl(ChatSessionMapper chatSessionMapper) {
        this.chatSessionMapper = chatSessionMapper;
    }

    /**
     * 分页查询当前登录客户的会话列表
     *
     * @param page 分页对象
     * @param sessionTitle 会话标题(模糊查询)
     * @return 分页结果
     */
    @Override
    public Page<ChatSession> selectSessionList(Page<ChatSession> page, String sessionTitle) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        //客户ID一律取当前登录用户, 不接收前端传入, 保证会话数据隔离
        wrapper.eq(ChatSession::getUserId, SecurityUtils.getUserId());
        //会话标题模糊查询
        wrapper.like(StringUtils.hasText(sessionTitle),
                ChatSession::getSessionTitle, sessionTitle);
        //按更新时间降序, 最近活跃的会话排在最前
        wrapper.orderByDesc(ChatSession::getUpdateTime);

        return chatSessionMapper.selectPage(page, wrapper);
    }

    /**
     * 根据会话 ID查询会话信息(校验归属当前登录客户)
     * @param sessionId 会话 ID
     * @return 会话信息
     */
    @Override
    public ChatSession selectSessionBySessionId(Long sessionId) {
        ChatSession session = chatSessionMapper.selectById(sessionId);
        //不存在或不属于当前客户时统一提示"会话不存在", 不暴露他人会话
        if (Objects.isNull(session) || !SecurityUtils.getUserId().equals(session.getUserId())) {
            throw new RuntimeException(BaseConstants.STRING_MSG_SESSION_NOT_FOUND);
        }

        return session;
    }

    /**
     * 新建会话: 复用当前用户已存在的空白进行中会话, 否则新建一条
     * @return 会话信息(含会话 ID)
     */
    @Override
    public ChatSession insertSession() {
        Long userId = SecurityUtils.getUserId();
        //查询进行中且尚无消息的会话, 避免反复点击堆积空会话
        ChatSession existing = chatSessionMapper.selectOne(
                new LambdaQueryWrapper<ChatSession>()
                        .eq(ChatSession::getUserId, userId)
                        .eq(ChatSession::getSessionStatus, ChatSessionStatusEnums.STATUS_ACTIVE.getStatus())
                        .eq(ChatSession::getMessageCount, BaseConstants.INTEGER_0)
                        .orderByDesc(ChatSession::getSessionId) //按主键降序, 取最新一条
                        .last(BaseConstants.STRING_SQL_LIMIT_1)); //只取一条
        if (Objects.nonNull(existing)) {
            //已有空白会话直接返回, 不再新建
            return existing;
        }

        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setSessionTitle(BaseConstants.STRING_TITLE_NEW_CHAT);
        session.setSessionStatus(ChatSessionStatusEnums.STATUS_ACTIVE.getStatus());
        session.setMessageCount(BaseConstants.INTEGER_0);
        chatSessionMapper.insert(session);

        //插入后自增主键已回填, 直接返回给前端选中
        return session;
    }

    /**
     * 结束会话(幂等): 已结束会话再次调用直接返回成功
     *
     * @param sessionId 会话 ID
     * @return 是否结束成功
     */
    @Override
    public int endSession(Long sessionId) {
        //先校验归属, 不存在或非本人会话直接抛错
        ChatSession session = selectSessionBySessionId(sessionId);
        //已结束会话再次调用直接返回成功, 保证幂等
        if (ChatSessionStatusEnums.STATUS_ENDED.getStatus().equals(session.getSessionStatus())) {
            return BaseConstants.INTEGER_1;
        }

        //只更新状态与结束时间, 不整行覆盖; update_time 由数据库 ON UPDATE 自动刷新
        return chatSessionMapper.update(null, new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getSessionId, sessionId)
                .set(ChatSession::getSessionStatus, ChatSessionStatusEnums.STATUS_ENDED.getStatus())
                .set(ChatSession::getEndTime, new Date()));
    }
}
