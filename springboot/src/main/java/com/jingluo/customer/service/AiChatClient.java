package com.jingluo.customer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jingluo.customer.config.AiConfig;
import com.jingluo.customer.constants.BaseConstants;
import com.jingluo.customer.domain.response.ChatAnswerResult;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/4 16:05
 * @Desc: 智能问答 AI 客户端
 * @Note: 用 RestClient 调用 FastAPI 的多轮问答接口(意图识别 + 知识召回 + 答案生成),
 * @Note: 并把当前请求的 Authorization 透传给 AI 服务(由 FastAPI 复用同一 JWT 完成登录校验)。
 */
@Component
public class AiChatClient {

    //请求头字段名, 与后端 token.header 配置保持一致(默认 Authorization)
    @Value("${token.header:Authorization}")
    private String tokenHeader;

    // AI 服务配置: 从中读取 base-url
    private final AiConfig aiConfig;

    // Spring Boot 自动配置的 JSON 解析器: 用于把 FastAPI 的错误响应体解析成 JSON 节点
    private final ObjectMapper objectMapper;

    //构造器注入: Spring推荐的方式, 保证依赖不可变且不为null
    public AiChatClient(AiConfig aiConfig, ObjectMapper objectMapper) {
        this.aiConfig = aiConfig;
        this.objectMapper = objectMapper;
    }

    //调用 FastAPI 的 HTTP 客户端(AI 服务地址来自 ai.base-url)
    private RestClient restClient;

    /**
     * 初始化 RestClient: 连接超时5秒, 读取超时60秒(AI 含意图识别 + 召回 + 生成多次模型调用)
     */
    @PostConstruct
    public void init() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        //连接超时 5 秒: AI 服务未启动时尽快失败, 不阻塞客户输入
        requestFactory.setConnectTimeout(BaseConstants.INTEGER_CONNECT_TIMEOUT_MS);
        //读取超时 60 秒: 一次问答包含意图识别、召回与答案生成多次模型调用
        requestFactory.setReadTimeout(BaseConstants.INTEGER_PARSE_READ_TIMEOUT_MS);
        restClient = RestClient.builder()
                .baseUrl(aiConfig.getBaseUrl()) //基础地址: 来自 application.yml 的 ai.base-url
                .requestFactory(requestFactory)
                .build();
    }

    /**
     * 多轮知识库问答
     *
     * @param question 本轮问题
     * @param history 最近几轮历史消息([{role, content}]), 当前问题不在其中
     * @return 问答结果(答案/来源/意图/降级标记/耗时)
     */
    public ChatAnswerResult.ChatAnswer chat(String question, List<Map<String, String>> history) {
        //取出当前请求的 Authorization 头(用户登录后由前端携带), 非 Web 线程无请求上下文时给 null
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String authorization = Objects.isNull(attributes) ? null : attributes.getRequest().getHeader(tokenHeader);
        //请求体: 问题 + 历史消息(history 为空时传空数组, 与不传等价)
        Map<String, Object> body = new HashMap<>();
        body.put(BaseConstants.STRING_KEY_QUESTION, question);
        body.put(BaseConstants.STRING_KEY_HISTORY, history);
        //声明结果变量: 用于保存 FastAPI 返回的问答结果
        ChatAnswerResult result;
        try {
            RestClient.RequestHeadersSpec<?> request = restClient.post()
                    .uri(BaseConstants.STRING_PATH_AI_CHAT) //完整路径 /ai/chat
                    .body(body);
            //透传登录凭证: FastAPI 端复用同一 JWT 校验, 缺少凭证会被拒绝
            if (StringUtils.hasText(authorization)) {
                request = request.header(HttpHeaders.AUTHORIZATION, authorization);
            }

            result = request.retrieve().body(ChatAnswerResult.class);
        } catch (RestClientResponseException e) {
            //FastAPI 返回 4xx/5xx: 先尝试从响应体取业务提示, 解析失败时用通用文案
            String errorMsg = BaseConstants.STRING_MSG_AI_CHAT_CALL_FAILED;
            try {
                //按字节解析: 避免响应头未声明 charset 时中文乱码
                JsonNode node = objectMapper.readTree(e.getResponseBodyAsByteArray());
                if (Objects.nonNull(node) && node.hasNonNull(BaseConstants.STRING_KEY_MSG)) {
                    errorMsg = node.get(BaseConstants.STRING_KEY_MSG).asText();
                } else if (Objects.nonNull(node) && node.hasNonNull(BaseConstants.STRING_KEY_DETAIL)) {
                    //路由未注册等框架级错误只有 detail 字段, 同样透出便于定位
                    errorMsg = node.get(BaseConstants.STRING_KEY_DETAIL).asText();
                }
            } catch (Exception ignored) {
                //响应体不是合法 JSON 时忽略异常, 使用上面的通用文案
            }
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_CHAT_HTTP_FAILED_PREFIX + e.getStatusCode().value()
                + BaseConstants.STRING_MSG_AI_CHAT_HTTP_FAILED_SUFFIX + errorMsg);
        } catch (ResourceAccessException e) {
            //连接不上或读取超时: 给出明确的排查提示
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_CHAT_SERVICE_UNREACHABLE);
        }

        //防御性判断: 响应为空说明调用过程异常
        if (Objects.isNull(result)) {
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_CHAT_EMPTY_RESULT);
        }

        //防御性判断: 业务状态码不是 200 一律视为失败
        if (Objects.isNull(result.getCode()) || !BaseConstants.INTEGER_200.equals(result.getCode())) {
            throw new RuntimeException(StringUtils.hasText(result.getMsg()) ? result.getMsg()
                : BaseConstants.STRING_MSG_AI_CHAT_FAILED);
        }

        //防御性判断: 没有问答数据同样视为失败
        if (Objects.isNull(result.getData())) {
            throw new RuntimeException(BaseConstants.STRING_MSG_AI_CHAT_EMPTY_DATA);
        }

        return result.getData();
    }
}
