package com.jingluo.customer.mapper.chat;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.customer.domain.entity.ChatMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 15:55
 * @Desc: 客户会话消息 Mapper
 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

}
