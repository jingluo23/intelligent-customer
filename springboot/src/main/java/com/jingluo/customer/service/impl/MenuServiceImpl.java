package com.jingluo.customer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.constants.RoleIdEnums;
import com.jingluo.customer.domain.entity.Menu;
import com.jingluo.customer.domain.entity.User;
import com.jingluo.customer.domain.response.TreeSelect;
import com.jingluo.customer.domain.vo.MetaVo;
import com.jingluo.customer.domain.vo.RouterVo;
import com.jingluo.customer.mapper.system.MenuMapper;
import com.jingluo.customer.mapper.system.UserMapper;
import com.jingluo.customer.service.IMenuService;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 10:54
 * @Desc: 菜单 业务层
 */
@Service
public class MenuServiceImpl implements IMenuService {

    //菜单Mapper: 操作菜单表
    private final MenuMapper menuMapper;

    //用户Mapper: 查询用户角色信息
    private final UserMapper userMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public MenuServiceImpl(MenuMapper menuMapper, UserMapper userMapper) {
        this.menuMapper = menuMapper;
        this.userMapper = userMapper;
    }

    /**
     * 查询菜单列表
     *
     * @param menu
     *            查询参数
     * @return 菜单列表数据
     */
    @Override
    public List<Menu> selectMenuList(Menu menu, Long userId) {
        // 根据用户ID查询对应的角色ID
        User u =
            userMapper.selectOne(new LambdaQueryWrapper<User>().select(User::getRoleId).eq(User::getUserId, userId));
        Long roleId = Objects.nonNull(u) ? u.getRoleId() : null;

        // 管理员显示所有菜单信息
        if (!RoleIdEnums.ADMIN_ROLE_ID.getRoleId().equals(roleId)) {
            menu.setUserId(userId);
        }

        return menuMapper.selectMenuListByUserId(menu);
    }

    /**
     * 新增菜单
     *
     * @param menu
     *            表单参数
     * @return 是否新增成功
     */
    @Override
    public int insertMenu(Menu menu) {
        return menuMapper.insert(menu);
    }

    /**
     * 修改菜单
     *
     * @param menu
     *            表单参数
     * @return 是否修改成功
     */
    @Override
    public int updateMenu(Menu menu) {
        return menuMapper.updateById(menu);
    }

    /**
     * 根据角色ID查询对应菜单树
     *
     * @param roleId
     *            角色ID
     * @return 选中菜单列表
     */
    @Override
    public List<Long> selectMenuListByRoleId(Long roleId) {
        return menuMapper.selectMenuListByRoleId(roleId);
    }

    /**
     * 构建前端所需要的下拉树结构
     *
     * @param menus
     *            菜单列表
     * @return 下拉树结构列表
     */
    @Override
    public List<TreeSelect> buildMenuTreeSelect(List<Menu> menus) {
        // 步骤1: 先将平铺的菜单列表转换为树形结构的Menu列表
        List<Menu> menuTrees = buildMenuTree(menus);

        // 步骤2: 将树形Menu对象转换为TreeSelect对象
        return menuTrees.stream().map(TreeSelect::new).collect(Collectors.toList());
    }

    /**
     * 构建前端所需要的树结构
     *
     * @param menus 平铺的菜单列表
     * @return 树形结构的菜单列表
     */
    public List<Menu> buildMenuTree(List<Menu> menus) {
        // 先去除重复的菜单项, 以menuId为键
        LinkedHashMap<Long, Menu> uniqueMenusMap = new LinkedHashMap<>();
        for (Menu menu : menus) {
            // 如果菜单ID已存在, 则跳过, 只保留第一次出现的
            if (!uniqueMenusMap.containsKey(menu.getMenuId())) {
                uniqueMenusMap.put(menu.getMenuId(), menu);
            }
        }

        // 转换为去重后的列表
        ArrayList<Menu> uniqueMenus = new ArrayList<>(uniqueMenusMap.values());
        // 存放最终构建好的树形菜单列表
        ArrayList<Menu> returnList = new ArrayList<>();
        // 将菜单列表转换为map, 快速查找
        HashMap<Long, Menu> menuMap = new HashMap<>();
        for (Menu menu : uniqueMenus) {
            menuMap.put(menu.getMenuId(), menu);
            // 确保每个菜单都有初始化的children列表
            if (CollectionUtils.isEmpty(menu.getChildren())) {
                menu.setChildren(new ArrayList<>());
            } else {
                // 清空现有的children, 避免重复添加
                menu.getChildren().clear();
            }
        }

        // 查找顶级菜单(父ID为0或者null的菜单)
        HashSet<Long> addedTopMenuIds = new HashSet<>();
        for (Menu menu : uniqueMenus) {
            if (BaseConstants.LONG_0.equals(menu.getParentId())) {
                // 这是一个顶级菜单, 如果还没有添加过, 则加入到结果列表
                if (!addedTopMenuIds.contains(menu.getMenuId())) {
                    returnList.add(menu);
                    addedTopMenuIds.add(0L);
                }
            } else {
                // 不是顶级菜单, 将其添加到父菜单的子菜单列表中
                Menu parentMenu = menuMap.get(menu.getParentId());
                if (Objects.nonNull(parentMenu)) {
                    parentMenu.getChildren().add(menu);
                } else {
                    // 如果没有找到父菜单, 暂时作为顶级菜单处理
                    if (!addedTopMenuIds.contains(menu.getMenuId())) {
                        returnList.add(menu);
                        addedTopMenuIds.add(menu.getMenuId());
                    }
                }
            }
        }

        return returnList;
    }

