package com.jingluo.customer.controller.system;

import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 9:11
 * @Desc: 首页控制器, 处理根路径请求
 */
@RestController //标记这个类是一个REST API控制器 (它会自动把返回值转换为json格式)
@RequestMapping("/")
public class IndexController extends BaseController {
    @GetMapping
    public AjaxResult home() {
        return success(BaseConstants.STRING_MSG_WELCOME);
    }
}
