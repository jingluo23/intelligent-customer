package com.jingluo.customer.controller.intent;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.base.TableDataInfo;
import com.jingluo.customer.domain.entity.Intent;
import com.jingluo.customer.service.IIntentService;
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
 * @Date: 2026/12/3 15:58
 * @Desc: 意图配置
 */
@RestController
@RequestMapping("/intent")
public class IntentController extends BaseController {

    //意图配置服务: 提供意图的增删改查
    private final IIntentService intentService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public IntentController(IIntentService intentService) {
        this.intentService = intentService;
    }

    /**
     * 查询意图列表
     *
     * @param intent 查询参数(意图编码/意图名称模糊匹配)
     * @return 分页的意图列表
     */
    @GetMapping("/selectIntentList")
    public TableDataInfo selectIntentList(Intent intent) {
        Page<Intent> page = intentService.selectIntentList(startPage(), intent);
        return getDataTable(page);
    }

    /**
     * 根据意图 ID查询意图信息
     *
     * @param intentId 意图 ID
     * @return 意图信息
     */
    @GetMapping("/selectIntentByIntentId/{intentId}")
    public AjaxResult selectIntentByIntentId(@PathVariable Long intentId) {
        return success(intentService.selectIntentByIntentId(intentId));
    }

    /**
     * 新增意图
     *
     * @param intent 意图信息(编码与名称不能为空)
     * @return 新增结果
     */
    @PostMapping("/insertIntent")
    public AjaxResult insertIntent(@RequestBody @Valid Intent intent) {
        return toAjax(intentService.insertIntent(intent));
    }

    /**
     * 修改意图
     *
     * @param intent 意图信息(意图 ID必传)
     * @return 修改结果
     */
    @PutMapping("/updateIntent")
    public AjaxResult updateIntent(@RequestBody @Valid Intent intent) {
        return toAjax(intentService.updateIntent(intent));
    }

    /**
     * 删除意图
     *
     * @param intentIds 意图 ID数组
     * @return 删除结果
     */
    @DeleteMapping("/deleteIntentByIntentIds/{intentIds}")
    public AjaxResult deleteIntentByIntentIds(@PathVariable Long[] intentIds) {
        return toAjax(intentService.deleteIntentByIntentIds(intentIds));
    }
}