    /**
     * 根据用户ID查询该用户的菜单树并且构建成前端需要的路由格式
     *
     * @param userId
     *            用户ID
     * @return 路由列表
     */
    @Override
    public List<RouterVo> selectMenuTreeRouterByUserId(Long userId) {
        // 创建菜单查询条件对象
        Menu menu = new Menu();
        List<Menu> menus;

        // 1.判断用户身份, 获取对应平铺的菜单列表数据
        // 根据用户ID查询对应的角色ID
        User u =
            userMapper.selectOne(new LambdaQueryWrapper<User>().select(User::getRoleId).eq(User::getUserId, userId));
        Long roleId = Objects.nonNull(u) ? u.getRoleId() : null;

        // 管理员显示所有菜单信息
        if (!RoleIdEnums.ADMIN_ROLE_ID.getRoleId().equals(roleId)) {
            menu.setUserId(userId);
        }
        menus = menuMapper.selectMenuListByUserId(menu);

        // 补全缺失的父级目录: 角色可能只授权了子菜单(未授权父目录),
        // 若不补全, 子菜单在构建树时会因找不到父级而被丢弃, 导致菜单不显示
        Set<Long> ownMenuIds = menus.stream().map(Menu::getMenuId).collect(Collectors.toSet());
        List<Long> missingParentIds = menus.stream().map(Menu::getParentId)
            .filter(pid -> Objects.nonNull(pid) && !BaseConstants.LONG_0.equals(pid) && !ownMenuIds.contains(pid))
            .distinct().collect(Collectors.toList());
        if (!missingParentIds.isEmpty()) {
            menus.addAll(menuMapper.selectBatchIds(missingParentIds));
        }

        // 2. 把菜单列表变成map, 方便根据ID快速查找
        HashMap<Long, Menu> menuMap = new HashMap<>();
        for (Menu m : menus) {
            // key=菜单ID, value=菜单对象
            menuMap.put(m.getMenuId(), m);
        }

        // 3.构建树形结构(父子关系)
        // 存储所有的根节点菜单
        List<Menu> rootMenus = new ArrayList<>();
        // 先统一初始化所有菜单的children列表
        // 注意: 必须先初始化再挂载, 否则当父菜单排在子菜单之后时(如补查的父级目录),
        // 父菜单的setChildren会清空子菜单刚挂载好的引用, 导致子菜单丢失
        for (Menu m : menus) {
            m.setChildren(new ArrayList<>());
        }

        // 再构建父子关系
        for (Menu m : menus) {
            // 判断是否是根节点菜单(父ID=0)
            if (BaseConstants.LONG_0.equals(m.getParentId())) {
                // 根节点: 直接诶添加到根菜单列表
                rootMenus.add(m);
            } else {
                // 不是根节点: 找到它的父菜单, 把自己加入到父菜单的children中
                Menu parent = menuMap.get(m.getParentId());
                if (Objects.nonNull(parent)) {
                    parent.getChildren().add(m);
                }
            }
        }

        // 4.把构建好的树形菜单转换成前端需要的格式路由
        return buildMenus(rootMenus);
    }

    /**
     * 根据菜单ID查询菜单信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    @Override
    public Menu selectById(Long menuId) {
        if (Objects.isNull(menuId)) {
            return null;
        }

        return menuMapper.selectById(menuId);
    }

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     * @return 是否删除成功
     */
    @Override
    public int deleteById(Long menuId) {
        if (Objects.isNull(menuId)) {
            return BaseConstants.INTEGER_0;
        }

        return menuMapper.deleteById(menuId);
    }

