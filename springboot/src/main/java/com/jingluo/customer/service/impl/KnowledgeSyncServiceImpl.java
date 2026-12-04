package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.SyncStatusEnums;
import com.jingluo.customer.domain.entity.KnowledgeSync;
import com.jingluo.customer.domain.response.SyncIndexStatus;
import com.jingluo.customer.mapper.knowledge.KnowledgeSyncMapper;
import com.jingluo.customer.service.AiSyncClient;
import com.jingluo.customer.service.IKnowledgeSyncService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 17:54
 * @Desc: 知识同步 业务处理类
 */
@Service
public class KnowledgeSyncServiceImpl implements IKnowledgeSyncService {

    // 知识同步数据访问层: 查询同步记录与语料统计
    private final KnowledgeSyncMapper knowledgeSyncMapper;

    // AI同步客户端: 调用AI服务
    private final AiSyncClient aiSyncClient;

    // 构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeSyncServiceImpl(KnowledgeSyncMapper knowledgeSyncMapper, AiSyncClient aiSyncClient) {
        this.knowledgeSyncMapper = knowledgeSyncMapper;
        this.aiSyncClient = aiSyncClient;
    }

    /**
     * 查询知识同步状态
     * 
     * @return 状态、AI 可用性、条数与最近一次同步记录信息
     */
    @Override
    public Map<String, Object> selectSyncStatus() {
        // 1. MySQL 侧语料指纹: FAQ/块条数与最大更新时间、最大块ID(一条 SQL 出 5 个标量)
        Map<String, Object> corpus = knowledgeSyncMapper.selectCorpusStats();
        // 2. 最近一条同步记录: 失败判断与上次同步信息都取自它(从未同步时为 null)
        KnowledgeSync lastSync =
            knowledgeSyncMapper.selectOne(new LambdaQueryWrapper<KnowledgeSync>().orderByDesc(KnowledgeSync::getSyncId) // 按主键降序,
                                                                                                                        // 第一条即最新
                .last(BaseConstants.STRING_SQL_LIMIT_1)); // 只取一条, 避免全量拉取历史

        // 最近一次同步是否失败: 从未同步或最近一次成功都为 false
        boolean lastFailed =
            Objects.nonNull(lastSync) && SyncStatusEnums.STATUS_FAILED.getStatus().equals(lastSync.getSyncStatus());

        // 3. FastAPI 侧索引状态: 不可达时降级为"索引状态未知", 不向上抛异常
        boolean aiAvailable = true;
        SyncIndexStatus.IndexData index = null;
        try {
            index = aiSyncClient.indexStatus();
        } catch (RuntimeException e) {
            // 连接失败/超时/业务错误: 统一按 AI 不可用处理, 由页面提示"索引状态未知"
            aiAvailable = false;
        }

        // 4. 指纹比对: 5 个语料键与索引指纹归一化后逐一比较, 全部一致才算已同步
        boolean fingerprintMatched = false;
        if (aiAvailable && Boolean.TRUE.equals(index.getBuilt()) && !CollectionUtils.isEmpty(corpus)
            && !CollectionUtils.isEmpty(index.getFingerprint())) {
            fingerprintMatched = true;
            for (String key : BaseConstants.FINGERPRINT_KEYS) {
                // 语料侧取值归一化: null转空串, 数字统一按 long 值(消除 Long/Integer 类型差异)
                Object corpusValue = corpus.get(key);
                String corpusText =
                    Objects.isNull(corpusValue) ? BaseConstants.STRING_EMPTY : (corpusValue instanceof Number number
                        ? String.valueOf(number.longValue()) : corpusValue.toString());
                // 索引侧取值归一化: 条数为整数, FAQ/块的最大更新时间为字符串
                Object indexValue = index.getFingerprint().get(key);
                String indexText =
                    Objects.isNull(indexValue) ? BaseConstants.STRING_EMPTY : (indexValue instanceof Number number
                        ? String.valueOf(number.longValue()) : indexValue.toString());
                if (!corpusText.equals(indexText)) {
                    fingerprintMatched = false;
                    break;
                }
            }
        }

        // 5. 计算同步状态: 指纹全部一致优先判已同步; 否则最近一次失败即失败, 其余待同步
        int syncStatus;
        Integer status =
            lastFailed ? SyncStatusEnums.STATUS_FAILED.getStatus() : SyncStatusEnums.STATUS_PENDING.getStatus();
        if (!aiAvailable) {
            // AI 服务不可达: 无法比对指纹, 只按最近一次同步结果判断
            syncStatus = status;
        } else if (!Boolean.TRUE.equals(index.getBuilt())) {
            // 索引尚未构建: 无论历史记录如何都处于待同步
            syncStatus = SyncStatusEnums.STATUS_PENDING.getStatus();
        } else if (fingerprintMatched) {
            // 5 个语料键与索引指纹完全一致: 知识库与索引已同步
            syncStatus = SyncStatusEnums.STATUS_SYNCED.getStatus();
        } else {
            // 语料有变化: 最近一次重建失败则提示失败, 否则提示待同步
            syncStatus = status;
        }

        // 6. 上次同步时间格式化, 无记录或时间为空时展示空串
        String lastSyncTime = BaseConstants.STRING_EMPTY;
        if (Objects.nonNull(lastSync) && Objects.nonNull(lastSync.getCreateTime())) {
            lastSyncTime =
                new SimpleDateFormat(BaseConstants.STRING_DATE_TIME_PATTERN).format(lastSync.getCreateTime());
        }

        // 7. 组装返回结构(键名与知识同步页面约定一致)
        Map<String, Object> result = new LinkedHashMap<>();
        result.put(BaseConstants.STRING_KEY_SYNC_STATUS, syncStatus); // 0待同步 1已同步 2失败
        result.put(BaseConstants.STRING_KEY_STATUS_NAME,
            syncStatus == SyncStatusEnums.STATUS_SYNCED.getStatus() ? BaseConstants.STRING_STATUS_NAME_SYNCED
                : (syncStatus == SyncStatusEnums.STATUS_FAILED.getStatus() ? BaseConstants.STRING_STATUS_NAME_FAILED
                    : BaseConstants.STRING_STATUS_NAME_PENDING)); // 三态的中文名称
        result.put(BaseConstants.STRING_KEY_AI_AVAILABLE, aiAvailable); // AI 服务是否可用(不可达时页面提示状态未知)
        // 索引条数只在索引可读时才有意义, 不可达或字段缺失时给 0
        result.put(BaseConstants.STRING_KEY_ITEM_COUNT,
            aiAvailable && index.getItemCount() != null ? index.getItemCount() : BaseConstants.INTEGER_0);
        result.put(BaseConstants.STRING_KEY_FAQ_COUNT, corpus.get(BaseConstants.STRING_KEY_FAQ_COUNT)); // FAQ 条数(语料概况)
        result.put(BaseConstants.STRING_KEY_CHUNK_COUNT, corpus.get(BaseConstants.STRING_KEY_CHUNK_COUNT)); // 已解析文档块数(语料概况)
        result.put(BaseConstants.STRING_KEY_LAST_SYNC_TIME, lastSyncTime); // 上次同步时间
        result.put(BaseConstants.STRING_KEY_LAST_ELAPSED_MS,
            Objects.isNull(lastSync) ? BaseConstants.INTEGER_0 : lastSync.getElapsedMs()); // 上次同步耗时(毫秒)
        result.put(BaseConstants.STRING_KEY_LAST_OPERATOR,
            Objects.isNull(lastSync) || StringUtils.isBlank(lastSync.getOperator()) ? BaseConstants.STRING_EMPTY
                : lastSync.getOperator()); // 上次操作人
        result.put(BaseConstants.STRING_KEY_LAST_ERROR_MSG,
            Objects.isNull(lastSync) || StringUtils.isBlank(lastSync.getErrorMsg()) ? BaseConstants.STRING_EMPTY
                : lastSync.getErrorMsg()); // 上次失败原因

        return result;
    }
}
