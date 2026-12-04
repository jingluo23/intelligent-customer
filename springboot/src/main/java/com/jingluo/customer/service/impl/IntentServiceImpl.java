package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.domain.entity.Intent;
import com.jingluo.customer.mapper.intent.IntentMapper;
import com.jingluo.customer.service.IIntentService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 16:09
 * @Desc: 意图配置 业务处理类
 */
@Service
public class IntentServiceImpl implements IIntentService {

    //意图配置数据访问层: 执行intent表的增删改查
    private final IntentMapper intentMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public IntentServiceImpl(IntentMapper intentMapper) {
        this.intentMapper = intentMapper;
    }

    /**
     * 分页查询意图列表
     *
     * @param page 分页对象
     * @param intent 查询参数
     * @return 分页结果
     */
    @Override
    public Page<Intent> selectIntentList(Page<Intent> page, Intent intent) {
        LambdaQueryWrapper<Intent> wrapper = new LambdaQueryWrapper<>();
        //意图编码模糊查询
        wrapper.like(StringUtils.hasText(intent.getIntentCode()),
                Intent::getIntentCode, intent.getIntentCode());
        //意图名称模糊查询
        wrapper.like(StringUtils.hasText(intent.getIntentName()),
                Intent::getIntentName, intent.getIntentName());
        //按ID升序, 保持种子数据与录入顺序
        wrapper.orderByAsc(Intent::getIntentId);
        return intentMapper.selectPage(page, wrapper);
    }

    /**
     * 根据意图 ID查询意图信息
     *
     * @param intentId 意图 ID
     * @return 意图信息
     */
    @Override
    public Intent selectIntentByIntentId(Long intentId) {
        return intentMapper.selectById(intentId);
    }

    /**
     * 新增意图
     *
     * @param intent 意图信息
     * @return 是否新增成功
     */
    @Override
    public int insertIntent(Intent intent) {
        //去掉首尾空白后校验编码格式
        intent.setIntentCode(intent.getIntentCode().trim());
        intent.setIntentName(intent.getIntentName().trim());

        if (!intent.getIntentCode().matches(BaseConstants.INTENT_CODE_PATTERN)) {
            throw new RuntimeException(BaseConstants.STRING_MSG_INTENT_CODE_INVALID);
        }

        //意图编码唯一性校验
        Long count = intentMapper.selectCount(new LambdaQueryWrapper<Intent>()
                .eq(Intent::getIntentCode, intent.getIntentCode()));
        if (Objects.nonNull(count) && count > 0) {
            throw new RuntimeException(BaseConstants.STRING_MSG_INTENT_CODE_EXISTS_PREFIX + intent.getIntentCode()
                + BaseConstants.STRING_MSG_INTENT_CODE_EXISTS_SUFFIX);
        }

        //说明与关键词去掉首尾空白(为null/空白时存空字符串)
        intent.setDescription(
            StringUtils.hasText(intent.getDescription()) ? intent.getDescription().trim() : BaseConstants.STRING_EMPTY);
        intent.setKeywords(
            StringUtils.hasText(intent.getKeywords()) ? intent.getKeywords().trim() : BaseConstants.STRING_EMPTY);
        return intentMapper.insert(intent);
    }

    /**
     * 修改意图
     *
     * @param intent 意图信息
     * @return 是否修改成功
     */
    @Override
    public int updateIntent(Intent intent) {
        //意图 ID必填
        if (Objects.isNull(intent.getIntentId())) {
            throw new RuntimeException(BaseConstants.STRING_MSG_INTENT_ID_REQUIRED);
        }
        
        //去掉首尾空白后校验编码格式
        intent.setIntentCode(intent.getIntentCode().trim());
        intent.setIntentName(intent.getIntentName().trim());
        if (!intent.getIntentCode().matches(BaseConstants.INTENT_CODE_PATTERN)) {
            throw new RuntimeException(BaseConstants.STRING_MSG_INTENT_CODE_INVALID);
        }
        
        //修改时查重需排除自身
        Long count = intentMapper.selectCount(new LambdaQueryWrapper<Intent>()
                .eq(Intent::getIntentCode, intent.getIntentCode())
                .ne(Intent::getIntentId, intent.getIntentId()));
        if (Objects.nonNull(count) && count > 0) {
            throw new RuntimeException(BaseConstants.STRING_MSG_INTENT_CODE_EXISTS_PREFIX + intent.getIntentCode()
                + BaseConstants.STRING_MSG_INTENT_CODE_EXISTS_SUFFIX);
        }
        
        //说明与关键词去掉首尾空白(为null/空白时存空字符串)
        intent.setDescription(
            StringUtils.hasText(intent.getDescription()) ? intent.getDescription().trim() : BaseConstants.STRING_EMPTY);
        intent.setKeywords(
            StringUtils.hasText(intent.getKeywords()) ? intent.getKeywords().trim() : BaseConstants.STRING_EMPTY);
        return intentMapper.updateById(intent);
    }

    /**
     * 删除意图
     *
     * @param intentIds 意图 ID数组
     * @return 是否删除成功
     */
    @Override
    public int deleteIntentByIntentIds(Long[] intentIds) {
        //批量删除意图(暂无下游引用表, 不做引用校验)
        return intentMapper.deleteBatchIds(Arrays.asList(intentIds));
    }
}
