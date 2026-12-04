package com.jingluo.customer.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 16:48
 * @Desc: 角色ID枚举
 */
@Getter
@AllArgsConstructor
public enum RoleIdEnums {

    ADMIN_ROLE_ID(BaseConstants.LONG_1, "超级管理员 ID"),

    USER_ROLE_ID(BaseConstants.LONG_2, "普通用户 ID");

    private final Long roleId;

    private final String desc;
}
