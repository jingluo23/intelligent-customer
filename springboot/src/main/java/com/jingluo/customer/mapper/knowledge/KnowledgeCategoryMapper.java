package com.jingluo.customer.mapper.knowledge;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.customer.domain.entity.KnowledgeCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 16:57
 * @Desc: 知识分类 Mapper
 */
@Mapper
public interface KnowledgeCategoryMapper extends BaseMapper<KnowledgeCategory> {
}
