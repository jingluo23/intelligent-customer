package com.jingluo.customer.domain.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 9:15
 * @Desc: 用户登录对象
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginBody {

    //用户名
    @NotBlank(message = "用户名不能为空")
    private String userName;

    //用户密码
    @NotBlank(message = "用户密码不能为空")
    private String password;
}
