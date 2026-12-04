package com.jingluo.customer.controller.chat;

import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.entity.ChatMessage;
import com.jingluo.customer.service.IChatMessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 15:50
 * @Desc: 客户会话消息
 */
@RestController
@RequestMapping("/chat/message")
public class ChatMessageController extends BaseController {

    //会话消息业务处理层: 消息查询与发送
    private final IChatMessageService chatMessageService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public ChatMessageController(IChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    /**
     * 查询指定会话的全部消息(按消息ID升序)
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @GetMapping("/selectMessagesBySessionId/{sessionId}")
    public AjaxResult selectMessagesBySessionId(@PathVariable Long sessionId) {
        return success(chatMessageService.selectMessagesBySessionId(sessionId));
    }

    /**
     * 发送消息并获取 AI 回答
     *
     * @param chatMessage 请求体(只取 sessionId 与 content, 客户ID与角色由服务层决定)
     * @return AI 回答消息
     */
    @PostMapping("/sendMessage")
    public AjaxResult sendMessage(@RequestBody ChatMessage chatMessage) {
        //只取 sessionId 与 content, 客户ID与角色由 Service 内部决定
        return success(chatMessageService.sendMessage(chatMessage.getSessionId(), chatMessage.getContent()));
    }
}
