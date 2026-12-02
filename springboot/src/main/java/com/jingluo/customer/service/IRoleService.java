package com.jingluo.customer.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.domain.entity.Role;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:06
 * @Desc: 角色 Service接口
 */
public interface IRoleService {

    /**
     * 查询角色列表
     *
     * @param role 查询参数
     * @return 角色列表数据
     */
    List<Role> selectRoleList(Role role);

    /**
     * 分页查询角色列表（MyBatis Plus 分页）
     *
     * @param page 分页对象
     * @param role 查询参数
     * @return 分页结果
     */
    Page<Role> selectRoleList(Page<Role> page, Role role);

    /**
     * 新增角色
     *
     * @param role 表单参数
     * @return 是否新增成功
     */
    int insertRole(Role role);

    /**
     * 修改角色
     *
     * @param role 表单参数
     * @return 是否修改成功
     */
    int updateRole(Role role);

    /**
     * 删除角色
     *
     * @param roleIds 角色ID数组
     * @return 是否删除成功
     */
    int deleteRoleByRoleIds(Long[] roleIds);

    /**
     * 根据角色ID查询角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    Role selectById(Long roleId);
}
