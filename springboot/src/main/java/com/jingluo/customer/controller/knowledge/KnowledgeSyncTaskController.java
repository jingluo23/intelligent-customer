package com.jingluo.customer.controller.knowledge;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.KnowledgeSync;
import com.jingluo.customer.service.IKnowledgeSyncTaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 13:50
 * @Desc: 知识同步任务(手动重建索引与同步历史)
 * @Note: 与 KnowledgeSyncController(状态查询)共用 /knowledge/sync 前缀, 子路径互不重复;
 * @Note: 前端最终访问路径: /knowledge/sync/rebuildIndex、/knowledge/sync/selectSyncList
 */
@RestController
@RequestMapping("/knowledge/sync")
public class KnowledgeSyncTaskController extends BaseController {

    //知识同步任务服务: 提供手动重建与同步历史查询
    private final IKnowledgeSyncTaskService knowledgeSyncTaskService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeSyncTaskController(IKnowledgeSyncTaskService knowledgeSyncTaskService) {
        this.knowledgeSyncTaskService = knowledgeSyncTaskService;
    }

    /**
     * 手动重建知识索引: 全量重新向量化, 并把本次结果写入同步记录
     *
     * @return 重建统计(rebuilt/itemCount/faqCount/chunkCount/elapsedMs)
     */
    @PostMapping("/rebuildIndex")
    public AjaxResult rebuildIndex() {
        //调 FastAPI 强制重建: 失败由 Service 先写失败记录再抛 RuntimeException,
        //经 GlobalExceptionHandler 统一转成 {code:500, msg:失败原因} 供前端 toast 展示
        Map<String, Object> result = knowledgeSyncTaskService.rebuildIndex();
        //空库(没有任何 FAQ 与已解析文档块): 重建成功但提示暂无可同步内容
        if (Objects.isNull(result.get(BaseConstants.STRING_KEY_ITEM_COUNT))
            || BaseConstants.INTEGER_0.equals(result.get(BaseConstants.STRING_KEY_ITEM_COUNT))) {
            return AjaxResult.success(BaseConstants.STRING_MSG_KNOWLEDGE_EMPTY, result);
        }

        //正常重建: 返回统计结果供页面展示
        return AjaxResult.success(BaseConstants.STRING_MSG_REBUILD_SUCCESS, result);
    }

    /**
     * 查询同步历史(分页, 可按同步结果筛选)
     *
     * @param syncStatus 同步结果(1已同步 2失败, 传null查全部)
     * @return 分页的同步历史列表
     */
    @GetMapping("/selectSyncList")
    public TableDataInfo selectSyncList(@RequestParam(value = "syncStatus", required = false) Integer syncStatus) {
        //从请求中取分页参数, 按同步ID降序, 可按同步结果筛选
        Page<KnowledgeSync> page = knowledgeSyncTaskService.selectSyncList(startPage(), syncStatus);
        return getDataTable(page);
    }
}
