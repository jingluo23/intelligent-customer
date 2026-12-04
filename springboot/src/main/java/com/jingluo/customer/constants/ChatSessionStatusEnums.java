package com.jingluo.customer.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 17:11
 * @Desc: 会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum ChatSessionStatusEnums {

    STATUS_ACTIVE(0, "进行中"),

    STATUS_ENDED(1, "已结束");

    private final Integer status;

    private final String desc;
}
