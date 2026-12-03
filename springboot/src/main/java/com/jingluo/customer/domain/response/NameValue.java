package com.jingluo.customer.domain.response;

import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 15:35
 * @Desc:
 */
@Data
public class NameValue {

    //分组名称
    private String name;

    //分组数量
    private Long value;
}
