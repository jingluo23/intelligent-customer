package com.jingluo.customer.service;

import com.jingluo.customer.domain.entity.Menu;
import com.jingluo.customer.domain.response.TreeSelect;
import com.jingluo.customer.domain.vo.RouterVo;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:40
 * @Desc: 菜单 service
 */
public interface IMenuService {

    /**
     * 查询菜单列表
     *
     * @param menu 查询参数
     * @param userId 用户ID(用于数据权限过滤)
     * @return 菜单列表数据
     */
    List<Menu> selectMenuList(Menu menu, Long userId);

    /**
     * 新增菜单
     *
     * @param menu 表单参数
     * @return 是否新增成功
     */
    int insertMenu(Menu menu);

    /**
     * 修改菜单
     *
     * @param menu 表单参数
     * @return 是否修改成功
     */
    int updateMenu(Menu menu);

    /**
     * 根据角色ID查询对应菜单树
     *
     * @param roleId 角色ID
     * @return 选中菜单列表
     */
    List<Long> selectMenuListByRoleId(Long roleId);

    /**
     * 构建前端所需要的下拉树结构
     *
     * @param menus 菜单列表
     * @return 下拉树结构列表
     */
    List<TreeSelect> buildMenuTreeSelect(List<Menu> menus);

    /**
     * 根据用户ID查询该用户的菜单树并且构建成前端需要的路由格式
     *
     * @param userId 用户ID
     * @return 路由列表
     */
    List<RouterVo> selectMenuTreeRouterByUserId(Long userId);

    /**
     * 根据菜单ID查询菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    Menu selectById(Long menuId);

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     * @return 是否删除成功
     */
    int deleteById(Long menuId);
}
