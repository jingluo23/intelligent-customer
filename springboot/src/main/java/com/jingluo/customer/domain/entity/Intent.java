package com.jingluo.customer.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/3 16:02
 * @Desc: 意图配置对象 intent
 */
@Data
@TableName("intent")
public class Intent {

    //意图 ID
    @TableId(value = "intent_id", type = IdType.AUTO)
    private Long intentId;

    //意图编码
    @NotBlank(message = "意图编码不能为空")
    @TableField("intent_code")
    private String intentCode;

    //意图名称
    @NotBlank(message = "意图名称不能为空")
    @TableField("intent_name")
    private String intentName;

    //意图说明
    @TableField("description")
    private String description;

    //示例问法(JSON数组字符串)
    @TableField("example_questions")
    private String exampleQuestions;

    //关键词(逗号分隔)
    @TableField("keywords")
    private String keywords;

    //创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    //更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("update_time")
    private Date updateTime;
}
