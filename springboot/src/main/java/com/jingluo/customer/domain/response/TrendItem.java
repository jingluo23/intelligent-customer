package com.jingluo.customer.domain.response;

import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 15:36
 * @Desc: 趋势图单日数据对象
 */
@Data
public class TrendItem {

    //统计日期(yyyy-MM-dd)
    private String date;

    //当日会话数
    private Long sessionCount;

    //当日消息数
    private Long messageCount;
}
