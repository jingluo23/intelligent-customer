package com.jingluo.customer.controller.system;

import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.controller.BaseController;
import com.jingluo.customer.core.TokenService;
import com.jingluo.customer.domain.LoginUser;
import com.jingluo.customer.domain.base.AjaxResult;
import com.jingluo.customer.domain.entity.User;
import com.jingluo.customer.domain.request.LoginBody;
import com.jingluo.customer.service.IUserService;
import com.jingluo.customer.utils.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 9:12
 * @Desc: 登录验证
 */
@RestController
public class LoginController extends BaseController {

    private final IUserService userService;

    private final TokenService tokenService;

    public LoginController(IUserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    /**
     * 登录接口
     *
     * @param loginBody 登录请求参数(用户名和密码)
     * @return 登录结果, 包含JWT令牌
     */
    @PostMapping("/login")
    public AjaxResult login(@RequestBody @Valid LoginBody loginBody){
        //步骤1: 验证用户是否存在
        User user = userService.selectUserByUserName(loginBody.getUserName());
        if (Objects.isNull(user)) {
            throw new RuntimeException(BaseConstants.STRING_MSG_USERNAME_ERROR);
        }

        //步骤2: 验证密码是否正确
        if (!loginBody.getPassword().equals(user.getPassword())) {
            throw new RuntimeException(BaseConstants.STRING_MSG_PASSWORD_ERROR);
        }

        //步骤3: 创建登录用户对象
        LoginUser loginUser = new LoginUser(user.getUserId(), user);

        //步骤4: 生成JWT令牌
        String token = tokenService.createToken(loginUser);

        //步骤5: 返回成功结果, 并且包含token
        return success().put(BaseConstants.STRING_TOKEN, token);
    }

    /**
     * 获取当前用户信息
     *
     * @return 当前登录用户信息
     */
    @GetMapping("/getInfo")
    public AjaxResult getInfo(){
        //步骤1: 获取当前登录用户的用户ID
        Long userId = SecurityUtils.getUserId();

        //步骤2: 根据用户ID查询用户信息
        User user = userService.selectUserByUserId(userId);

        //步骤3: 返回用户信息
        return success(user);
    }
}
