package com.jingluo.customer.controller.system;

import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.entity.User;
import com.jingluo.customer.domain.request.RegisterBody;
import com.jingluo.customer.service.IUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 9:57
 * @Desc: 用户注册
 */
@RestController
public class RegisterController extends BaseController {

    //用户服务: 处理用户注册逻辑
    private final IUserService userService;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public RegisterController(IUserService userService) {
        this.userService = userService;
    }

    /**
     * 注册
     *
     * @param registerBody 注册请求参数(用户名和密码)
     * @return 注册结果
     */
    @PostMapping("/register")
    public AjaxResult register(@RequestBody @Valid RegisterBody registerBody) {
        //创建用户对象
        User newUser = new User();
        newUser.setUserName(registerBody.getUserName());
        newUser.setPassword(registerBody.getPassword());

        //执行注册逻辑
        boolean regFlag = userService.registerUser(newUser);
        if (!regFlag) {
            return error(BaseConstants.STRING_MSG_REGISTER_FAILED);
        }

        return success();
    }
}
