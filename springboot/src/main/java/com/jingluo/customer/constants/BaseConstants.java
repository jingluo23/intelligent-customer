package com.jingluo.customer.constants;

/**
 * @Author: 鲸落
 * @Date: 2026/12/2 11:01
 * @Desc: 基础常量类
 */
public class BaseConstants {

    // 长整型0
    public static final Long LONG_0 = 0L;

    // 整型0
    public static final Integer INTEGER_0 = 0;

    // 字符串大写M
    public static final String STRING_UPPER_M = "M";

    // 字符串大写C
    public static final String STRING_UPPER_C = "C";

    // 字符串斜线
    public static final String STRING_SLASH = "/";

    // 字符串下划线
    public static final String STRING_UNDER_LINE = "_";

    // 字符串Layout
    public static final String STRING_LAYOUT = "Layout";

    // 字符串ParentView
    public static final String STRING_PARENT_VIEW = "ParentView";

    // 相对路径前缀(Unix风格)
    public static final String STRING_RELATIVE_PATH_PREFIX_UNIX = "./";

    // 相对路径前缀(Windows风格)
    public static final String STRING_RELATIVE_PATH_PREFIX_WINDOWS = ".\\";

    // Maven项目对象模型文件名
    public static final String STRING_POM_FILE = "pom.xml";

    // 用户工作目录的系统属性名
    public static final String STRING_USER_DIR = "user.dir";

    // 字符串点号(文件扩展名分隔符)
    public static final String STRING_DOT = ".";

    // 字符串横线(UUID中的分隔符)
    public static final String STRING_HORIZONTAL_LINE = "-";

    // 头像子目录名
    public static final String STRING_AVATAR_DIR = "/avatar";

    // 头像访问路径前缀
    public static final String STRING_AVATAR_PREFIX = "/profile/avatar/";

    // 空字符串
    public static final String STRING_EMPTY = "";

    // 上传文件子目录名
    public static final String STRING_UPLOAD_DIR = "/upload";

    // 上传文件访问路径前缀
    public static final String STRING_UPLOAD_PREFIX = "/profile/upload/";

    // 响应字段名: 文件访问URL
    public static final String STRING_URL = "url";

    // 响应字段名: 文件名
    public static final String STRING_FILE_NAME = "fileName";

    // 响应字段名: 服务器保存的新文件名
    public static final String STRING_NEW_FILE_NAME = "newFileName";

    // 响应字段名: 用户上传的原始文件名
    public static final String STRING_ORIGINAL_FILENAME = "originalFilename";

    // 响应字段名: JWT令牌
    public static final String STRING_TOKEN = "token";

    // 响应字段名: 选中的菜单ID列表
    public static final String STRING_CHECKED_KEYS = "checkedKeys";

    // 响应字段名: 菜单树列表
    public static final String STRING_MENUS = "menus";

    // 响应字段名: 头像图片地址
    public static final String STRING_IMG_URL = "imgUrl";

    // 请求参数名: 当前页码
    public static final String STRING_PAGE_NUM = "pageNum";

    // 请求参数名: 每页条数
    public static final String STRING_PAGE_SIZE = "pageSize";

    // 默认页码
    public static final Integer INTEGER_1 = 1;

    // 默认每页条数
    public static final Integer INTEGER_10 = 10;

    // 成功状态码
    public static final Integer INTEGER_200 = 200;

    // 提示消息: 查询列表成功
    public static final String STRING_QUERY_LIST_SUCCESS = "查询列表成功";

    // 通配符(匹配任意值)
    public static final String STRING_WILDCARD = "*";

    // 所有路径的URL匹配模式
    public static final String STRING_ALL_PATH_PATTERN = "/**";

    // 本地文件上传的静态资源映射路径模式
    public static final String STRING_PROFILE_PATH_PATTERN = "/profile/**";

    // 本地文件系统协议前缀
    public static final String STRING_FILE_PROTOCOL_PREFIX = "file:";

    // 跨域预检请求缓存时间(单位:秒)
    public static final Long LONG_CORS_MAX_AGE = 1800L;

    // 根路径(对应首页启动提示接口)
    public static final String STRING_PATH_ROOT = "/";

    // 登录接口路径
    public static final String STRING_PATH_LOGIN = "/login";

    // 注册接口路径
    public static final String STRING_PATH_REGISTER = "/register";

    // 退出登录接口路径
    public static final String STRING_PATH_LOGOUT = "/logout";

    // Swagger接口文档页面路径
    public static final String STRING_PATH_DOCS = "/docs";

    // Swagger UI静态资源路径模式
    public static final String STRING_PATH_SWAGGER_UI = "/swagger-ui/**";

    // Swagger UI首页路径
    public static final String STRING_PATH_SWAGGER_UI_HTML = "/swagger-ui.html";

    // OpenAPI接口描述路径模式
    public static final String STRING_PATH_API_DOCS = "/v3/api-docs/**";

    // Swagger依赖的webjars静态资源路径模式
    public static final String STRING_PATH_WEBJARS = "/webjars/**";

    // Swagger认证方案名称(Authorize按钮对应的"钥匙"名)
    public static final String STRING_BEARER_SCHEME_NAME = "Bearer";

    // Authorization请求头中token的Bearer前缀(注意末尾带空格)
    public static final String STRING_BEARER_HEADER_PREFIX = "Bearer ";

    // OpenAPI规范要求的HTTP认证scheme值(小写)
    public static final String STRING_BEARER_AUTH_SCHEME = "bearer";

    // Bearer令牌的格式标识
    public static final String STRING_BEARER_FORMAT_JWT = "JWT";

    // Swagger文档标题
    public static final String STRING_API_DOC_TITLE = "WMS 仓库管理系统接口文档";

    // Swagger文档描述
    public static final String STRING_API_DOC_DESCRIPTION = "在线接口调试文档: 先调用 /login 获取token, 再点击右上角 Authorize 填入即可测试需要登录的接口";

    // Swagger文档版本号
    public static final String STRING_API_DOC_VERSION = "1.0";

    // OpenAPI的date-time格式标记
    public static final String STRING_DATE_TIME_FORMAT = "date-time";

    // Swagger文档中日期字段统一展示的示例值(yyyy-MM-dd HH:mm:ss)
    public static final String STRING_DATE_EXAMPLE = "2026-10-30 13:13:01";

    // 趋势图统计天数(含今天)
    public static final Integer INTEGER_TREND_DAYS = 7;

    // 日期格式(与SQL中date_format的输出格式保持一致)
    public static final String STRING_DATE_PATTERN = "yyyy-MM-dd";

    //意图编码规则: 只允许小写字母、数字与下划线
    public static final String INTENT_CODE_PATTERN = "^[a-z0-9_]+$";
}
