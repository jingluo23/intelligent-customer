package com.jingluo.customer.controller.knowledge;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.KnowledgeCategory;
import com.jingluo.customer.service.IKnowledgeCategoryService;
import jakarta.validation.Valid;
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
 * @Date: 2026/12/3 16:42
 * @Desc: 知识分类
 */
@RestController
@RequestMapping("/knowledge/category")
public class KnowledgeCategoryController extends BaseController {

    //知识分类服务: 提供分类的增删改查与启停
    private final IKnowledgeCategoryService knowledgeCategoryService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeCategoryController(IKnowledgeCategoryService knowledgeCategoryService) {
        this.knowledgeCategoryService = knowledgeCategoryService;
    }

    /**
     * 查询知识分类列表
     *
     * @param category 查询参数(分类名称模糊匹配, 状态精确匹配)
     * @return 分页的分类列表
     */
    @GetMapping("/selectCategoryList")
    public TableDataInfo selectCategoryList(KnowledgeCategory category) {
        Page<KnowledgeCategory> page = knowledgeCategoryService.selectCategoryList(startPage(), category);
        return getDataTable(page);
    }

    /**
     * 查询分类下拉选项(全部分类, 供FAQ筛选与表单下拉)
     *
     * @return 分类下拉选项列表
     */
    @GetMapping("/selectCategoryOptions")
    public AjaxResult selectCategoryOptions() {
        return success(knowledgeCategoryService.selectCategoryOptions());
    }

    /**
     * 根据分类ID查询分类信息
     *
     * @param categoryId 分类ID
     * @return 分类信息
     */
    @GetMapping("/selectCategoryByCategoryId/{categoryId}")
    public AjaxResult selectCategoryByCategoryId(@PathVariable Long categoryId) {
        return success(knowledgeCategoryService.selectCategoryByCategoryId(categoryId));
    }

    /**
     * 新增知识分类
     *
     * @param category 分类信息(名称不能为空)
     * @return 新增结果
     */
    @PostMapping("/insertCategory")
    public AjaxResult insertCategory(@RequestBody @Valid KnowledgeCategory category) {
        return toAjax(knowledgeCategoryService.insertCategory(category));
    }

    /**
     * 修改知识分类
     *
     * @param category 分类信息(分类ID必传)
     * @return 修改结果
     */
    @PutMapping("/updateCategory")
    public AjaxResult updateCategory(@RequestBody @Valid KnowledgeCategory category) {
        return toAjax(knowledgeCategoryService.updateCategory(category));
    }

    /**
     * 删除知识分类
     *
     * @param categoryIds 分类ID数组
     * @return 删除结果
     */
    @DeleteMapping("/deleteCategoryByCategoryIds/{categoryIds}")
    public AjaxResult deleteCategoryByCategoryIds(@PathVariable Long[] categoryIds) {
        return toAjax(knowledgeCategoryService.deleteCategoryByCategoryIds(categoryIds));
    }

    /**
     * 修改知识分类启停状态
     *
     * @param category 分类信息(含分类ID与启停状态)
     * @return 修改结果
     */
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody KnowledgeCategory category) {
        return toAjax(knowledgeCategoryService.changeStatus(category));
    }
}
