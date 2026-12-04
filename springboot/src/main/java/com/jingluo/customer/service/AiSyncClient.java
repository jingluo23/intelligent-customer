package com.jingluo.customer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jingluo.customer.config.AiConfig;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.domain.response.SyncIndexStatus;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 11:31
 * @Desc: 知识同步 AI 客户端
 * @Note: 用 RestClient 调用 FastAPI 的知识同步接口(查询本地向量索引状态),
 * @Note: 并把当前请求的 Authorization 透传给 AI 服务(由 FastAPI 复用同一 JWT 完成登录校验)。
 * @Note: 独立于文档解析客户端: 状态查询是只读轻操作, 读写超时更短, 两者互不影响。
 */
@Component //告诉 Spring: 我是组件, 请把我放进容器统一管理
public class AiSyncClient {

    //请求头字段名, 与后端 token.header 配置保持一致(默认 Authorization)
    @Value("${token.header:Authorization}")
    private String tokenHeader; //保存请求头字段名, 供读取当前请求的登录凭证使用

    //AI 服务配置: 从中读取 base-url
    private final AiConfig aiConfig;

    //Spring Boot 自动配置的 JSON 解析器: 用于把 FastAPI 的错误响应体解析成 JSON 节点
    private final ObjectMapper objectMapper;

    //调用 FastAPI 的 HTTP 客户端(AI 服务地址来自 ai.base-url, 在 @PostConstruct 中构建)
    private RestClient restClient; //保存构建好的客户端实例, 所有请求共用

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public AiSyncClient(AiConfig aiConfig, ObjectMapper objectMapper) {
        this.aiConfig = aiConfig;
        this.objectMapper = objectMapper;
    }

    /**
     * 初始化 RestClient: 连接超时5秒, 读取超时30秒(状态查询只读集合元数据, 耗时短)
     */
    @PostConstruct //标记初始化方法: Spring 创建完本对象后会自动调用一次
    public void init() {
        //创建简单请求工厂: 真正负责建立连接并发送 HTTP 请求
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        //连接超时: AI 服务未启动时尽快失败, 由 Service 降级为"索引状态未知"
        requestFactory.setConnectTimeout(BaseConstants.INTEGER_CONNECT_TIMEOUT_MS);
        //读取超时: 只读集合元数据不应长时间等待, 不沿用解析接口的 60 秒
        requestFactory.setReadTimeout(BaseConstants.INTEGER_READ_TIMEOUT_MS);
        //构建 RestClient: 指定基础地址与请求工厂, 后续调用只需写相对路径
        restClient = RestClient.builder()
                .baseUrl(aiConfig.getBaseUrl()) //基础地址: 来自 application.yml 的 ai.base-url
                .requestFactory(requestFactory) //使用上面配置好超时的请求工厂
                .build(); //构建客户端实例
    }

    /**
     * 查询 FastAPI 本地向量索引状态(只读, 不触发构建)
     *
     * @return 索引状态数据(built/itemCount/fingerprint)
     */
    public SyncIndexStatus.IndexData indexStatus() {
        //取出当前请求的 Authorization 头(用户登录后由前端携带), 非 Web 线程无请求上下文时给 null
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String authorization = Objects.isNull(attributes) ? null : attributes.getRequest().getHeader(tokenHeader);

        //声明结果变量: 用于保存 FastAPI 返回的索引状态
        SyncIndexStatus result;
        try {
            //构建 GET 请求: 相对路径与 baseUrl 拼接后得到完整地址
            RestClient.RequestHeadersSpec<?> request = restClient.get()
                    .uri(BaseConstants.STRING_PATH_AI_KNOWLEDGE_SYNC_STATUS); //完整路径 /ai/knowledge/sync/status
            //透传登录凭证: FastAPI 端复用同一 JWT 校验, 缺少凭证会被拒绝
            if (StringUtils.hasText(authorization)) {
                //把用户请求里的 Authorization 原样带上(包含 Bearer 前缀)
                request = request.header(HttpHeaders.AUTHORIZATION, authorization);
            }
            //发送请求: 并把响应 JSON 反序列化为结果对象
            result = request.retrieve().body(SyncIndexStatus.class);
        } catch (RestClientResponseException e) {
            //FastAPI 返回 4xx/5xx: 先尝试从响应体取业务提示, 解析失败时用通用文案
            String errorMsg = BaseConstants.STRING_MSG_AI_STATUS_CALL_FAILED;
            try {
                //按字节解析: 避免响应头未声明 charset 时中文乱码
                JsonNode node = objectMapper.readTree(e.getResponseBodyAsByteArray());
                //响应体是 JSON 且包含 msg 字段时, 使用其中的业务提示
                if (Objects.nonNull(node) && node.hasNonNull(BaseConstants.STRING_KEY_MSG)) {
                    errorMsg = node.get(BaseConstants.STRING_KEY_MSG).asText();
                }
            } catch (Exception ignored) {
                //响应体不是合法 JSON 时忽略异常, 使用上面的通用文案
            }

            throw new RuntimeException(BaseConstants.STRING_MSG_AI_STATUS_QUERY_FAILED_PREFIX + errorMsg);
        } catch (ResourceAccessException e) {
            //连接不上或读取超时: 给出明确的排查提示
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_SERVICE_UNREACHABLE);
        }

        //防御性判断: 响应为空说明调用过程异常
        if (Objects.isNull(result)) {
            //抛出业务异常, 由 Service 降级为"索引状态未知"
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_STATUS_EMPTY_RESULT);
        }

        //防御性判断: 业务状态码不是 200 一律视为失败(用 equals 避免 Integer 引用比较)
        if (Objects.isNull(result.getCode()) || !BaseConstants.INTEGER_200.equals(result.getCode())) {
            //优先使用 FastAPI 返回的提示, 没有提示时使用通用文案
            throw new RuntimeException(StringUtils.hasText(result.getMsg()) ? result.getMsg() : BaseConstants.STRING_MSG_AI_STATUS_QUERY_FAILED);
        }

        //防御性判断: 没有状态数据同样视为失败(不能拿空对象去比对指纹)
        if (Objects.isNull(result.getData())) {
            //抛出业务异常, 由 Service 降级为"索引状态未知"
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_STATUS_EMPTY_DATA);
        }

        //校验全部通过: 返回索引状态数据(是否构建/条数/语料指纹)
        return result.getData();
    }
}
