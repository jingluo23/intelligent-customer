package com.jingluo.customer.controller.system;

import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.entity.Menu;
import com.jingluo.customer.domain.vo.RouterVo;
import com.jingluo.customer.service.IMenuService;
import com.jingluo.customer.utils.SecurityUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:39
 * @Desc: 菜单信息
 */
@RestController
@RequestMapping("/system/menu")
public class MenuController extends BaseController {

    //菜单服务: 处理菜单相关业务
    private final IMenuService menuService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public MenuController(IMenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 查询菜单列表
     *
     * @param menu 查询参数
     * @return 菜单列表结果
     */
    @GetMapping("/selectMenuList")
    public AjaxResult selectMenuList(Menu menu) {
        List<Menu> list = menuService.selectMenuList(menu, SecurityUtils.getUserId());

        return success(list);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping("/insertMenu")
    public AjaxResult insertMenu(@RequestBody Menu menu) {
        return toAjax(menuService.insertMenu(menu));
    }

    /**
     * 根据菜单ID查询菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息结果
     */
    @GetMapping("/selectMenuByMenuId/{menuId}")
    public AjaxResult selectMenuByMenuId(@PathVariable Long menuId) {
        return success(menuService.selectById(menuId));
    }

    /**
     * 修改菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PutMapping("/updateMenu")
    public AjaxResult updateMenu(@RequestBody Menu menu) {
        //上级菜单不能选择自己, 例如: 将用户管理的上级菜单选择为用户管理
        if (menu.getMenuId().equals(menu.getParentId())) {
            return error(BaseConstants.STRING_MSG_MENU_PARENT_SELF_FORBIDDEN);
        }

        return toAjax(menuService.updateMenu(menu));
    }

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/deleteMenuByMenuId/{menuId}")
    public AjaxResult deleteMenuByMenuId(@PathVariable Long menuId) {
        return toAjax(menuService.deleteById(menuId));
    }

    /**
     * 根据角色ID查询对应菜单树
     *
     * @param roleId 角色ID
     * @return 菜单树结果(包含选中菜单ID和下拉树结构)
     */
    @GetMapping("/selectRoleMenuTree/{roleId}")
    public AjaxResult selectRoleMenuTree(@PathVariable Long roleId) {
        List<Menu> menus = menuService.selectMenuList(new Menu(), SecurityUtils.getUserId());

        AjaxResult ajax = AjaxResult.success();
        //根据角色ID查询菜单树信息
        ajax.put(BaseConstants.STRING_CHECKED_KEYS, menuService.selectMenuListByRoleId(roleId));
        //构建前端所需要的下拉树结构
        ajax.put(BaseConstants.STRING_MENUS, menuService.buildMenuTreeSelect(menus));

        return ajax;
    }

    /**
     * 查询前端所需要的菜单下拉树结构
     *
     * @return 下拉树结构结果
     */
    @GetMapping("/selectRoleMenusTree")
    public AjaxResult selectRoleMenusTree() {
        List<Menu> menus = menuService.selectMenuList(new Menu(), SecurityUtils.getUserId());

        //构建前端所需要的下拉树结构
        return success(menuService.buildMenuTreeSelect(menus));
    }

    /**
     * 获取路由信息(菜单权限)
     * 功能: 获取当前用户的菜单权限, 用于前端动态生成路由
     *
     * @return 路由列表结果
     */
    @GetMapping("/getRouters")
    public AjaxResult getRouters() {
        //获取当前用户的ID
        Long userId = SecurityUtils.getUserId();
        //根据用户ID查询该用户的菜单树并且构建成前端需要的路由格式
        List<RouterVo> routers = menuService.selectMenuTreeRouterByUserId(userId);

        return success(routers);
    }
}
