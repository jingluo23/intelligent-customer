package com.jingluo.customer.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:12
 * @Desc: 角色菜单关联 role_menu
 */
@NoArgsConstructor
@Data
@TableName("role_menu")
public class RoleMenu {

    //角色ID
    @TableField("role_id")
    private Long roleId;

    //菜单ID
    @TableField("menu_id")
    private Long menuId;
}
