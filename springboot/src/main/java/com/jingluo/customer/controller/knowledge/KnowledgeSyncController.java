package com.jingluo.customer.controller.knowledge;

import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.service.IKnowledgeSyncService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 17:48
 * @Desc: 知识同步
 */
@RestController
@RequestMapping("/knowledge/sync")
public class KnowledgeSyncController extends BaseController {

    //知识同步服务: 提供同步状态查询
    private final IKnowledgeSyncService knowledgeSyncService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeSyncController(IKnowledgeSyncService knowledgeSyncService) {
        this.knowledgeSyncService = knowledgeSyncService;
    }

    /**
     * 查询知识同步状态(MySQL 语料指纹与 FastAPI 索引指纹比对)
     *
     * @return 同步状态、AI 可用性、条数与最近一次同步记录信息
     */
    @GetMapping("/selectSyncStatus")
    public AjaxResult selectSyncStatus() {
        //AI 服务不可达时 Service 会降级返回 aiAvailable=false, 不会抛异常
        return success(knowledgeSyncService.selectSyncStatus());
    }
}
