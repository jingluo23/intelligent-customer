package com.jingluo.customer.mapper.chat;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.customer.domain.entity.ChatSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 15:58
 * @Desc: 客户会话 Mapper
 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

}
