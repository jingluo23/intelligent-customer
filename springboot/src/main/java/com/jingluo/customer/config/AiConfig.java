package com.jingluo.customer.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 17:09
 * @Desc: AI 服务(FastAPI)配置
 * @Note: 对应 application.yml 中的 ai.* 配置项,
 * @Note: 目前只有 base-url(文档解析、知识检索等 AI 接口的统一入口地址)
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    //AI 服务基础地址, 如 http://localhost:8000
    private String baseUrl;

}
