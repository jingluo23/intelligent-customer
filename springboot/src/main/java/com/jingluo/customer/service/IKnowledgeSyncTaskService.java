package com.jingluo.customer.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.domain.entity.KnowledgeSync;

import java.util.Map;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 13:55
 * @Desc: 知识同步任务 Service接口(手动重建索引 + 同步历史查询)
 */
public interface IKnowledgeSyncTaskService {

    /**
     * 手动强制重建知识索引, 并把本次结果写入一条同步记录
     *
     * @return 重建统计(rebuilt/itemCount/faqCount/chunkCount/elapsedMs)
     */
    Map<String, Object> rebuildIndex();

    /**
     * 分页查询同步历史(按同步ID降序, 可按同步结果筛选)
     *
     * @param page 分页对象
     * @param syncStatus 同步结果(1已同步 2失败, 传 null 查全部)
     * @return 分页结果
     */
    Page<KnowledgeSync> selectSyncList(Page<KnowledgeSync> page, Integer syncStatus);
}
