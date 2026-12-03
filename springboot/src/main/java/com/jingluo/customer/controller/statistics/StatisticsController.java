package com.jingluo.customer.controller.statistics;

import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.service.IStatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 15:32
 * @Desc: 统计看板
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController extends BaseController {

    //统计看板服务: 提供首页看板数据的查询
    private final IStatisticsService statisticsService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public StatisticsController(IStatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 查询管理端首页看板数据
     */
    @GetMapping("/getDashboardData")
    public AjaxResult getDashboardData() {
        return success(statisticsService.getDashboardData());
    }
}
