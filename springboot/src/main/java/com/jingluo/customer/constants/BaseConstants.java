package com.jingluo.customer.constants;

import java.util.List;
import java.util.Set;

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

    // 整型1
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

    // SQL片段: 仅取一条记录
    public static final String STRING_SQL_LIMIT_1 = "limit 1";

    // 日期时间格式(yyyy-MM-dd HH:mm:ss)
    public static final String STRING_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    // 知识同步状态名称: 待同步
    public static final String STRING_STATUS_NAME_PENDING = "待同步";

    // 知识同步状态名称: 已同步
    public static final String STRING_STATUS_NAME_SYNCED = "已同步";

    // 知识同步状态名称: 失败
    public static final String STRING_STATUS_NAME_FAILED = "失败";

    // 响应字段名: 同步状态码
    public static final String STRING_KEY_SYNC_STATUS = "syncStatus";

    // 响应字段名: 同步状态中文名称
    public static final String STRING_KEY_STATUS_NAME = "statusName";

    // 响应字段名: AI服务是否可用
    public static final String STRING_KEY_AI_AVAILABLE = "aiAvailable";

    // 响应字段名: 索引向量条数
    public static final String STRING_KEY_ITEM_COUNT = "itemCount";

    // 响应字段名/指纹键: FAQ条数
    public static final String STRING_KEY_FAQ_COUNT = "faqCount";

    // 响应字段名/指纹键: 已解析文档块数
    public static final String STRING_KEY_CHUNK_COUNT = "chunkCount";

    // 指纹键: FAQ最大更新时间
    public static final String STRING_KEY_FAQ_MAX_UPDATE_TIME = "faqMaxUpdateTime";

    // 指纹键: 文档块最大更新时间
    public static final String STRING_KEY_CHUNK_MAX_UPDATE_TIME = "chunkMaxUpdateTime";

    // 指纹键: 最大文档块ID
    public static final String STRING_KEY_MAX_CHUNK_ID = "maxChunkId";

    // 响应字段名: 上次同步时间
    public static final String STRING_KEY_LAST_SYNC_TIME = "lastSyncTime";

    // 响应字段名: 上次同步耗时(毫秒)
    public static final String STRING_KEY_LAST_ELAPSED_MS = "lastElapsedMs";

    // 响应字段名: 上次操作人
    public static final String STRING_KEY_LAST_OPERATOR = "lastOperator";

    // 响应字段名: 上次失败原因
    public static final String STRING_KEY_LAST_ERROR_MSG = "lastErrorMsg";

    //参与指纹比对的 5 个键: 与 KnowledgeSyncMapper.xml 的统计别名、FastAPI 语料指纹的键逐一对应
    //itemCount 需要展开 FAQ 候选才能算出, embeddingModel 属于索引侧配置, 均不参与比对
    public static final List<String> FINGERPRINT_KEYS = List.of(
            STRING_KEY_FAQ_COUNT, STRING_KEY_FAQ_MAX_UPDATE_TIME, STRING_KEY_CHUNK_COUNT,
            STRING_KEY_CHUNK_MAX_UPDATE_TIME, STRING_KEY_MAX_CHUNK_ID);

    // AI同步客户端: 连接超时(毫秒)
    public static final Integer INTEGER_CONNECT_TIMEOUT_MS = 5000;

    // AI同步客户端: 读取超时(毫秒)
    public static final Integer INTEGER_READ_TIMEOUT_MS = 30000;

    // FastAPI知识同步接口路径: 查询索引状态
    public static final String STRING_PATH_AI_KNOWLEDGE_SYNC_STATUS = "/ai/knowledge/sync/status";

    // JSON响应字段名: 提示消息
    public static final String STRING_KEY_MSG = "msg";

    // 提示消息: AI索引状态服务调用失败(通用兜底文案)
    public static final String STRING_MSG_AI_STATUS_CALL_FAILED = "AI 索引状态服务调用失败";

    // 提示消息: AI索引状态查询失败
    public static final String STRING_MSG_AI_STATUS_QUERY_FAILED = "AI 索引状态查询失败";

    // 提示消息: AI索引状态查询失败(拼接详情时的前缀)
    public static final String STRING_MSG_AI_STATUS_QUERY_FAILED_PREFIX = "AI 索引状态查询失败: ";

    // 提示消息: 无法连接AI服务
    public static final String STRING_MSG_AI_SERVICE_UNREACHABLE = "无法连接 AI 服务，请确认 FastAPI 已启动";

    // 提示消息: AI索引状态服务未返回结果
    public static final String STRING_MSG_AI_STATUS_EMPTY_RESULT = "AI 索引状态服务未返回结果";

    // 提示消息: AI索引状态服务未返回状态数据
    public static final String STRING_MSG_AI_STATUS_EMPTY_DATA = "AI 索引状态服务未返回状态数据";

    // AI索引重建客户端: 读取超时(毫秒, 全量向量化耗时长于状态查询)
    public static final Integer INTEGER_REBUILD_READ_TIMEOUT_MS = 180000;

    // FastAPI知识同步接口路径: 强制重建索引
    public static final String STRING_PATH_AI_KNOWLEDGE_SYNC_REBUILD = "/ai/knowledge/sync/rebuild";

    // 提示消息: AI索引重建服务调用失败(通用兜底文案)
    public static final String STRING_MSG_AI_REBUILD_CALL_FAILED = "AI 索引重建服务调用失败";

    // 提示消息: AI索引重建失败
    public static final String STRING_MSG_AI_REBUILD_FAILED = "AI 索引重建失败";

    // 提示消息: AI索引重建失败(拼接详情时的前缀)
    public static final String STRING_MSG_AI_REBUILD_FAILED_PREFIX = "AI 索引重建失败: ";

    // 提示消息: AI索引重建服务未返回结果
    public static final String STRING_MSG_AI_REBUILD_EMPTY_RESULT = "AI 索引重建服务未返回结果";

    // 提示消息: AI索引重建服务未返回重建数据
    public static final String STRING_MSG_AI_REBUILD_EMPTY_DATA = "AI 索引重建服务未返回重建数据";

    //失败原因入库前的最大长度, 与 knowledge_sync.error_msg 字段长度(varchar 500)一致
    public static final int INTEGER_ERROR_MSG_MAX_LENGTH = 500;

    // 响应字段名: 索引是否已重建
    public static final String STRING_KEY_REBUILT = "rebuilt";

    // 响应字段名: 重建耗时(毫秒)
    public static final String STRING_KEY_ELAPSED_MS = "elapsedMs";

    // 提示消息: 未知错误(异常消息为空时的兜底文案)
    public static final String STRING_MSG_UNKNOWN_ERROR = "未知错误";

    // 提示消息: 知识库暂无可同步内容(空库重建成功时)
    public static final String STRING_MSG_KNOWLEDGE_EMPTY = "知识库暂无可同步内容";

    // 提示消息: 索引重建成功
    public static final String STRING_MSG_REBUILD_SUCCESS = "索引重建成功";

    // AI文档解析客户端: 读取超时(毫秒, 文档解析耗时长于状态查询)
    public static final Integer INTEGER_PARSE_READ_TIMEOUT_MS = 60000;

    // FastAPI知识库接口路径: 文档解析切分
    public static final String STRING_PATH_AI_KNOWLEDGE_DOCUMENT_PARSE = "/ai/knowledge/document/parse";

    // multipart表单字段名: 文件
    public static final String STRING_FORM_KEY_FILE = "file";

    // multipart表单字段名: 文档名称
    public static final String STRING_FORM_KEY_DOC_NAME = "docName";

    // multipart表单字段名: 文件类型
    public static final String STRING_FORM_KEY_FILE_TYPE = "fileType";

    // multipart文件部分的ASCII文件名前缀(拼接fileType得到完整文件名)
    public static final String STRING_PARSE_FILENAME_PREFIX = "document.";

    // 提示消息: 读取文档文件失败(拼接详情时的前缀)
    public static final String STRING_MSG_DOC_READ_FAILED_PREFIX = "读取文档文件失败: ";

    // 提示消息: AI文档解析失败
    public static final String STRING_MSG_AI_PARSE_FAILED = "AI 文档解析失败";

    // 提示消息: AI文档解析失败(拼接详情时的前缀)
    public static final String STRING_MSG_AI_PARSE_FAILED_PREFIX = "AI 文档解析失败: ";

    // 提示消息: 无法连接AI文档解析服务
    public static final String STRING_MSG_AI_PARSE_SERVICE_UNREACHABLE = "无法连接 AI 文档解析服务，请确认 FastAPI 已启动";

    // 提示消息: AI文档解析服务未返回结果
    public static final String STRING_MSG_AI_PARSE_EMPTY_RESULT = "AI 文档解析服务未返回结果";

    // 提示消息: AI服务未返回切分块
    public static final String STRING_MSG_AI_PARSE_EMPTY_CHUNKS = "AI 服务未返回切分块";

    // 提示消息: AI文档解析服务调用失败(通用兜底文案)
    public static final String STRING_MSG_AI_PARSE_CALL_FAILED = "AI 文档解析服务调用失败";

    //允许上传的文档后缀(不支持旧版 .doc)
    public static final Set<String> ALLOWED_FILE_TYPES = Set.of("pdf", "docx", "txt", "md");

    //单个文档大小上限: 20MB
    public static final long MAX_FILE_SIZE = 20L * 1024 * 1024;

    // 知识文档上传子目录名
    public static final String STRING_KNOWLEDGE_DIR = "/knowledge";

    // 知识文档访问路径前缀
    public static final String STRING_KNOWLEDGE_PREFIX = "/profile/knowledge/";

    // 静态资源访问路径前缀
    public static final String STRING_PROFILE_PREFIX = "/profile/";

    // 整型2
    public static final Integer INTEGER_2 = 2;

    // 整型3
    public static final Integer INTEGER_3 = 3;

    // 提示消息: 所选分类不存在
    public static final String STRING_MSG_CATEGORY_NOT_FOUND = "所选分类不存在";

    // 提示消息: 无法获取文件名
    public static final String STRING_MSG_FILENAME_MISSING = "无法获取文件名，请重新选择文件";

    // 提示消息: 不支持的文件格式
    public static final String STRING_MSG_FILE_TYPE_UNSUPPORTED = "不支持的文件格式，仅支持 pdf、docx、txt、md";

    // 提示消息: 文件大小超限
    public static final String STRING_MSG_FILE_TOO_LARGE = "文件大小不能超过20MB";

    // 提示消息: 文件保存失败(拼接详情时的前缀)
    public static final String STRING_MSG_FILE_SAVE_FAILED_PREFIX = "文件保存失败: ";

    // 提示消息: 文档保存失败(建档失败)
    public static final String STRING_MSG_DOC_SAVE_FAILED = "文档保存失败";

    // 提示消息: 文档不存在
    public static final String STRING_MSG_DOC_NOT_FOUND = "文档不存在";

    // 提示消息: 文档文件不存在, 无法重新解析
    public static final String STRING_MSG_DOC_FILE_MISSING = "文档文件不存在，无法重新解析";

    // 提示消息: 文档ID不能为空
    public static final String STRING_MSG_DOC_ID_REQUIRED = "文档ID不能为空";

    // 提示消息: 切分块ID不能为空
    public static final String STRING_MSG_CHUNK_ID_REQUIRED = "切分块ID不能为空";

    // 提示消息: 切分块内容不能为空
    public static final String STRING_MSG_CHUNK_CONTENT_REQUIRED = "切分块内容不能为空";

    // 提示消息: 切分块不存在
    public static final String STRING_MSG_CHUNK_NOT_FOUND = "切分块不存在";

    // 提示消息: 请选择要删除的切分块
    public static final String STRING_MSG_CHUNK_SELECT_REQUIRED = "请选择要删除的切分块";

    // 提示消息: 切分块不存在或已删除
    public static final String STRING_MSG_CHUNK_ALREADY_DELETED = "切分块不存在或已删除";

    // 提示消息: 请选择要删除的文档
    public static final String STRING_MSG_DOC_SELECT_REQUIRED = "请选择要删除的文档";

    // 提示消息: 文档不存在或已删除
    public static final String STRING_MSG_DOC_ALREADY_DELETED = "文档不存在或已删除";

    // 提示消息: 文档解析失败(失败原因为空时的兜底文案)
    public static final String STRING_MSG_DOC_PARSE_FAILED = "文档解析失败";

    // 提示消息: 重新解析成功
    public static final String STRING_MSG_REPARSE_SUCCESS = "重新解析成功";

    // 提示消息: 重新解析失败(拼接详情时的前缀)
    public static final String STRING_MSG_REPARSE_FAILED_PREFIX = "重新解析失败: ";
}
