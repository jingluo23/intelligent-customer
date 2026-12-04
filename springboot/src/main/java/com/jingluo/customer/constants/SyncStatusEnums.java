package com.jingluo.customer.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 18:00
 * @Desc: 同步状态枚举
 */
@Getter
@AllArgsConstructor
public enum SyncStatusEnums {

    STATUS_PENDING(0, "待同步"),

    STATUS_SYNCED(1, "已同步"),

    STATUS_FAILED(2, "同步失败");

    /**
     * 同步状态
     */
    private final Integer status;

    /**
     * 描述
     */
    private final String desc;
}
