package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.SyncStatusEnums;
import com.jingluo.customer.domain.entity.KnowledgeSync;
import com.jingluo.customer.domain.response.SyncRebuildResult;
import com.jingluo.customer.mapper.knowledge.KnowledgeSyncMapper;
import com.jingluo.customer.service.AiRebuildClient;
import com.jingluo.customer.service.IKnowledgeSyncTaskService;
import com.jingluo.customer.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 13:56
 * @Desc: 知识同步任务 业务处理类
 * @Note: 负责手动重建索引的编排与留痕: 成功/失败都写一条 knowledge_sync 记录。
 * @Note: 失败记录必须在抛出异常前落库, 因此 rebuildIndex 刻意不加 @Transactional:
 * @Note: 加了事务后 RuntimeException 会连带回滚失败记录, 历史里就看不到失败原因了。
 */
@Service
public class KnowledgeSyncTaskServiceImpl implements IKnowledgeSyncTaskService {

    //知识同步数据访问层: 写入同步记录与查询同步历史
    private final KnowledgeSyncMapper knowledgeSyncMapper;

    //AI索引重建客户端: 调用FastAPI强制重建接口
    private final AiRebuildClient aiRebuildClient;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeSyncTaskServiceImpl(KnowledgeSyncMapper knowledgeSyncMapper, AiRebuildClient aiRebuildClient) {
        this.knowledgeSyncMapper = knowledgeSyncMapper;
        this.aiRebuildClient = aiRebuildClient;
    }

    /**
     * 手动重建知识索引: 调 FastAPI 强制全量向量化, 并把结果写入同步记录
     *
     * @return 重建统计(rebuilt/itemCount/faqCount/chunkCount/elapsedMs)
     */
    @Override
    public synchronized Map<String, Object> rebuildIndex() {
        //操作人: 当前登录用户的用户名(接口需登录, 一定存在登录上下文)
        String operator = SecurityUtils.getLoginUser().getUsername();

        //声明重建结果: 成功时由 FastAPI 返回, 失败时走 catch 分支
        SyncRebuildResult.RebuildData data;
        try {
            //调用 FastAPI 强制重建(force=True): 语料加载 -> 分批向量化 -> 写入 Chroma
            data = aiRebuildClient.rebuildIndex();
        } catch (RuntimeException e) {
            //失败留痕: 索引条数/FAQ条数/块条数/耗时均置0, 失败原因截断后入库
            KnowledgeSync failed = getFailedKnowledgeSync(e, operator);
            //单条插入自带原子性: 记录落库后再向上抛, 由全局异常处理器转成 error 响应
            knowledgeSyncMapper.insert(failed);
            throw e;
        }

        //成功留痕: 索引条数/FAQ条数/块条数/耗时, 失败原因置空串(创建时间由表默认值填充)
        KnowledgeSync success = getKnowledgeSync(data, operator);
        knowledgeSyncMapper.insert(success);

        //返回统计结果: 键名与知识同步页面约定一致(空库时 itemCount=0, 由 Controller 给提示)

        return getResult(data, success);
    }

    /**
     * 根据重建结果构建 Map 对象
     *
     * @param data FastAPI返回的重建结果
     * @param success 成功的同步记录
     * @return 统计结果
     */
    private static @NonNull Map<String, Object> getResult(SyncRebuildResult.RebuildData data, KnowledgeSync success) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(BaseConstants.STRING_KEY_REBUILT, Boolean.TRUE.equals(data.getRebuilt()));
        result.put(BaseConstants.STRING_KEY_ITEM_COUNT, success.getItemCount());
        result.put(BaseConstants.STRING_KEY_FAQ_COUNT, success.getFaqCount());
        result.put(BaseConstants.STRING_KEY_CHUNK_COUNT, success.getChunkCount());
        result.put(BaseConstants.STRING_KEY_ELAPSED_MS,
            Objects.isNull(data.getElapsedMs()) ? BaseConstants.LONG_0 : data.getElapsedMs());

        return result;
    }

    /**
     * 根据异常构建 KnowledgeSync 对象
     *
     * @param e 重建过程中抛出的异常
     * @param operator 操作人用户名
     * @return 失败的同步记录(条数/耗时置0, 失败原因截断后填充)
     */
    private static @NonNull KnowledgeSync getFailedKnowledgeSync(RuntimeException e, String operator) {
        String errorMsg = StringUtils.isBlank(e.getMessage()) ? BaseConstants.STRING_MSG_UNKNOWN_ERROR : e.getMessage();
        // 超出字段长度时截断, 防止插入失败导致失败记录丢失
        if (errorMsg.length() > BaseConstants.INTEGER_ERROR_MSG_MAX_LENGTH) {
            errorMsg = errorMsg.substring(0, BaseConstants.INTEGER_ERROR_MSG_MAX_LENGTH);
        }

        KnowledgeSync failed = new KnowledgeSync();
        failed.setSyncStatus(SyncStatusEnums.STATUS_FAILED.getStatus());
        failed.setItemCount(BaseConstants.INTEGER_0);
        failed.setFaqCount(BaseConstants.INTEGER_0);
        failed.setChunkCount(BaseConstants.INTEGER_0);
        failed.setElapsedMs(BaseConstants.INTEGER_0);
        failed.setOperator(operator);
        failed.setErrorMsg(errorMsg);

        return failed;
    }

    /**
     * 根据重建结果构建 KnowledgeSync 对象
     *
     * @param data FastAPI返回的重建结果
     * @param operator 操作人用户名
     * @return 成功的同步记录(条数/耗时取自重建结果, 失败原因置空串)
     */
    private static @NonNull KnowledgeSync getKnowledgeSync(SyncRebuildResult.RebuildData data, String operator) {
        KnowledgeSync success = new KnowledgeSync();
        success.setSyncStatus(SyncStatusEnums.STATUS_SYNCED.getStatus());
        success.setItemCount(Objects.isNull(data.getItemCount()) ? BaseConstants.INTEGER_0 : data.getItemCount());
        success.setFaqCount(Objects.isNull(data.getFaqCount()) ? BaseConstants.INTEGER_0 : data.getFaqCount());
        success.setChunkCount(Objects.isNull(data.getChunkCount()) ? BaseConstants.INTEGER_0 : data.getChunkCount());
        success.setElapsedMs(
            Objects.isNull(data.getElapsedMs()) ? BaseConstants.INTEGER_0 : data.getElapsedMs().intValue());
        success.setOperator(operator);
        success.setErrorMsg(BaseConstants.STRING_EMPTY);

        return success;
    }

    /**
     * 分页查询同步历史
     *
     * @param page 分页对象
     * @param syncStatus 同步结果(1已同步 2失败, 传 null 查全部)
     * @return 分页结果
     */
    @Override
    public Page<KnowledgeSync> selectSyncList(Page<KnowledgeSync> page, Integer syncStatus) {
        LambdaQueryWrapper<KnowledgeSync> wrapper = new LambdaQueryWrapper<>();
        //同步结果筛选: 未传时不加条件, 查全部历史
        wrapper.eq(Objects.nonNull(syncStatus), KnowledgeSync::getSyncStatus, syncStatus);
        //按同步ID降序, 最新一次同步排在最前
        wrapper.orderByDesc(KnowledgeSync::getSyncId);
        
        return knowledgeSyncMapper.selectPage(page, wrapper);
    }
}
