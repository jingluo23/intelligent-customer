package com.jingluo.customer.domain.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 15:17
 * @Desc: 修改个人密码时的对象
 */
@NoArgsConstructor
@Data
public class SubmitPwdBody {

    // 旧密码
    @NotBlank(message = "旧密码不能为空")
    private String oldPassword;

    // 新密码
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
    // 确认密码
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
}
