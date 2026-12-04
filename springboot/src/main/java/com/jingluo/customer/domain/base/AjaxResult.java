package com.jingluo.customer.domain.base;

import com.jingluo.customer.constants.BaseConstants;

import java.util.HashMap;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/1 17:04
 * @Desc: 操作消息提醒
 */
public class AjaxResult extends HashMap<String, Object> {

    /**
     * 初始化一个新创建的 AjaxResult对象, 使其表示一个空消息
     */
    public AjaxResult() {

    }

    /**
     * 初始化一个新创建的 AjaxResult对象
     *
     * @param code 状态码
     * @param msg  返回消息
     */
    public AjaxResult(int code, String msg) {
        super.put(BaseConstants.STRING_KEY_CODE, code);
        super.put(BaseConstants.STRING_KEY_MSG, msg);
    }

    /**
     * 初始化一个新创建的 AjaxResult对象
     *
     * @param code 状态码
     * @param msg  返回消息
     * @param data 数据对象
     */
    public AjaxResult(int code, String msg, Object data) {
        super.put(BaseConstants.STRING_KEY_CODE, code);
        super.put(BaseConstants.STRING_KEY_MSG, msg);

        if (Objects.nonNull(data)) {
            super.put(BaseConstants.STRING_KEY_DATA, data);
        }
    }

    /**
     * 返回成功消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 成功消息
     */
    public static AjaxResult success(String msg, Object data) {
        return new AjaxResult(BaseConstants.INTEGER_200, msg, data);
    }

    /**
     * 返回成功消息
     *
     * @return 成功消息
     */
    public static AjaxResult success() {
        return AjaxResult.success(BaseConstants.STRING_MSG_SUCCESS);
    }

    /**
     * 返回成功数据
     *
     * @param data 数据对象
     * @return 数据
     */
    public static AjaxResult success(Object data) {
        return AjaxResult.success(BaseConstants.STRING_MSG_SUCCESS, data);
    }

    /**
     * 返回成功消息
     *
     * @param msg 返回内容
     * @return 成功消息
     */
    public static AjaxResult success(String msg) {
        return AjaxResult.success(msg, null);
    }

    /**
     * 返回错误消息
     *
     * @return 错误消息
     */
    public static AjaxResult error() {
        return AjaxResult.error(BaseConstants.STRING_MSG_FAILED);
    }

    /**
     * 返回错误消息
     *
     * @param msg 返回内容
     * @return 错误消息
     */
    public static AjaxResult error(String msg) {
        return AjaxResult.error(msg, null);
    }

    /**
     * 返回错误消息
     *
     * @param msg  返回内容
     * @param data 数据对象
     * @return 错误消息
     */
    public static AjaxResult error(String msg, Object data) {
        return new AjaxResult(BaseConstants.INTEGER_500, msg, data);
    }

    /**
     * 返回错误消息
     * @param code 状态码
     * @param msg 返回内容
     * @return 错误消息
     */
    public static AjaxResult error(int code, String msg) {
        return new AjaxResult(code, msg, null);
    }

    /**
     * 方便链式调用
     * @param key 键
     * @param value 值
     * @return 数据对象
     */
    @Override
    public AjaxResult put(String key, Object value) {
        super.put(key, value);

        return this;
    }
}
