package com.jingluo.customer.controller.chat;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.ChatSession;
import com.jingluo.customer.service.IChatSessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 16:34
 * @Desc: 客户会话
 */
@RestController
@RequestMapping("/chat/session")
public class ChatSessionController extends BaseController {

    //会话业务处理层: 会话的查询、新建与结束
    private final IChatSessionService chatSessionService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public ChatSessionController(IChatSessionService chatSessionService) {
        this.chatSessionService = chatSessionService;
    }

    /**
     * 查询当前登录客户的会话列表
     *
     * @param chatSession 查询参数(可传会话标题筛选)
     * @return 分页的会话列表
     */
    @GetMapping("/selectSessionList")
    public TableDataInfo selectSessionList(ChatSession chatSession) {
        //客户ID由 Service 从登录信息取, 前端只传标题筛选
        Page<ChatSession> page = chatSessionService.selectSessionList(startPage(), chatSession.getSessionTitle());
        return getDataTable(page);
    }

    /**
     * 根据会话 ID查询会话信息
     *
     * @param sessionId 会话ID
     * @return 会话信息
     */
    @GetMapping("/selectSessionBySessionId/{sessionId}")
    public AjaxResult selectSessionBySessionId(@PathVariable Long sessionId) {
        return success(chatSessionService.selectSessionBySessionId(sessionId));
    }

    /**
     * 新建会话(复用已有空白会话)
     *
     * @return 新建或复用的会话信息
     */
    @PostMapping("/insertSession")
    public AjaxResult insertSession() {
        return success(chatSessionService.insertSession());
    }

    /**
     * 结束会话
     *
     * @param sessionId 会话ID
     * @return 是否结束成功
     */
    @PutMapping("/endSession/{sessionId}")
    public AjaxResult endSession(@PathVariable Long sessionId) {
        return toAjax(chatSessionService.endSession(sessionId));
    }
}
