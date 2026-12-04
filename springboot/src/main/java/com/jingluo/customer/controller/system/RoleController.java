package com.jingluo.customer.controller.system;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.RoleIdEnums;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.Role;
import com.jingluo.customer.service.IRoleService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:04
 * @Desc: 角色信息
 */
@RestController
@RequestMapping("/system/role")
public class RoleController extends BaseController {

    //角色服务: 处理角色相关业务
    private final IRoleService roleService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public RoleController(IRoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 查询所有角色列表
     *
     * @return 角色列表结果
     */
    @GetMapping("/selectAllRole")
    public AjaxResult selectAllRole() {
        return success(roleService.selectRoleList(new Role()));
    }

    /**
     * 查询角色列表
     *
     * @param role 查询参数
     * @return 分页角色列表数据
     */
    @GetMapping("/selectRoleList")
    public TableDataInfo selectRoleList(Role role) {
        Page<Role> page = startPage();
        page = roleService.selectRoleList(page, role);
        return getDataTable(page);
    }

    /**
     * 根据角色ID查询角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息结果
     */
    @GetMapping("/selectRoleByRoleId/{roleId}")
    public AjaxResult selectRoleByRoleId(@PathVariable Long roleId) {
        return success(roleService.selectById(roleId));
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping("/insertRole")
    public AjaxResult insertRole(@RequestBody Role role) {
        return toAjax(roleService.insertRole(role));
    }

    /**
     * 修改角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PutMapping("/updateRole")
    public AjaxResult updateRole(@RequestBody Role role) {
        return toAjax(roleService.updateRole(role));
    }

    /**
     * 删除角色
     *
     * @param roleIds 角色ID数组
     * @return 操作结果
     */
    @DeleteMapping("/deleteRoleByRoleIds/{roleIds}")
    public AjaxResult deleteRoleByRoleIds(@PathVariable Long[] roleIds) {
        for (Long roleId : roleIds) {
            if (RoleIdEnums.ADMIN_ROLE_ID.getRoleId().equals(roleId)
                || RoleIdEnums.USER_ROLE_ID.getRoleId().equals(roleId)) {
                return error(BaseConstants.STRING_MSG_ROLE_DELETE_FORBIDDEN);
            }
        }

        return toAjax(roleService.deleteRoleByRoleIds(roleIds));
    }
}
