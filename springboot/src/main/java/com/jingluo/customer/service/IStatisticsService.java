package com.jingluo.customer.service;

import com.jingluo.customer.domain.response.DashboardStats;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 15:33
 * @Desc: 统计看板 业务接口
 */
public interface IStatisticsService {

    /**
     * 查询管理端首页看板数据
     * 包含会话指标、AI 解决率与兜底率、近 7 日趋势、意图分布与知识库概览
     *
     * @return 看板数据
     */
    DashboardStats getDashboardData();
}
