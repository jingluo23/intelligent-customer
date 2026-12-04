package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.domain.entity.KnowledgeCategory;
import com.jingluo.customer.domain.entity.KnowledgeDocument;
import com.jingluo.customer.domain.entity.KnowledgeFaq;
import com.jingluo.customer.mapper.knowledge.KnowledgeCategoryMapper;
import com.jingluo.customer.mapper.knowledge.KnowledgeDocumentMapper;
import com.jingluo.customer.mapper.knowledge.KnowledgeFaqMapper;
import com.jingluo.customer.service.IKnowledgeCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 16:49
 * @Desc: 知识分类 业务处理类
 */
@Service
public class KnowledgeCategoryServiceImpl implements IKnowledgeCategoryService {

    //知识分类数据访问层
    private final KnowledgeCategoryMapper knowledgeCategoryMapper;

    //FAQ数据访问层: 删除分类前做引用校验
    private final KnowledgeFaqMapper knowledgeFaqMapper;

    //知识文档数据访问层: 删除分类前做引用校验
    private final KnowledgeDocumentMapper knowledgeDocumentMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeCategoryServiceImpl(KnowledgeCategoryMapper knowledgeCategoryMapper,
                                        KnowledgeFaqMapper knowledgeFaqMapper,
                                        KnowledgeDocumentMapper knowledgeDocumentMapper) {
        this.knowledgeCategoryMapper = knowledgeCategoryMapper;
        this.knowledgeFaqMapper = knowledgeFaqMapper;
        this.knowledgeDocumentMapper = knowledgeDocumentMapper;
    }

    /**
     * 分页查询知识分类列表
     *
     * @param page 分页对象
     * @param category 查询参数
     * @return 分页结果
     */
    @Override
    public Page<KnowledgeCategory> selectCategoryList(Page<KnowledgeCategory> page, KnowledgeCategory category) {
        LambdaQueryWrapper<KnowledgeCategory> wrapper = new LambdaQueryWrapper<>();
        //分类名称模糊查询
        wrapper.like(StringUtils.hasText(category.getCategoryName()),
                KnowledgeCategory::getCategoryName, category.getCategoryName());
        //状态筛选
        wrapper.eq(Objects.nonNull(category.getStatus()), KnowledgeCategory::getStatus, category.getStatus());
        //按排序号升序, 同序号按ID升序保证顺序稳定
        wrapper.orderByAsc(KnowledgeCategory::getSortNum)
                .orderByAsc(KnowledgeCategory::getCategoryId);

        return knowledgeCategoryMapper.selectPage(page, wrapper);
    }

    /**
     * 查询分类下拉选项
     *
     * @return 分类列表(按排序号升序)
     */
    @Override
    public List<KnowledgeCategory> selectCategoryOptions() {
        //按排序号升序返回全部分类, 状态由前端按场景过滤(表单只展示启用分类)
        return knowledgeCategoryMapper.selectList(new LambdaQueryWrapper<KnowledgeCategory>()
                .orderByAsc(KnowledgeCategory::getSortNum)
                .orderByAsc(KnowledgeCategory::getCategoryId));
    }

    /**
     * 根据分类ID查询分类信息
     *
     * @param categoryId 分类ID
     * @return 分类信息
     */
    @Override
    public KnowledgeCategory selectCategoryByCategoryId(Long categoryId) {
        return knowledgeCategoryMapper.selectById(categoryId);
    }

    /**
     * 新增知识分类
     *
     * @param category 分类信息
     * @return 是否新增成功
     */
    @Override
    public int insertCategory(KnowledgeCategory category) {
        //未指定状态时默认启用
        if (Objects.isNull(category.getStatus())) {
            category.setStatus(BaseConstants.INTEGER_1);
        }

        //未指定排序号时, 取当前最大排序号+1, 追加到末尾
        if (Objects.isNull(category.getSortNum())) {
            KnowledgeCategory last = knowledgeCategoryMapper.selectOne(
                    new LambdaQueryWrapper<KnowledgeCategory>()
                            .orderByDesc(KnowledgeCategory::getSortNum)
                            .last(BaseConstants.STRING_SQL_LIMIT_1));
            category.setSortNum(Objects.isNull(last) ? BaseConstants.INTEGER_1 : last.getSortNum() + 1);
        }

        //新增分类(主键自增回填, 创建/更新时间由数据库默认值填充)
        return knowledgeCategoryMapper.insert(category);
    }

    /**
     * 修改知识分类
     *
     * @param category 分类信息
     * @return 是否修改成功
     */
    @Override
    public int updateCategory(KnowledgeCategory category) {
        //修改分类(动态更新, 排序号为空时保持原值, 更新时间由数据库自动维护)
        return knowledgeCategoryMapper.updateById(category);
    }

    /**
     * 删除知识分类
     *
     * @param categoryIds 分类ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteCategoryByCategoryIds(Long[] categoryIds) {
        //删除前引用校验: 分类下存在FAQ或文档时禁止删除
        for (Long categoryId : categoryIds) {
            //先取分类名用于提示(分类已被删除时用ID兜底)
            KnowledgeCategory category = knowledgeCategoryMapper.selectById(categoryId);
            String categoryName = Objects.isNull(category) ? String.valueOf(categoryId) : category.getCategoryName();

            //FAQ引用校验
            Long faqCount = knowledgeFaqMapper.selectCount(
                    new LambdaQueryWrapper<KnowledgeFaq>()
                            .eq(KnowledgeFaq::getCategoryId, categoryId));
            if (Objects.nonNull(faqCount) && faqCount > 0) {
                throw new RuntimeException(BaseConstants.STRING_MSG_CATEGORY_PREFIX + categoryName
                    + BaseConstants.STRING_MSG_CATEGORY_HAS_FAQ_SUFFIX);
            }

            //文档引用校验
            Long documentCount = knowledgeDocumentMapper.selectCount(
                    new LambdaQueryWrapper<KnowledgeDocument>()
                            .eq(KnowledgeDocument::getCategoryId, categoryId));
            if (Objects.nonNull(documentCount) && documentCount > 0) {
                throw new RuntimeException(BaseConstants.STRING_MSG_CATEGORY_PREFIX + categoryName + BaseConstants.STRING_MSG_CATEGORY_HAS_DOC_SUFFIX);
            }
        }

        //批量删除分类
        return knowledgeCategoryMapper.deleteBatchIds(Arrays.asList(categoryIds));
    }

    /**
     * 修改知识分类启停状态
     *
     * @param category 分类信息(含分类ID与启停状态)
     * @return 是否修改成功
     */
    @Override
    public int changeStatus(KnowledgeCategory category) {
        //只更新状态字段, 更新时间由数据库自动维护
        LambdaUpdateWrapper<KnowledgeCategory> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(KnowledgeCategory::getCategoryId, category.getCategoryId())
                .set(KnowledgeCategory::getStatus, category.getStatus());

        return knowledgeCategoryMapper.update(null, wrapper);
    }
}
