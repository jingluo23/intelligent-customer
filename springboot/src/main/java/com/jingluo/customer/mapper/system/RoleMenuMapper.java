package com.jingluo.customer.mapper.system;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jingluo.customer.domain.entity.RoleMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.ArrayList;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:16
 * @Desc: 角色与菜单关联 数据层
 */
@Mapper
public interface RoleMenuMapper extends BaseMapper<RoleMenu> {

    /**
     * 批量新增角色菜单关联
     *
     * @param roleMenuList 角色菜单列表
     * @return 是否新增成功
     */
    int batchRoleMenu(ArrayList<RoleMenu> roleMenuList);
}
