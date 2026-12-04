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

    // 长整型1
    public static final Long LONG_1 = 1L;

    // 长整型2
    public static final Long LONG_2 = 2L;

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

    // AI客户端: 长耗时接口读取超时(毫秒, 文档解析与智能问答共用, 均涉及多次模型调用)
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

    // FastAPI智能问答接口路径: 多轮知识库问答
    public static final String STRING_PATH_AI_CHAT = "/ai/chat";

    // 请求体字段名: 本轮问题
    public static final String STRING_KEY_QUESTION = "question";

    // 请求体字段名: 历史消息列表
    public static final String STRING_KEY_HISTORY = "history";

    // JSON响应字段名: FastAPI框架级错误详情(路由未注册等场景只有 detail 字段)
    public static final String STRING_KEY_DETAIL = "detail";

    // 提示消息: AI问答服务调用失败(通用兜底文案)
    public static final String STRING_MSG_AI_CHAT_CALL_FAILED = "AI 问答服务调用失败";

    // 提示消息: AI问答失败(HTTP状态码前缀, 拼接形如 "AI 问答失败(HTTP 500): 详情")
    public static final String STRING_MSG_AI_CHAT_HTTP_FAILED_PREFIX = "AI 问答失败(HTTP ";

    // 提示消息: AI问答失败(HTTP状态码与详情之间的连接符)
    public static final String STRING_MSG_AI_CHAT_HTTP_FAILED_SUFFIX = "): ";

    // 提示消息: AI问答失败(业务msg为空时的兜底文案)
    public static final String STRING_MSG_AI_CHAT_FAILED = "AI 问答失败";

    // 提示消息: 无法连接AI问答服务
    public static final String STRING_MSG_AI_CHAT_SERVICE_UNREACHABLE = "无法连接 AI 问答服务，请确认 FastAPI 已启动";

    // 提示消息: AI问答服务未返回结果
    public static final String STRING_MSG_AI_CHAT_EMPTY_RESULT = "AI 问答服务未返回结果";

    // 提示消息: AI问答服务未返回问答数据
    public static final String STRING_MSG_AI_CHAT_EMPTY_DATA = "AI 问答服务未返回问答数据";

    // FastAPI智能问答接口路径: SSE 流式问答
    public static final String STRING_PATH_AI_CHAT_STREAM = "/ai/chat/stream";

    // SSE协议数据行前缀(每条事件格式为 "data: {json}")
    public static final String STRING_SSE_DATA_PREFIX = "data:";

    // SSE协议通用结束标记(本接口以 done 事件收尾, 按通用规范兼容跳过)
    public static final String STRING_SSE_DONE_MARK = "[DONE]";

    // 提示消息: AI流式响应读取中断(拼接详情时的前缀)
    public static final String STRING_MSG_AI_STREAM_READ_INTERRUPTED_PREFIX = "AI 流式响应读取中断: ";

    // SSE连接超时时间(毫秒): 超时后容器触发 onTimeout 回调断开连接, 避免连接悬挂
    public static final Long LONG_SSE_TIMEOUT_MS = 180_000L;

    // 消息角色/事件类型: user(客户)
    public static final String STRING_ROLE_USER = "user";

    // 消息角色: assistant(AI)
    public static final String STRING_ROLE_ASSISTANT = "assistant";

    // SSE事件类型: 工具调用步骤
    public static final String STRING_EVENT_STAGE = "stage";

    // SSE事件类型: 增量文本
    public static final String STRING_EVENT_DELTA = "delta";

    // SSE事件类型: 最终结果
    public static final String STRING_EVENT_DONE = "done";

    // SSE事件类型: 流内异常
    public static final String STRING_EVENT_ERROR = "error";

    // JSON字段名: 事件类型
    public static final String STRING_KEY_TYPE = "type";

    // 响应字段名: 会话
    public static final String STRING_KEY_SESSION = "session";

    // 响应字段名: 客户消息
    public static final String STRING_KEY_USER_MESSAGE = "userMessage";

    // 响应字段名: AI消息
    public static final String STRING_KEY_AI_MESSAGE = "aiMessage";

    // JSON字段名: 来源引用列表
    public static final String STRING_KEY_SOURCES = "sources";

    // JSON字段名: 答案文本
    public static final String STRING_KEY_ANSWER = "answer";

    // JSON字段名: 意图元数据
    public static final String STRING_KEY_INTENT = "intent";

    // JSON字段名: 意图编码
    public static final String STRING_KEY_INTENT_CODE = "intentCode";

    // JSON字段名: 意图名称
    public static final String STRING_KEY_INTENT_NAME = "intentName";

    // JSON字段名: 意图置信度
    public static final String STRING_KEY_CONFIDENCE = "confidence";

    // JSON字段名: 情绪
    public static final String STRING_KEY_EMOTION = "emotion";

    // JSON字段名: 紧急度
    public static final String STRING_KEY_URGENCY = "urgency";

    // JSON字段名: 是否命中知识
    public static final String STRING_KEY_HIT = "hit";

    // JSON字段名: 召回条数
    public static final String STRING_KEY_RETRIEVAL_TOTAL = "retrievalTotal";

    // JSON字段名: 是否降级
    public static final String STRING_KEY_FALLBACK = "fallback";

    // JSON字段名: 降级原因
    public static final String STRING_KEY_FALLBACK_REASON = "fallbackReason";

    // 历史消息字段名: 消息角色
    public static final String STRING_KEY_ROLE = "role";

    // 历史消息字段名: 消息内容
    public static final String STRING_KEY_CONTENT = "content";

    // 咨询内容长度上限: 与 FastAPI 问答服务的截断保持一致
    public static final Integer INTEGER_MAX_CONTENT_CHARS = 500;

    // 首条消息生成会话标题的截取长度
    public static final Integer INTEGER_MAX_TITLE_CHARS = 30;

    // 降级原因截断长度: 防止异常堆栈撑大字段
    public static final Integer INTEGER_MAX_FALLBACK_REASON_CHARS = 200;

    // SQL片段: 会话消息条数自增2(一问一答)
    public static final String STRING_SQL_MESSAGE_COUNT_PLUS_2 = "message_count = message_count + 2";

    // SQL片段: 最近10条记录
    public static final String STRING_SQL_LIMIT_10 = "limit 10";

    // 提示消息: 请输入咨询内容
    public static final String STRING_MSG_CHAT_CONTENT_REQUIRED = "请输入咨询内容";

    // 提示消息: 会话已结束
    public static final String STRING_MSG_CHAT_SESSION_ENDED = "该会话已结束，请新建对话";

    // 提示消息: 会话不存在
    public static final String STRING_MSG_SESSION_NOT_FOUND = "会话不存在";

    // 提示消息: 来源数据序列化失败
    public static final String STRING_MSG_CHAT_SOURCES_SERIALIZE_FAILED = "来源数据序列化失败";

    // 提示消息: 问答失败兜底文案(异常消息为空时)
    public static final String STRING_MSG_CHAT_FAILED_RETRY = "问答失败, 请稍后重试";

    // 空JSON数组(sources 缺失时的兜底入库值, 保证前端按数组解析)
    public static final String STRING_JSON_EMPTY_ARRAY = "[]";

    // JWT声明键名: 登录用户信息
    public static final String STRING_KEY_USER_KEY = "user_key";

    // 响应字段名: 状态码
    public static final String STRING_KEY_CODE = "code";

    // 响应字段名: 数据对象
    public static final String STRING_KEY_DATA = "data";

    // 配置属性键名: 数据源连接URL
    public static final String STRING_KEY_DATASOURCE_URL = "spring.datasource.url";

    // 配置属性键名: 数据源用户名
    public static final String STRING_KEY_DATASOURCE_USERNAME = "spring.datasource.username";

    // 配置属性键名: 数据源密码
    public static final String STRING_KEY_DATASOURCE_PASSWORD = "spring.datasource.password";

    // 提示消息: 序列化用户信息失败
    public static final String STRING_MSG_USER_SERIALIZE_FAILED = "序列化用户信息失败";

    // 提示消息: Token已过期
    public static final String STRING_MSG_TOKEN_EXPIRED = "Token已过期";

    // 提示消息: 文件上传失败(拼接详情时的前缀)
    public static final String STRING_MSG_FILE_UPLOAD_FAILED_PREFIX = "文件上传失败: ";

    // 提示消息: 用户名已存在
    public static final String STRING_MSG_USERNAME_EXISTS = "用户名已存在, 请更换用户名后再注册";

    // 提示消息: 无法解析日期(拼接解析值时的前缀)
    public static final String STRING_MSG_DATE_PARSE_FAILED_PREFIX = "无法解析日期: ";

    // 提示消息: 无法解析日期(支持格式的说明)
    public static final String STRING_MSG_DATE_PARSE_FAILED_SUFFIX = ", 支持的格式为 yyyy-MM-dd HH:mm:ss 或 ISO-8601";

    // 提示消息: 默认操作成功
    public static final String STRING_MSG_SUCCESS = "操作成功";

    // 提示消息: 默认操作失败
    public static final String STRING_MSG_FAILED = "操作失败";

    // 提示消息: 首页启动成功欢迎语
    public static final String STRING_MSG_WELCOME = "恭喜你, 成功启动了SpringBoot后端~";

    // 提示消息: 登录用户名错误
    public static final String STRING_MSG_USERNAME_ERROR = "用户名错误";

    // 提示消息: 登录密码错误
    public static final String STRING_MSG_PASSWORD_ERROR = "密码错误";

    // 提示消息: 意图编码格式不合法
    public static final String STRING_MSG_INTENT_CODE_INVALID = "意图编码仅支持小写字母、数字和下划线";

    // 提示消息: 意图编码已存在(拼接编码值时的前缀)
    public static final String STRING_MSG_INTENT_CODE_EXISTS_PREFIX = "意图编码【";

    // 提示消息: 意图编码已存在(编码值之后的后缀)
    public static final String STRING_MSG_INTENT_CODE_EXISTS_SUFFIX = "】已存在";

    // 提示消息: 意图ID不能为空
    public static final String STRING_MSG_INTENT_ID_REQUIRED = "意图 ID不能为空";

    // 提示消息: 删除分类校验(拼接分类名称时的前缀)
    public static final String STRING_MSG_CATEGORY_PREFIX = "分类【";

    // 提示消息: 分类下存在FAQ禁止删除(分类名称之后的后缀)
    public static final String STRING_MSG_CATEGORY_HAS_FAQ_SUFFIX = "】下存在FAQ，无法删除";

    // 提示消息: 分类下存在文档禁止删除(分类名称之后的后缀)
    public static final String STRING_MSG_CATEGORY_HAS_DOC_SUFFIX = "】下存在文档，无法删除";

    // 字符集名称: UTF-8
    public static final String STRING_CHARSET_UTF8 = "UTF-8";

    // 整型401(未认证状态码)
    public static final Integer INTEGER_401 = 401;

    // 提示消息: 登录已过期需重新登录
    public static final String STRING_MSG_LOGIN_EXPIRED = "登录已过期, 请重新登录";

    // 提示消息: 注册失败
    public static final String STRING_MSG_REGISTER_FAILED = "注册失败";

    // 提示消息: 核心角色不允许删除
    public static final String STRING_MSG_ROLE_DELETE_FORBIDDEN = "超级管理员和普通用户是系统的核心角色, 不允许删除";

    // 提示消息: 头像上传失败
    public static final String STRING_MSG_AVATAR_UPLOAD_FAILED = "上传头像失败, 请重新上传";

    // 提示消息: 新密码与旧密码相同
    public static final String STRING_MSG_NEW_PWD_SAME_AS_OLD = "新密码不能与旧密码相同";

    // 提示消息: 旧密码错误
    public static final String STRING_MSG_OLD_PWD_ERROR = "旧密码错误";

    // 提示消息: 修改密码失败
    public static final String STRING_MSG_PWD_UPDATE_FAILED = "修改密码失败, 请重新填写后提交";

    // 提示消息: 上级菜单不能选择自己
    public static final String STRING_MSG_MENU_PARENT_SELF_FORBIDDEN = "上级菜单不能选择自己";

    // 整型5
    public static final Integer INTEGER_5 = 5;

    // 整型500(系统错误状态码)
    public static final Integer INTEGER_500 = 500;

    // 数据库健康检查: 诊断数据源获取连接的最大等待(毫秒)
    public static final Integer INTEGER_DB_CHECK_MAX_WAIT_MS = 5000;
}
