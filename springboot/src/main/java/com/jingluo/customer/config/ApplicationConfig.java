package com.jingluo.customer.config;

import com.jingluo.customer.constants.BaseConstants;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.Formatter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 17:11
 * @Desc: 程序基础配置类
 * @Note: 这个类是springboot应用程序的"基础设置中心", 相当于整个系统的"基础配置办公室"
 * @Note: 它负责配置一些通用的全局应用程序设置
 */
@Configuration //告诉spring: "我是配置类, 你启动的时候要读取我的配置"
@MapperScan("com.jingluo.**.mapper") //告诉mybatis 去哪里找数据库接口
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * 时区配置bean
     */
    @Bean //告诉spring: "把我返回的对象放到容器里, 其他地方可以拿来用"
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return jacksonObjectMapperBuilder ->
                //设置时区为系统默认时区
                jacksonObjectMapperBuilder.timeZone(TimeZone.getDefault());
    }

    /*
    分解理解:
    1.TimeZone.getDefault() -> 获取当前服务器的默认时区

    2.timeZone(...) -> 告诉系统使用这个时区

    3.整个流程:
        用户发来json数据 -. spring用该方法解析 -> jackson看到时间字段
        -> 按照配置的时区(比如北京时间) 来解析时间
        -> 存到数据库中或者返回给前端
     */

    /**
     * 注册全局日期格式化器
     * 作用: 让所有接口的 GET查询参数/表单参数 中的 Date 类型都能被正确解析,
     * 这样实体类不需要逐个字段加 @DateTimeFormat 注解
     * 支持两种格式:
     * 1. yyyy-MM-dd HH:mm:ss (如 2026-10-30 13:13:01, 正常传入的格式)
     * 2. ISO-8601 (如 2026-10-30T05:13:01.298Z, Swagger UI自动预填的格式)
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatter(new FlexibleDateFormatter());
    }

    /**
     * 宽容的日期转换器: 同时支持标准格式和ISO-8601格式的日期字符串
     */
    private static class FlexibleDateFormatter implements Formatter<Date> {
        //标准格式: 2026-10-30 13:13:01
        private static final DateTimeFormatter STANDARD_FORMAT =
            DateTimeFormatter.ofPattern(BaseConstants.STRING_DATE_TIME_PATTERN);
        //ISO-8601格式: 2026-10-30T05:13:01.298Z (Swagger UI对date-time类型自动填充的示例值)
        private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

        /*
        为什么方法上有一堆@NonNull?
        Formatter接口所在的spring包声明了@NonNullApi (约定: 参数和返回值默认都不允许为null),
        覆写它的方法时也要用@NonNull做出同样的承诺, 否则IDE会报"未标注方法覆写了已标注方法"的警告
        (parse要么返回结果要么抛异常, print的入参由spring保证非空, 所以这些承诺都是安全的)
         */

        /**
         * 解析: 把前端传来的日期字符串 转换成 Date对象 (字符串 -> Date)
         * 触发时机: 接口收到日期参数(GET查询参数/表单参数)时, spring自动调用本方法完成类型转换
         *
         * @param text   前端传来的日期字符串, 如 "2026-10-30 13:13:01"
         * @param locale 地区信息(本项目用不到, 但接口规定必须携带)
         * @return 转换好的Date对象 (绝不会为null, 解析失败会直接抛异常)
         * @throws ParseException 两种格式都无法识别时抛出, spring会把它变成参数错误返回给前端
         */
        @Override
        public @NonNull Date parse(@NonNull String text, @NonNull Locale locale) throws ParseException {
            //预处理: 空白字符串按空字符串处理, 其余去掉首尾空格 (防止 " 2026-10-30 13:13:01 " 因带空格而解析失败)
            String value = StringUtils.isBlank(text) ? BaseConstants.STRING_EMPTY : text.trim();
            //1.优先按标准格式解析: "yyyy-MM-dd HH:mm:ss"
            try {
                //转换链条: 字符串 -> LocalDateTime(只有日期时间, 不含时区) -> 按系统时区定位到具体时刻 -> Instant -> Date
                return Date.from(LocalDateTime.parse(value, STANDARD_FORMAT).atZone(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException ignored) {
                //格式不符, 继续尝试ISO格式
            }
            //2.再按ISO-8601格式解析 (字符串自带时区信息, 结尾的Z表示UTC时间)
            try {
                //转换链条: 字符串 -> OffsetDateTime(含时区) -> Instant -> Date (Date内部存的本就是UTC时刻, 无需再换时区)
                return Date.from(OffsetDateTime.parse(value, ISO_FORMAT).toInstant());
            } catch (DateTimeParseException e) {
                //两种格式都失败了, 说明传来的不是合法日期, 抛出异常交给spring统一处理
                throw new ParseException(BaseConstants.STRING_MSG_DATE_PARSE_FAILED_PREFIX + value
                    + BaseConstants.STRING_MSG_DATE_PARSE_FAILED_SUFFIX, 0);
            }
        }

        /**
         * 打印: 把Date对象 转回日期字符串 (Date -> 字符串)
         * 和parse正好是一对反向操作
         * 触发时机: spring需要把Date渲染成文本时自动调用 (如日志输出/视图展示场景)
         *
         * @param date   要转换的Date对象
         * @param locale 地区信息(本项目用不到, 但接口规定必须携带)
         * @return 标准格式的日期字符串, 如 "2026-10-30 13:13:01"
         */
        @Override
        public @NonNull String print(@NonNull Date date, @NonNull Locale locale) {
            //转换链条(与parse第1步互为逆操作): Date -> Instant -> 按系统时区转换 -> 按标准格式输出
            return date.toInstant().atZone(ZoneId.systemDefault()).format(STANDARD_FORMAT);
        }
    }
}