    /**
     * 构建前端需要的路由格式
     *
     * @param menus 树形结构的菜单列表
     * @return 前端路由列表
     */
    private List<RouterVo> buildMenus(List<Menu> menus) {
        // 创建一个空的LinkedList来存放所有转换好的路由
        LinkedList<RouterVo> routers = new LinkedList<>();

        // 开始处理菜单列表, 使用for循环遍历每一个菜单项
        for (Menu menu : menus) {
            // 1.创建一个新的前端路由对象
            RouterVo router = new RouterVo();

            // 2.设置路由的名称(name属性)
            String routerName = menu.getPath();
            if (BaseConstants.LONG_0.equals(menu.getParentId()) && Objects.nonNull(menu.getMenuId())) {
                // 对于顶级菜单, 确保名称唯一, 添加菜单ID后缀
                routerName = menu.getPath() + BaseConstants.STRING_UNDER_LINE + menu.getMenuId();
            }
            router.setName(routerName);

            // 3.设置路由的访问路径(path属性)
            // 先获取菜单在数据库中的原始字符串路径, 比如"system/user/index"
            String routerPath = getRouterPath(menu);

            // 情况3: 其他情况(二级菜单或者以下的菜单)
            router.setPath(routerPath);

            // 4.设置路由对应的组件(component属性)
            // 情况1: 如果菜单配置了组件, 并且不是特殊情况(不是一级C类型的菜单)
            String component = getComponent(menu);

            // 情况3: 其他情况(包括一级目录 或者没有组件的一级菜单等等情况)
            router.setComponent(component);

            // 5.设置路由的元数据(meta属性)
            router.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon()));

            // 6.处理子菜单(递归处理)
            List<Menu> cMenus = menu.getChildren();

            // 情况1: 如果当前菜单有子菜单, 并且它是目录(M)
            if (!cMenus.isEmpty() && BaseConstants.STRING_UPPER_M.equals(menu.getMenuType())) {
                router.setAlwaysShow(true);
                router.setChildren(buildMenus(cMenus));
            } else if (BaseConstants.LONG_0.equals(menu.getParentId())
                && BaseConstants.STRING_UPPER_C.equals(menu.getMenuType())) {
                // 情况2: 特殊情况处理 - 一级菜单(C类型)

                // 1.清空当前路由的meta
                router.setMeta(null);
                // 2.创建一个子路由列表
                ArrayList<RouterVo> childrenList = new ArrayList<>();
                // 3.创建一个子路由对象
                RouterVo children = new RouterVo();
                // 4.设置子路由的各个属性
                children.setPath(menu.getPath());
                children.setComponent(menu.getComponent());
                children.setName(menu.getPath());
                // 5.创建子路由的meta
                children.setMeta(new MetaVo(menu.getMenuName(), menu.getIcon(), menu.getPath()));
                // 6.将子路由添加到列表中
                childrenList.add(children);
                // 7.将子路由列表设置到父路由上
                router.setChildren(childrenList);
            }

            // 情况3: 普通页面菜单(没有子菜单的C类型菜单)
            routers.add(router);
        }

        // 返回所有转换好的路由
        return routers;
    }

    /**
     * 根据菜单对象获取组件名称
     *
     * @param menu 菜单信息
     * @return 组件名称
     */
    private static @NonNull String getComponent(Menu menu) {
        String component = BaseConstants.STRING_LAYOUT;
        if (StringUtils.isNotBlank(menu.getComponent()) && !(BaseConstants.LONG_0.equals(menu.getParentId())
            && BaseConstants.STRING_UPPER_C.equals(menu.getMenuType()))) {
            // 使用菜单配置的组件路径
            component = menu.getComponent();
        } else if (StringUtils.isBlank(menu.getComponent()) && (!BaseConstants.LONG_0.equals(menu.getParentId())
            && BaseConstants.STRING_UPPER_M.equals(menu.getMenuType()))) {
            // 情况2: 如果菜单没有配置组件, 但是它是二级或者以上的目录
            component = BaseConstants.STRING_PARENT_VIEW;
        }

        return component;
    }

    /**
     * 根据菜单对象获取路由路径
     *
     * @param menu 菜单信息
     * @return 路由路径
     */
    private static String getRouterPath(Menu menu) {
        String routerPath = menu.getPath();

        // 情况1: 如果这个菜单是一级目录(顶级目录)
        if (BaseConstants.LONG_0.equals(menu.getParentId())
            && BaseConstants.STRING_UPPER_M.equals(menu.getMenuType())) {
            // 一级目录的路径需要以斜杠开头
            // 转换前: "system" -> 转换后: "/system"
            routerPath = BaseConstants.STRING_SLASH + menu.getPath();
        } else if (BaseConstants.LONG_0.equals(menu.getParentId())
            && BaseConstants.STRING_UPPER_C.equals(menu.getMenuType())) {
            // 情况2: 如果这个菜单是一级菜单(不是目录, 是具体的页面)
            // 一级菜单的路径设置为根路径
            routerPath = BaseConstants.STRING_SLASH;
        }

        return routerPath;
    }
}
