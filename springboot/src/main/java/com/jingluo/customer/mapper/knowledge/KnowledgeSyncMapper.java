package com.jingluo.customer.mapper.knowledge;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.customer.domain.entity.KnowledgeSync;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 10:40
 * @Desc: 知识同步记录 Mapper
 */
@Mapper
public interface KnowledgeSyncMapper extends BaseMapper<KnowledgeSync> {

    /**
     * 统计知识语料指纹
     * 返回 faqCount、faqMaxUpdateTime、chunkCount、chunkMaxUpdateTime、maxChunkId 五个标量
     */
    Map<String, Object> selectCorpusStats();
}
