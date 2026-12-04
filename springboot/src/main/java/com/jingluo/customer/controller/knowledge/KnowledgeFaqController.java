package com.jingluo.customer.controller.knowledge;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.KnowledgeFaq;
import com.jingluo.customer.service.IKnowledgeFaqService;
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
 * @Date: 2026/12/3 17:20
 * @Desc: 知识FAQ
 */
@RestController
@RequestMapping("/knowledge/faq")
public class KnowledgeFaqController extends BaseController {

    //知识FAQ服务: 提供FAQ的增删改查
    private final IKnowledgeFaqService knowledgeFaqService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public KnowledgeFaqController(IKnowledgeFaqService knowledgeFaqService) {
        this.knowledgeFaqService = knowledgeFaqService;
    }

    /**
     * 查询FAQ列表
     *
     * @param faq 查询参数(问题/关键词模糊匹配, 分类精确匹配)
     * @return 分页的FAQ列表
     */
    @GetMapping("/selectFaqList")
    public TableDataInfo selectFaqList(KnowledgeFaq faq) {
        Page<KnowledgeFaq> page = knowledgeFaqService.selectFaqList(startPage(), faq);
        return getDataTable(page);
    }

    /**
     * 根据FAQ ID查询FAQ信息
     *
     * @param faqId FAQ ID
     * @return FAQ信息
     */
    @GetMapping("/selectFaqByFaqId/{faqId}")
    public AjaxResult selectFaqByFaqId(@PathVariable Long faqId) {
        return success(knowledgeFaqService.selectFaqByFaqId(faqId));
    }

    /**
     * 新增FAQ
     *
     * @param faq FAQ信息
     * @return 新增结果
     */
    @PostMapping("/insertFaq")
    public AjaxResult insertFaq(@RequestBody KnowledgeFaq faq) {
        return toAjax(knowledgeFaqService.insertFaq(faq));
    }

    /**
     * 修改FAQ
     *
     * @param faq FAQ信息(FAQ ID必传)
     * @return 修改结果
     */
    @PutMapping("/updateFaq")
    public AjaxResult updateFaq(@RequestBody KnowledgeFaq faq) {
        return toAjax(knowledgeFaqService.updateFaq(faq));
    }

    /**
     * 删除FAQ
     *
     * @param faqIds FAQ ID数组
     * @return 删除结果
     */
    @DeleteMapping("/deleteFaqByFaqIds/{faqIds}")
    public AjaxResult deleteFaqByFaqIds(@PathVariable Long[] faqIds) {
        return toAjax(knowledgeFaqService.deleteFaqByFaqIds(faqIds));
    }
}
