# AI 通用智能客服系统 API 接口文档

> 本文档依据当前代码实现整理, 覆盖 **Spring Boot 业务后端** 与 **FastAPI AI 服务** 的全部对外接口。
> 代码发生变更时请同步更新本文档。

---

## 一、总体说明

### 1.1 服务组成

| 服务 | 技术栈 | 默认地址 | 职责 |
| --- | --- | --- | --- |
| 业务后端 | Spring Boot + MyBatis Plus + MySQL | `http://localhost:8080` | 认证、用户/角色/菜单、会话与消息、知识库管理、统计看板, 并作为 AI 服务的唯一调用方 |
| AI 服务 | FastAPI + SQLAlchemy + Chroma + 百炼/DeepSeek | `http://localhost:8000` | 文档解析切分、意图识别、知识检索、索引同步、RAG 问答(同步/流式) |
| 前端 | Vue3 + Vite | `http://localhost:90` | 管理端与用户端页面 |

调用关系:

```
浏览器 ──/base──▶ Spring Boot(8080) ──HTTP──▶ FastAPI(8000) ──▶ 大模型 / 向量模型
   └──────/agent──────────────────────────▶ FastAPI(8000)  (知识检索测试直连)
```

- 开发环境 Vite 代理: `/base` → `http://localhost:8080`, `/agent` → `http://localhost:8000`。
- 除登录、注册、探活与静态资源外, 所有接口都需要登录。
- Spring Boot 调用 FastAPI 时会透传当前请求的 `Authorization` 头, FastAPI 复用同一套 JWT 完成校验。

### 1.2 认证机制

- 登录成功后返回 JWT token, 前端保存在 `localStorage`。
- 后续请求统一在请求头携带:

```http
Authorization: Bearer {token}
```

- token 通过 `Authorization` 头传递, 后端自动剥离 `Bearer ` 前缀; 有效期默认 **300 分钟**。
- 退出登录时 token 被加入黑名单, 立即失效。
- Spring Boot 认证失败返回 HTTP **401** + `{code:401, msg:"登录已过期, 请重新登录"}`;
  FastAPI 认证失败返回 HTTP **401** + `{code:401, msg:"登录已过期, 请重新登录"}`。

### 1.3 Spring Boot 统一响应格式

**普通响应(AjaxResult)**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

- `code=200` 成功, `code=500` 失败(业务异常由全局异常处理器转换, HTTP 状态码仍为 200)。
- `data` 字段仅在存在数据时出现; 特殊接口会追加顶层字段(如登录的 `token`、头像上传的 `imgUrl`)。

**分页响应(TableDataInfo)**

```json
{
  "total": 100,
  "rows": [],
  "code": 200,
  "msg": "查询列表成功"
}
```

- 分页参数统一为查询串 `pageNum`(默认 1)、`pageSize`(默认 10)。

### 1.4 FastAPI 统一响应格式

**普通响应**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

**异常响应**

| 场景 | HTTP 状态码 | 响应体 |
| --- | --- | --- |
| 未登录 / token 过期 / token 无效 | 401 | `{"code":401,"msg":"登录已过期, 请重新登录"}` |
| 业务异常(空问题、检索失败、模型未配置等) | 500 | `{"code":500,"msg":"具体原因"}` |
| 请求参数校验失败 | 500 | `{"code":500,"msg":"参数错误: 字段名 不能为空"}` |
| 未捕获异常 | 500 | `{"code":500,"msg":"异常信息"}` |

### 1.5 公开接口清单

| 服务 | 路径 | 说明 |
| --- | --- | --- |
| Spring Boot | `GET /` | 启动探活 |
| Spring Boot | `POST /login` | 登录 |
| Spring Boot | `POST /register` | 注册 |
| Spring Boot | `/profile/**` | 上传文件静态访问 |
| Spring Boot | `/docs`、`/swagger-ui/**`、`/v3/api-docs/**` | Swagger 文档 |
| FastAPI | `GET /` | 启动探活 |

其余接口均需登录。FastAPI 的 Swagger 文档位于 `http://localhost:8000/docs`(由 `.env` 的 `DOCS_ENABLED` 控制开关)。

---

## 二、Spring Boot 业务后端接口

### 2.1 认证与账号

#### 2.1.1 登录

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /login` |
| 鉴权 | 否 |
| 说明 | 校验用户名密码, 返回 JWT token |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userName | string | 是 | 用户名 |
| password | string | 是 | 密码(明文比对) |

```json
{
  "userName": "admin",
  "password": "123456"
}
```

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "token": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**失败示例**

```json
{ "code": 500, "msg": "用户名或密码为空" }
```

可能出现的失败提示: `用户名或密码为空`、`用户名错误`、`密码错误`。

---

#### 2.1.2 注册

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /register` |
| 鉴权 | 否 |
| 说明 | 注册新用户, 默认分配普通用户角色 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userName | string | 是 | 用户名 |
| password | string | 是 | 密码 |

```json
{
  "userName": "zhangsan",
  "password": "123456"
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

失败提示: `用户名不能为空`、`密码不能为空`、`注册失败`。

---

#### 2.1.3 获取当前登录用户信息

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /getInfo` |
| 鉴权 | 是 |
| 说明 | 返回当前登录用户的基本信息 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "userId": 1,
    "userName": "admin",
    "sex": 1,
    "avatar": "/profile/avatar/9f8c1e2d3a4b5c6d7e8f9a0b1c2d3e4f.jpg",
    "password": "123456",
    "createTime": "2026-01-01 10:00:00",
    "roleId": 1,
    "roleName": "admin"
  }
}
```

---

#### 2.1.4 退出登录

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /logout` |
| 鉴权 | 是 |
| 说明 | 将当前 token 加入黑名单, 立即失效 |

**响应**

- HTTP 200, 响应体为空(仅设置状态码)。

---

### 2.2 个人中心

#### 2.2.1 上传头像

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /system/user/profile/avatar` |
| 鉴权 | 是 |
| 说明 | 上传头像并更新当前用户头像地址 |

**请求参数(multipart/form-data)**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 头像图片 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "imgUrl": "/profile/avatar/5f8a3c9d2e1b4a6c8d0e2f4a6b8c0d2e.jpg"
}
```

失败提示: `上传头像失败, 请重新上传`。

---

#### 2.2.2 修改个人信息

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /system/user/profile` |
| 鉴权 | 是 |
| 说明 | 修改当前登录用户的用户名、性别、头像 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userName | string | 是 | 用户名 |
| sex | integer | 否 | 性别 |
| avatar | string | 否 | 头像地址, 传空则不变更 |

```json
{
  "userName": "admin",
  "sex": 1,
  "avatar": "/profile/avatar/xxx.jpg"
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.2.3 修改密码

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /system/user/profile/updatePwd` |
| 鉴权 | 是 |
| 说明 | 校验旧密码后更新当前用户密码 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| oldPassword | string | 是 | 旧密码 |
| newPassword | string | 是 | 新密码 |
| confirmPassword | string | 否 | 确认密码(接口未参与校验) |

```json
{
  "oldPassword": "123456",
  "newPassword": "654321",
  "confirmPassword": "654321"
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

失败提示: `新密码不能与旧密码相同`、`旧密码错误`、`修改密码失败, 请重新填写后提交`。

---

### 2.3 用户管理

#### 2.3.1 分页查询用户列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/user/selectUserList` |
| 鉴权 | 是 |
| 说明 | 分页查询用户, 支持用户名/性别/角色筛选 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| userName | string | 否 | 用户名(模糊) |
| sex | integer | 否 | 性别 |
| roleId | integer | 否 | 角色 ID |

**响应示例**

```json
{
  "total": 2,
  "rows": [
    {
      "userId": 1,
      "userName": "admin",
      "sex": 1,
      "avatar": null,
      "password": "123456",
      "createTime": "2026-01-01 10:00:00",
      "roleId": 1,
      "roleName": "admin"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

#### 2.3.2 根据用户 ID 查询用户

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/user/selectUserByUserId/{userId}` |
| 鉴权 | 是 |
| 说明 | 查询单个用户详情 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| userId | long | 用户 ID |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "userId": 1,
    "userName": "admin",
    "sex": 1,
    "avatar": null,
    "password": "123456",
    "createTime": "2026-01-01 10:00:00",
    "roleId": 1,
    "roleName": "admin"
  }
}
```

---

#### 2.3.3 新增用户

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /system/user/insertUser` |
| 鉴权 | 是 |
| 说明 | 新增用户 |

**请求体(User)**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| userName | string | 是 | 用户名 |
| password | string | 是 | 密码 |
| sex | integer | 否 | 性别 |
| avatar | string | 否 | 头像 |
| roleId | integer | 否 | 角色 ID |

```json
{
  "userName": "lisi",
  "password": "123456",
  "sex": 1,
  "roleId": 2
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.3.4 修改用户

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /system/user/updateUser` |
| 鉴权 | 是 |
| 说明 | 按 userId 更新用户信息 |

**请求体**: 同 2.3.3, 需携带 `userId`。

```json
{
  "userId": 2,
  "userName": "lisi",
  "password": "123456",
  "sex": 1,
  "roleId": 2
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.3.5 删除用户

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /system/user/deleteUserByUserIds/{userIds}` |
| 鉴权 | 是 |
| 说明 | 批量删除用户 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| userIds | long[] | 用户 ID 数组, 逗号分隔 |

请求示例: `DELETE /system/user/deleteUserByUserIds/3,4`

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

### 2.4 角色管理

#### 2.4.1 查询全部角色

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/role/selectAllRole` |
| 鉴权 | 是 |
| 说明 | 不分页, 供下拉选择使用 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    { "roleId": 1, "roleName": "admin", "roleSort": 1, "remark": "超级管理员", "createTime": "2026-01-01 10:00:00" },
    { "roleId": 2, "roleName": "user", "roleSort": 2, "remark": "普通用户", "createTime": "2026-01-01 10:00:00" }
  ]
}
```

---

#### 2.4.2 分页查询角色列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/role/selectRoleList` |
| 鉴权 | 是 |
| 说明 | 分页查询角色 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| roleName | string | 否 | 角色名称(模糊) |

**响应**: `TableDataInfo`, `rows` 为角色数组。

---

#### 2.4.3 根据角色 ID 查询角色

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/role/selectRoleByRoleId/{roleId}` |
| 鉴权 | 是 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "roleId": 1,
    "roleName": "admin",
    "roleSort": 1,
    "remark": "超级管理员",
    "createTime": "2026-01-01 10:00:00",
    "menuIds": null
  }
}
```

---

#### 2.4.4 新增角色

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /system/role/insertRole` |
| 鉴权 | 是 |
| 说明 | 新增角色并绑定菜单(单事务) |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| roleName | string | 是 | 角色名称 |
| roleSort | integer | 否 | 显示顺序 |
| remark | string | 否 | 备注 |
| menuIds | long[] | 否 | 绑定的菜单 ID 数组 |

```json
{
  "roleName": "客服主管",
  "roleSort": 3,
  "remark": "知识库管理",
  "menuIds": [1, 2, 3]
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.4.5 修改角色

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /system/role/updateRole` |
| 鉴权 | 是 |
| 说明 | 更新角色并重建菜单绑定(单事务) |

**请求体**: 同 2.4.4, 需携带 `roleId`。

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.4.6 删除角色

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /system/role/deleteRoleByRoleIds/{roleIds}` |
| 鉴权 | 是 |
| 说明 | 批量删除角色; 角色 1(admin)、2(user) 为核心角色禁止删除 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| roleIds | long[] | 角色 ID 数组, 逗号分隔 |

失败提示: `超级管理员和普通用户是系统的核心角色, 不允许删除`。

---

### 2.5 菜单管理

#### 2.5.1 查询菜单列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/menu/selectMenuList` |
| 鉴权 | 是 |
| 说明 | 按当前用户权限返回菜单(树形结构在 `children` 中) |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| menuName | string | 否 | 菜单名称(模糊) |
| menuType | string | 否 | 菜单类型: M 目录 / C 菜单 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "menuId": 1,
      "menuName": "系统管理",
      "parentId": 0,
      "menuSort": 1,
      "path": "system",
      "component": null,
      "menuType": "M",
      "icon": "system",
      "createTime": "2026-01-01 10:00:00",
      "children": [],
      "userId": null
    }
  ]
}
```

---

#### 2.5.2 新增菜单

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /system/menu/insertMenu` |
| 鉴权 | 是 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| menuName | string | 是 | 菜单名称 |
| parentId | long | 是 | 父菜单 ID, 顶级为 0 |
| menuSort | integer | 否 | 排序 |
| path | string | 否 | 路由地址 |
| component | string | 否 | 组件路径 |
| menuType | string | 是 | M 目录 / C 菜单 |
| icon | string | 否 | 图标 |

```json
{
  "menuName": "会话管理",
  "parentId": 0,
  "menuSort": 2,
  "path": "chat",
  "component": "chat/index",
  "menuType": "C",
  "icon": "message"
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.5.3 根据菜单 ID 查询菜单

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/menu/selectMenuByMenuId/{menuId}` |
| 鉴权 | 是 |

**响应**: `data` 为菜单对象(字段同 2.5.1)。

---

#### 2.5.4 修改菜单

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /system/menu/updateMenu` |
| 鉴权 | 是 |
| 说明 | 上级菜单不能选择自己 |

**请求体**: 同 2.5.2, 需携带 `menuId`。

失败提示: `上级菜单不能选择自己`。

---

#### 2.5.5 删除菜单

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /system/menu/deleteMenuByMenuId/{menuId}` |
| 鉴权 | 是 |

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.5.6 查询角色菜单树(用于角色授权)

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/menu/selectRoleMenuTree/{roleId}` |
| 鉴权 | 是 |
| 说明 | 返回角色已勾选的菜单 ID 与完整菜单下拉树 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "checkedKeys": [1, 2, 3],
  "menus": [
    {
      "id": 1,
      "label": "系统管理",
      "children": [
        { "id": 2, "label": "用户管理" }
      ]
    }
  ]
}
```

---

#### 2.5.7 查询菜单下拉树

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/menu/selectRoleMenusTree` |
| 鉴权 | 是 |
| 说明 | 供新增/编辑菜单时选择上级菜单 |

**响应**: `data` 为 `TreeSelect` 数组, 节点结构 `{id, label, children?}`。

---

#### 2.5.8 获取当前用户动态路由

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /system/menu/getRouters` |
| 鉴权 | 是 |
| 说明 | 管理端据此动态生成左侧菜单与路由 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "name": "System",
      "path": "/system",
      "component": "Layout",
      "alwaysShow": true,
      "meta": { "title": "系统管理", "icon": "system", "path": "/system" },
      "children": [
        {
          "name": "User",
          "path": "user",
          "component": "system/user/index",
          "meta": { "title": "用户管理", "icon": "user", "path": "/system/user" }
        }
      ]
    }
  ]
}
```

---

### 2.6 文件上传

#### 2.6.1 通用文件上传

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /file/upload` |
| 鉴权 | 是 |
| 说明 | 上传文件到服务器, 返回可访问 URL |

**请求参数(multipart/form-data)**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 上传文件 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "url": "/profile/upload/550e8400e29b41d4a716446655440000_avatar.jpg",
    "fileName": "/profile/upload/550e8400e29b41d4a716446655440000_avatar.jpg",
    "newFileName": "550e8400e29b41d4a716446655440000_avatar.jpg",
    "originalFilename": "avatar.jpg"
  }
}
```

失败示例: `{ "code": 500, "msg": "文件上传失败: 具体原因" }`

> 上传文件通过 `/profile/**` 静态路径访问, 实际存储目录由 `fast.profile`(`./file`)决定。

---

### 2.7 客户会话

#### 2.7.1 分页查询当前客户会话列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /chat/session/selectSessionList` |
| 鉴权 | 是 |
| 说明 | 只返回当前登录客户自己的会话, 按更新时间降序 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| sessionTitle | string | 否 | 会话标题(模糊); 客户 ID 由后端从登录信息取, 前端无需传 |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "sessionId": 12,
      "userId": 2,
      "sessionTitle": "我的订单什么时候发货",
      "sessionStatus": 0,
      "messageCount": 4,
      "lastMessageTime": "2026-11-21 15:20:10",
      "endTime": null,
      "createTime": "2026-11-21 15:10:00",
      "updateTime": "2026-11-21 15:20:10"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

会话状态 `sessionStatus`: `0` 进行中, `1` 已结束。

---

#### 2.7.2 根据会话 ID 查询会话

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /chat/session/selectSessionBySessionId/{sessionId}` |
| 鉴权 | 是 |
| 说明 | 校验会话归属当前登录客户 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| sessionId | long | 会话 ID |

**响应**: `data` 为会话对象(字段同 2.7.1)。失败提示: `会话不存在`。

---

#### 2.7.3 新建会话

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /chat/session/insertSession` |
| 鉴权 | 是 |
| 说明 | 复用当前客户已存在的空白进行中会话; 不存在时新建一条, 默认标题 `新的对话` |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "sessionId": 13,
    "userId": 2,
    "sessionTitle": "新的对话",
    "sessionStatus": 0,
    "messageCount": 0,
    "lastMessageTime": null,
    "endTime": null,
    "createTime": "2026-11-21 15:30:00",
    "updateTime": "2026-11-21 15:30:00"
  }
}
```

---

#### 2.7.4 结束会话

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /chat/session/endSession/{sessionId}` |
| 鉴权 | 是 |
| 说明 | 幂等操作, 已结束会话再次调用直接返回成功 |

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

### 2.8 客户会话消息

#### 2.8.1 查询会话全部消息

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /chat/message/selectMessagesBySessionId/{sessionId}` |
| 鉴权 | 是 |
| 说明 | 按消息 ID 升序返回完整历史, 已结束会话同样可回看 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| sessionId | long | 会话 ID |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "messageId": 31,
      "sessionId": 12,
      "userId": 2,
      "role": "user",
      "content": "我的订单什么时候发货?",
      "sources": null,
      "intentCode": null,
      "intentName": null,
      "confidence": null,
      "emotion": null,
      "urgency": null,
      "hit": null,
      "retrievalTotal": null,
      "fallback": null,
      "fallbackReason": null,
      "aiElapsedMs": null,
      "createTime": "2026-11-21 15:10:05"
    },
    {
      "messageId": 32,
      "sessionId": 12,
      "userId": 2,
      "role": "assistant",
      "content": "您好, 订单一般在付款后 48 小时内发出。[1]",
      "sources": "[{\"rank\":1,\"sourceType\":\"faq\",\"sourceId\":3,\"score\":0.87}]",
      "intentCode": "logistics_query",
      "intentName": "物流查询",
      "confidence": 0.92,
      "emotion": "neutral",
      "urgency": "medium",
      "hit": 1,
      "retrievalTotal": 3,
      "fallback": 0,
      "fallbackReason": "",
      "aiElapsedMs": 2530,
      "createTime": "2026-11-21 15:10:08"
    }
  ]
}
```

字段说明:

- `role`: `user` 客户 / `assistant` AI。
- `sources`: JSON 数组字符串(仅 AI 消息), 结构同 3.3.3 检索结果。
- `hit`: `1` 命中知识库 / `0` 未命中。
- `fallback`: `1` 生成降级 / `0` 正常生成。
- 意图字段(`intentCode`~`urgency`)与 `aiElapsedMs` 仅 AI 消息有值。

---

#### 2.8.2 发送消息(同步)

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /chat/message/sendMessage` |
| 鉴权 | 是 |
| 说明 | 落库客户消息 → 调 FastAPI `/ai/chat` → 落库 AI 消息 → 回写会话统计(单事务, 失败整轮回滚) |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| sessionId | long | 是 | 会话 ID |
| content | string | 是 | 客户问题, 后端截断到 500 字 |

```json
{
  "sessionId": 12,
  "content": "我的订单什么时候发货?"
}
```

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "session": {
      "sessionId": 12,
      "userId": 2,
      "sessionTitle": "我的订单什么时候发货?",
      "sessionStatus": 0,
      "messageCount": 2,
      "lastMessageTime": "2026-11-21 15:10:08",
      "endTime": null,
      "createTime": "2026-11-21 15:10:00",
      "updateTime": "2026-11-21 15:10:08"
    },
    "userMessage": { "messageId": 31, "role": "user", "content": "我的订单什么时候发货?" },
    "aiMessage": { "messageId": 32, "role": "assistant", "content": "您好, 订单一般在付款后 48 小时内发出。[1]" }
  }
}
```

**业务规则**

- 空内容提示 `请输入咨询内容`; 已结束会话提示 `该会话已结束，请新建对话`。
- 自动携带最近 10 条历史消息作为上下文, 本轮问题单独传入。
- 首条消息自动以问题前 30 字生成会话标题。
- AI 调用失败时整轮事务回滚(客户消息也不入库)。

---

#### 2.8.3 发送消息(流式 SSE)

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /chat/message/sendMessageStream` |
| 鉴权 | 是 |
| 说明 | 以 SSE 逐条推送 AI 生成过程; 客户消息先落库, AI 消息在收到最终结果后落库 |

**请求体**: 同 2.8.2。

```json
{
  "sessionId": 12,
  "content": "我的订单什么时候发货?"
}
```

**响应**: `Content-Type: text/event-stream;charset=UTF-8`, 每条事件格式为 `data: {json}\n\n`。

事件类型:

| type | 字段 | 说明 |
| --- | --- | --- |
| `user` | `userMessage` | 客户消息落库后立即发出, 前端替换本地临时气泡 |
| `stage` | `stage`、`text` | 阶段进度, `stage` 取值 `understand` / `retrieve` / `generate` |
| `delta` | `text` | 增量文本, 前端累加显示 |
| `done` | `userMessage`、`aiMessage`、`session` | 最终事件(三条记录均已落库) |
| `error` | `msg` | 任一步失败, 前端提示并恢复输入 |

事件示例:

```
data: {"type":"user","userMessage":{"messageId":31,"sessionId":12,"role":"user","content":"我的订单什么时候发货?"}}

data: {"type":"stage","stage":"understand","text":"正在理解问题…"}

data: {"type":"stage","stage":"retrieve","text":"正在检索知识库…"}

data: {"type":"stage","stage":"generate","text":"正在生成回答…"}

data: {"type":"delta","text":"您好, 订单一般"}

data: {"type":"done","userMessage":{...},"aiMessage":{...},"session":{...}}

data: {"type":"error","msg":"请输入咨询内容"}
```

**客户端约定**

- SSE 超时为 **180 秒**, 超时或出错时服务端关闭连接。
- 收到 `done` / `error` 后前端应立即停止读取并断开连接。
- 客户端中途断开时, 服务端静默结束, 已落库的客户消息不回滚、不再写 AI 消息。

---

### 2.9 意图配置

#### 2.9.1 分页查询意图列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /intent/selectIntentList` |
| 鉴权 | 是 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| intentCode | string | 否 | 意图编码(模糊) |
| intentName | string | 否 | 意图名称(模糊) |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "intentId": 1,
      "intentCode": "logistics_query",
      "intentName": "物流查询",
      "description": "用户咨询物流进度、发货时间",
      "exampleQuestions": "[\"我的快递到哪了\",\"什么时候发货\"]",
      "keywords": "物流,快递,发货",
      "createTime": "2026-01-01 10:00:00",
      "updateTime": "2026-01-01 10:00:00"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

> 意图清单同时被 FastAPI 读取, 用于模型识别与关键词降级打分。

---

#### 2.9.2 根据意图 ID 查询意图

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /intent/selectIntentByIntentId/{intentId}` |
| 鉴权 | 是 |

**响应**: `data` 为意图对象(字段同 2.9.1)。

---

#### 2.9.3 新增意图

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /intent/insertIntent` |
| 鉴权 | 是 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| intentCode | string | 是 | 意图编码(英文, 唯一) |
| intentName | string | 是 | 意图名称 |
| description | string | 否 | 意图说明 |
| exampleQuestions | string | 否 | 示例问法 JSON 数组字符串 |
| keywords | string | 否 | 关键词, 逗号分隔 |

```json
{
  "intentCode": "refund_query",
  "intentName": "退款咨询",
  "description": "用户咨询退款流程与到账时间",
  "exampleQuestions": "[\"怎么退款\",\"退款多久到账\"]",
  "keywords": "退款,退货,到账"
}
```

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

---

#### 2.9.4 修改意图

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /intent/updateIntent` |
| 鉴权 | 是 |

**请求体**: 同 2.9.3, 需携带 `intentId`。

---

#### 2.9.5 删除意图

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /intent/deleteIntentByIntentIds/{intentIds}` |
| 鉴权 | 是 |

**路径参数**: `intentIds` 逗号分隔的意图 ID 数组。

请求示例: `DELETE /intent/deleteIntentByIntentIds/5,6`

---

### 2.10 知识分类

#### 2.10.1 分页查询分类列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/category/selectCategoryList` |
| 鉴权 | 是 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| categoryName | string | 否 | 分类名称(模糊) |
| status | integer | 否 | 启停状态: 1 启用 / 0 停用 |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "categoryId": 1,
      "categoryName": "售后服务",
      "description": "退换货、退款相关问题",
      "sortNum": 1,
      "status": 1,
      "createTime": "2026-01-01 10:00:00",
      "updateTime": "2026-01-01 10:00:00"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

#### 2.10.2 查询分类下拉选项

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/category/selectCategoryOptions` |
| 鉴权 | 是 |
| 说明 | 返回全部分类, 供 FAQ/文档筛选与表单下拉使用 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    { "categoryId": 1, "categoryName": "售后服务" },
    { "categoryId": 2, "categoryName": "物流配送" }
  ]
}
```

---

#### 2.10.3 根据分类 ID 查询分类

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/category/selectCategoryByCategoryId/{categoryId}` |
| 鉴权 | 是 |

**响应**: `data` 为分类对象(字段同 2.10.1)。

---

#### 2.10.4 新增分类

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /knowledge/category/insertCategory` |
| 鉴权 | 是 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| categoryName | string | 是 | 分类名称 |
| description | string | 否 | 分类描述 |
| sortNum | integer | 否 | 排序号 |
| status | integer | 否 | 1 启用 / 0 停用 |

```json
{
  "categoryName": "会员权益",
  "description": "积分、优惠券相关问题",
  "sortNum": 3,
  "status": 1
}
```

---

#### 2.10.5 修改分类

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /knowledge/category/updateCategory` |
| 鉴权 | 是 |

**请求体**: 同 2.10.4, 需携带 `categoryId`。

---

#### 2.10.6 修改分类启停状态

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /knowledge/category/changeStatus` |
| 鉴权 | 是 |

**请求体**

```json
{
  "categoryId": 1,
  "status": 0
}
```

---

#### 2.10.7 删除分类

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /knowledge/category/deleteCategoryByCategoryIds/{categoryIds}` |
| 鉴权 | 是 |

**路径参数**: `categoryIds` 逗号分隔的分类 ID 数组。

---

### 2.11 知识文档

#### 2.11.1 分页查询文档列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/document/selectDocumentList` |
| 鉴权 | 是 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| docName | string | 否 | 文档名称(模糊) |
| categoryId | long | 否 | 分类 ID |
| parseStatus | integer | 否 | 解析状态: 0 待解析 / 1 解析中 / 2 解析成功 / 3 解析失败 |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "docId": 1,
      "categoryId": 1,
      "docName": "售后服务与退款政策",
      "fileName": "c1c3cc190a174429aa74f4d71c99e849_售后服务与退款政策.md",
      "fileUrl": "/profile/knowledge/c1c3cc190a174429aa74f4d71c99e849_售后服务与退款政策.md",
      "fileType": "md",
      "fileSize": 4096,
      "parseStatus": 2,
      "chunkCount": 8,
      "errorMsg": "",
      "createTime": "2026-01-01 10:00:00",
      "updateTime": "2026-01-01 10:00:05"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

#### 2.11.2 根据文档 ID 查询文档

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/document/selectDocumentByDocId/{docId}` |
| 鉴权 | 是 |

**响应**: `data` 为文档对象(字段同 2.11.1)。

---

#### 2.11.3 上传文档

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /knowledge/document/uploadDocument` |
| 鉴权 | 是 |
| 说明 | 存盘并建档, 随后同步调用 FastAPI `/ai/knowledge/document/parse` 解析切分并落库 |

**请求参数(multipart/form-data)**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 文档文件, 仅支持 pdf/docx/txt/md, 单文件 ≤ 20MB |
| categoryId | long | 是 | 所属分类 |
| docName | string | 是 | 文档名称(为空时取文件名) |

**响应示例**

```json
{ "code": 200, "msg": "操作成功" }
```

**业务规则**

- 分类不存在提示 `所选分类不存在`。
- 不支持格式提示 `不支持的文件格式，仅支持 pdf、docx、txt、md`。
- 超限提示 `文件大小不能超过20MB`。
- 解析失败不抛接口异常: 文档记录 `parseStatus=3` 并写入 `errorMsg`, 上传仍返回成功。
- 前端超时建议 ≥ 60 秒(同步解析)。

---

#### 2.11.4 重新解析文档

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /knowledge/document/reparseDocument/{docId}` |
| 鉴权 | 是 |
| 说明 | 读取已存磁盘文件重新解析切分, 先删旧块再写新块 |

**路径参数**

| 参数 | 类型 | 说明 |
| --- | --- | --- |
| docId | long | 文档 ID |

**响应示例**

```json
{ "code": 200, "msg": "重新解析成功" }
```

失败示例: `{ "code": 500, "msg": "重新解析失败: 具体原因" }`

---

#### 2.11.5 分页查询文档切分块

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/document/selectChunkList` |
| 鉴权 | 是 |
| 说明 | 按块序号升序返回指定文档的切分块 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| docId | long | 是 | 文档 ID |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |

**响应示例**

```json
{
  "total": 8,
  "rows": [
    {
      "chunkId": 1,
      "docId": 1,
      "categoryId": 1,
      "chunkIndex": 1,
      "content": "一、退货政策 …",
      "charCount": 486,
      "createTime": "2026-01-01 10:00:05",
      "updateTime": "2026-01-01 10:00:05"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

#### 2.11.6 根据切分块 ID 查询切分块

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/document/selectChunkByChunkId/{chunkId}` |
| 鉴权 | 是 |

**响应**: `data` 为切分块对象(字段同 2.11.5)。

---

#### 2.11.7 修改切分块内容

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /knowledge/document/updateChunk` |
| 鉴权 | 是 |
| 说明 | 修改块内容并重算字符数 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| chunkId | long | 是 | 切分块 ID |
| content | string | 是 | 新的块内容 |

```json
{
  "chunkId": 1,
  "content": "一、退货政策(修订) …"
}
```

---

#### 2.11.8 删除切分块

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /knowledge/document/deleteChunkByChunkIds/{chunkIds}` |
| 鉴权 | 是 |
| 说明 | 批量删除切分块, 并重算所属文档的切分块数 |

**路径参数**: `chunkIds` 逗号分隔的切分块 ID 数组。

---

#### 2.11.9 删除文档

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /knowledge/document/deleteDocumentByDocIds/{docIds}` |
| 鉴权 | 是 |
| 说明 | 批量删除文档, 同时清理切分块与磁盘文件 |

**路径参数**: `docIds` 逗号分隔的文档 ID 数组。

---

### 2.12 知识 FAQ

#### 2.12.1 分页查询 FAQ 列表

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/faq/selectFaqList` |
| 鉴权 | 是 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| question | string | 否 | 问题(模糊) |
| categoryId | long | 否 | 分类 ID |
| keywords | string | 否 | 关键词(模糊) |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "faqId": 1,
      "categoryId": 1,
      "question": "如何申请退款?",
      "answer": "在订单详情页点击申请退款, 售后会在 24 小时内审核。",
      "similarQuestions": "[\"怎么退款\",\"退款流程\"]",
      "keywords": "退款,申请",
      "createTime": "2026-01-01 10:00:00",
      "updateTime": "2026-01-01 10:00:00"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

#### 2.12.2 根据 FAQ ID 查询 FAQ

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/faq/selectFaqByFaqId/{faqId}` |
| 鉴权 | 是 |

**响应**: `data` 为 FAQ 对象(字段同 2.12.1)。

---

#### 2.12.3 新增 FAQ

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /knowledge/faq/insertFaq` |
| 鉴权 | 是 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| categoryId | long | 是 | 分类 ID |
| question | string | 是 | 标准问题 |
| answer | string | 是 | 标准答案 |
| similarQuestions | string | 否 | 相似问法 JSON 数组字符串(参与向量索引) |
| keywords | string | 否 | 关键词, 逗号分隔(参与向量索引) |

```json
{
  "categoryId": 1,
  "question": "如何申请退款?",
  "answer": "在订单详情页点击申请退款, 售后会在 24 小时内审核。",
  "similarQuestions": "[\"怎么退款\",\"退款流程\"]",
  "keywords": "退款,申请"
}
```

---

#### 2.12.4 修改 FAQ

| 项目 | 内容 |
| --- | --- |
| 接口 | `PUT /knowledge/faq/updateFaq` |
| 鉴权 | 是 |

**请求体**: 同 2.12.3, 需携带 `faqId`。

---

#### 2.12.5 删除 FAQ

| 项目 | 内容 |
| --- | --- |
| 接口 | `DELETE /knowledge/faq/deleteFaqByFaqIds/{faqIds}` |
| 鉴权 | 是 |

**路径参数**: `faqIds` 逗号分隔的 FAQ ID 数组。

---

### 2.13 知识同步

#### 2.13.1 查询知识同步状态

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/sync/selectSyncStatus` |
| 鉴权 | 是 |
| 说明 | MySQL 语料指纹与 FastAPI 索引指纹比对; AI 服务不可达时降级返回 `aiAvailable=false`, 不抛异常 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "syncStatus": 1,
    "statusName": "已同步",
    "aiAvailable": true,
    "itemCount": 42,
    "faqCount": 10,
    "chunkCount": 32,
    "lastSyncTime": "2026-11-21 14:00:00",
    "lastElapsedMs": 23500,
    "lastOperator": "admin",
    "lastErrorMsg": ""
  }
}
```

| 字段 | 说明 |
| --- | --- |
| syncStatus | 0 待同步 / 1 已同步 / 2 失败 |
| statusName | 三态中文名称 |
| aiAvailable | AI 服务是否可用 |
| itemCount | 索引内向量条数 |
| faqCount / chunkCount | MySQL 侧 FAQ 条数 / 已解析文档块数 |
| lastSyncTime | 上次同步时间(无记录为空串) |
| lastElapsedMs | 上次同步耗时(毫秒) |
| lastOperator | 上次操作人 |
| lastErrorMsg | 上次失败原因 |

---

#### 2.13.2 手动重建知识索引

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /knowledge/sync/rebuildIndex` |
| 鉴权 | 是 |
| 说明 | 调用 FastAPI `/ai/knowledge/sync/rebuild` 全量重新向量化, 并把结果写入同步记录; 失败也先写失败记录再抛错 |

**响应示例(正常)**

```json
{
  "code": 200,
  "msg": "索引重建成功",
  "data": {
    "rebuilt": true,
    "itemCount": 42,
    "faqCount": 10,
    "chunkCount": 32,
    "elapsedMs": 23500
  }
}
```

**响应示例(空库)**

```json
{
  "code": 200,
  "msg": "知识库暂无可同步内容",
  "data": { "rebuilt": true, "itemCount": 0, "faqCount": 0, "chunkCount": 0, "elapsedMs": 12 }
}
```

**失败示例**

```json
{ "code": 500, "msg": "无法连接 AI 问答服务，请确认 FastAPI 已启动" }
```

> 重建耗时较长(全量向量化), 前端超时建议 ≥ 200 秒。

---

#### 2.13.3 分页查询同步历史

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /knowledge/sync/selectSyncList` |
| 鉴权 | 是 |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNum | integer | 否 | 页码, 默认 1 |
| pageSize | integer | 否 | 每页条数, 默认 10 |
| syncStatus | integer | 否 | 同步结果: 1 已同步 / 2 失败; 不传查全部 |

**响应示例**

```json
{
  "total": 1,
  "rows": [
    {
      "syncId": 5,
      "syncStatus": 1,
      "itemCount": 42,
      "faqCount": 10,
      "chunkCount": 32,
      "elapsedMs": 23500,
      "errorMsg": "",
      "operator": "admin",
      "createTime": "2026-11-21 14:00:00"
    }
  ],
  "code": 200,
  "msg": "查询列表成功"
}
```

---

### 2.14 统计看板

#### 2.14.1 查询管理端首页看板数据

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /statistics/getDashboardData` |
| 鉴权 | 是 |
| 说明 | 返回会话统计、AI 解决率、近 7 日趋势、意图分布与知识库概览 |

**响应示例**

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "sessionTotal": 128,
    "todaySessionCount": 6,
    "aiMessageCount": 512,
    "resolveRate": 0.86,
    "fallbackRate": 0.14,
    "trend": [
      { "date": "2026-11-15", "sessionCount": 12, "messageCount": 48 },
      { "date": "2026-11-16", "sessionCount": 9, "messageCount": 36 }
    ],
    "intentDistribution": [
      { "name": "物流查询", "value": 120 },
      { "name": "退款咨询", "value": 64 }
    ],
    "knowledge": {
      "docCount": 4,
      "faqCount": 10,
      "chunkCount": 32,
      "abnormalCount": 1
    }
  }
}
```

| 字段 | 说明 |
| --- | --- |
| sessionTotal | 会话总数 |
| todaySessionCount | 今日新增会话数 |
| aiMessageCount | AI 回复消息数 |
| resolveRate | AI 解决率(命中消息数 / AI 回复消息数, 0~1) |
| fallbackRate | 兜底率(降级消息数 / AI 回复消息数, 0~1) |
| trend | 近 7 日趋势 |
| intentDistribution | 意图分布 |
| knowledge | 知识库概览: 文档数 / FAQ 数 / 切分块数 / 异常数 |

---

## 三、FastAPI AI 服务接口

> 基础地址: `http://localhost:8000`。除 `GET /` 外均需登录, 使用与 Spring Boot 同一套 JWT(请求头 `Authorization: Bearer {token}`)。

### 3.1 服务探活

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /` |
| 鉴权 | 否 |

**响应示例**

```json
{ "code": 200, "msg": "恭喜你, 成功启动了FastAPI后端~" }
```

---

### 3.2 意图识别

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/intent/recognize` |
| 鉴权 | 是 |
| 说明 | 模型结构化识别优先, 模型不可用时自动关键词降级(仍返回 200) |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| question | string | 是 | 客户问题 |
| history | array | 否 | 多轮上下文, 每条只取 `role` / `content`; 单条截断 500 字, 只保留最近 10 条 |
| threshold | number | 否 | 置信度阈值, 缺省取配置 `INTENT_CONFIDENCE_THRESHOLD`(默认 0.5), 低于阈值判定为 `unknown` |

```json
{
  "question": "我的快递三天了还没到",
  "history": [
    { "role": "user", "content": "订单 20261121001 发货了吗" },
    { "role": "assistant", "content": "您的订单已发货, 物流单号 SF123456。" }
  ],
  "threshold": 0.5
}
```

**响应示例**

```json
{
  "code": 200,
  "msg": "识别成功",
  "data": {
    "intentCode": "logistics_query",
    "intentName": "物流查询",
    "confidence": 0.92,
    "emotion": "negative",
    "urgency": "medium",
    "reason": "用户询问快递进度并表达等待焦虑",
    "fallback": false,
    "elapsedMs": 860
  }
}
```

| 字段 | 说明 |
| --- | --- |
| intentCode | 意图编码; `unknown` 表示未识别 |
| intentName | 意图名称(展示用) |
| confidence | 置信度 0~1 |
| emotion | 情绪: `positive` / `neutral` / `negative` |
| urgency | 紧急度: `high` / `medium` / `low` |
| reason | 判断依据或降级说明, 最多 200 字 |
| fallback | 是否走了关键词降级 |
| elapsedMs | 识别耗时(含降级打分) |

**失败示例**

```json
{ "code": 500, "msg": "识别问题不能为空" }
```

---

### 3.3 知识检索

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/knowledge/search` |
| 鉴权 | 是 |
| 说明 | 索引就绪检查(必要时自动重建) → 问题向量化 → Chroma 召回 → 阈值过滤与 FAQ 聚合 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| question | string | 是 | 检索问题 |
| topK | integer | 否 | 返回条数, 缺省取配置 `RETRIEVAL_TOP_K`(默认 5), 有效范围 1~50 |
| scoreThreshold | number | 否 | 相似度阈值, 缺省取配置 `RETRIEVAL_SCORE_THRESHOLD`(默认 0.35), 裁剪到 0~1 |
| sourceType | string | 否 | 来源过滤: `faq` / `chunk`; 不传或空串表示全部 |

```json
{
  "question": "退款多久到账",
  "topK": 5,
  "scoreThreshold": 0.35,
  "sourceType": "faq"
}
```

**响应示例**

```json
{
  "code": 200,
  "msg": "检索成功",
  "data": {
    "question": "退款多久到账",
    "elapsedMs": 320,
    "total": 2,
    "results": [
      {
        "rank": 1,
        "sourceType": "faq",
        "sourceId": 3,
        "score": 0.87,
        "question": "退款多久到账?",
        "answer": "审核通过后 1-3 个工作日原路退回。",
        "content": "审核通过后 1-3 个工作日原路退回。",
        "categoryName": "售后服务",
        "docName": null,
        "chunkIndex": null,
        "matchedText": "退款多久到账"
      },
      {
        "rank": 2,
        "sourceType": "chunk",
        "sourceId": 18,
        "score": 0.61,
        "question": null,
        "answer": null,
        "content": "二、退款时效: 审核通过后 1-3 个工作日原路退回 …",
        "categoryName": "售后服务",
        "docName": "售后服务与退款政策",
        "chunkIndex": 3,
        "matchedText": "二、退款时效: 审核通过后 1-3 个工作日原路退回 …"
      }
    ]
  }
}
```

| 字段 | 说明 |
| --- | --- |
| rank | 结果序号(从 1 递增, 与答案中的 `[编号]` 对应) |
| sourceType | 来源类型: `faq` / `chunk` |
| sourceId | FAQ 主键或切分块主键 |
| score | 相似度 0~1(1 - cosine 距离) |
| question / answer | FAQ 字段(文档块为 null) |
| content | 知识正文(FAQ 为标准答案, 文档块为块内容) |
| docName / chunkIndex | 文档块字段(FAQ 为 null) |
| matchedText | 实际命中的文本(FAQ 为命中的问法/关键词) |

未命中时 `total=0`, `results=[]`。

**失败示例**

```json
{ "code": 500, "msg": "检索问题不能为空" }
{ "code": 500, "msg": "来源类型仅支持 faq 或 chunk" }
```

---

### 3.4 文档解析切分

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/knowledge/document/parse` |
| 鉴权 | 是 |
| 说明 | 解析上传文档并切分, 返回块列表供 Java 落库; 纯内存处理, 不写库 |

**请求参数(multipart/form-data)**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| file | file | 是 | 文档文件(pdf/docx/txt/md) |
| docName | string | 是 | 文档名称(回退文件名/错误提示) |
| fileType | string | 是 | 文件扩展名(pdf/docx/txt/md, 可带点); 为空时按文件名后缀兜底 |

**响应示例**

```json
{
  "code": 200,
  "msg": "文档解析切分成功",
  "data": {
    "chunkCount": 8,
    "chunks": [
      { "chunkIndex": 1, "content": "一、退货政策 …", "charCount": 486 },
      { "chunkIndex": 2, "content": "… 二、退款时效 …", "charCount": 498 }
    ],
    "parseTimeMs": 120
  }
}
```

| 字段 | 说明 |
| --- | --- |
| chunkCount | 切分块总数 |
| chunks[].chunkIndex | 块序号(从 1 开始) |
| chunks[].content | 块内容 |
| chunks[].charCount | 块字符数 |
| parseTimeMs | 解析 + 切分总耗时(毫秒) |

切分规则: 段落聚合(目标 `CHUNK_SIZE=500` 字) → 句末标点切句 → 硬切兜底, 相邻块重叠 `CHUNK_OVERLAP=50` 字。

**失败示例**

```json
{ "code": 500, "msg": "上传文件为空" }
{ "code": 500, "msg": "文档未能产出切分块" }
```

---

### 3.5 查询索引状态

| 项目 | 内容 |
| --- | --- |
| 接口 | `GET /ai/knowledge/sync/status` |
| 鉴权 | 是 |
| 说明 | 只读查询本地向量索引状态, 不触发构建 |

**响应示例**

```json
{
  "code": 200,
  "msg": "查询索引状态成功",
  "data": {
    "built": true,
    "itemCount": 42,
    "fingerprint": {
      "faqCount": 10,
      "faqMaxUpdateTime": "2026-11-20 18:00:00",
      "chunkCount": 32,
      "chunkMaxUpdateTime": "2026-11-20 18:10:00",
      "maxChunkId": 32
    }
  }
}
```

| 字段 | 说明 |
| --- | --- |
| built | 索引是否已构建(空库构建成功同样为 true) |
| itemCount | 索引内向量条数 |
| fingerprint | 上次构建成功落库的语料指纹; 构建中途失败时为空对象 |

---

### 3.6 强制重建索引

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/knowledge/sync/rebuild` |
| 鉴权 | 是 |
| 说明 | 跳过指纹比对, 全量重新向量化并写入 Chroma; 空库不抛错, 返回 `itemCount=0` |

**响应示例**

```json
{
  "code": 200,
  "msg": "索引重建完成",
  "data": {
    "rebuilt": true,
    "itemCount": 42,
    "faqCount": 10,
    "chunkCount": 32,
    "elapsedMs": 23500
  }
}
```

| 字段 | 说明 |
| --- | --- |
| rebuilt | 本次是否执行整体重建(force 模式恒为 true) |
| itemCount | 写入索引的候选总数(FAQ 展开候选 + 已解析文档块) |
| faqCount | FAQ 条数(未展开候选) |
| chunkCount | 已解析文档块数 |
| elapsedMs | 重建总耗时(毫秒) |

**失败示例**

```json
{ "code": 500, "msg": "向量服务不可用: ..." }
```

---

### 3.7 多轮知识库问答(同步)

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/chat` |
| 鉴权 | 是 |
| 说明 | 历史清洗 → 追问判定与改写 → 意图识别 → 知识召回 → RAG 生成 → 来源归一化; 只读, 不写库 |

**请求体**

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| question | string | 是 | 客户问题, 超长截断到 500 字 |
| history | array | 否 | 多轮上下文, 每条只取 `role` / `content`; 单条截断 500 字, 最近 10 条 |
| topK | integer | 否 | 召回条数, 缺省取配置, 裁剪到 1~50 |
| scoreThreshold | number | 否 | 相似度阈值, 缺省取配置, 裁剪到 0~1 |

```json
{
  "question": "那退款呢",
  "history": [
    { "role": "user", "content": "我买的东西坏了" },
    { "role": "assistant", "content": "很抱歉, 您可以在订单页申请售后。" }
  ],
  "topK": 5,
  "scoreThreshold": 0.35
}
```

**响应示例**

```json
{
  "code": 200,
  "msg": "问答成功",
  "data": {
    "answer": "退款审核通过后 1-3 个工作日原路退回。[1]",
    "hit": true,
    "sources": [
      {
        "rank": 1,
        "sourceType": "faq",
        "sourceId": 3,
        "score": 0.88,
        "question": "退款多久到账?",
        "answer": "审核通过后 1-3 个工作日原路退回。",
        "content": "审核通过后 1-3 个工作日原路退回。",
        "categoryName": "售后服务",
        "docName": null,
        "chunkIndex": null,
        "matchedText": "退款多久到账"
      }
    ],
    "intent": {
      "intentCode": "refund_query",
      "intentName": "退款咨询",
      "confidence": 0.9,
      "emotion": "neutral",
      "urgency": "medium",
      "reason": "用户在上文售后语境下追问退款",
      "fallback": false
    },
    "retrievalTotal": 2,
    "fallback": false,
    "fallbackReason": "",
    "elapsedMs": 2860,
    "contextApplied": true,
    "rewrittenQuestion": "商品损坏如何申请退款, 退款多久到账",
    "contextFallback": false,
    "contextReason": "结合上文补齐退款对象"
  }
}
```

| 字段 | 说明 |
| --- | --- |
| answer | 命中时为模型生成或抽取式降级答案; 未命中为固定兜底话术 |
| hit | 是否命中知识库; `false` 时前端展示兜底话术与建单入口 |
| sources | 被引用的来源, `rank` 与答案中的 `[编号]` 一一对应; 未命中为空数组 |
| intent | 意图元数据(7 字段, 与 3.2 返回一致, 不含 elapsedMs) |
| retrievalTotal | 召回条数(未命中为 0) |
| fallback | 生成降级标记: 模型不可用时为 true |
| fallbackReason | 降级原因, 最多 200 字 |
| elapsedMs | 全流程耗时(追问改写 + 意图识别 + 召回 + 生成) |
| contextApplied | 是否结合历史改写问题 |
| rewrittenQuestion | 改写后的问题, 未改写为空串 |
| contextFallback | 改写降级标记: 改写模型不可用时为 true |
| contextReason | 改写说明或降级原因, 最多 200 字 |

**失败示例**

```json
{ "code": 500, "msg": "问答问题不能为空" }
```

---

### 3.8 多轮知识库问答(流式 SSE)

| 项目 | 内容 |
| --- | --- |
| 接口 | `POST /ai/chat/stream` |
| 鉴权 | 是 |
| 说明 | 请求体同 3.7; 事件以 `data: {json}\n\n` 逐条下发 |

**请求体**: 同 3.7。

**响应头**

```http
Content-Type: text/event-stream
Cache-Control: no-cache
X-Accel-Buffering: no
```

**事件类型**

| type | 字段 | 说明 |
| --- | --- | --- |
| `stage` | `stage`、`text` | 阶段进度, `stage` 取值 `understand` / `retrieve` / `generate` |
| `delta` | `text` | 增量文本片段 |
| `done` | 同 3.7 的 `data` 字段 | 最终结果(`answer`、`hit`、`sources`、`intent` 等) |
| `error` | `msg` | 流内异常; 用于避免前端连接悬挂 |

**事件示例**

```
data: {"type":"stage","stage":"understand","text":"正在理解问题…"}

data: {"type":"stage","stage":"retrieve","text":"正在检索知识库…"}

data: {"type":"stage","stage":"generate","text":"正在生成回答…"}

data: {"type":"delta","text":"退款审核通过后"}

data: {"type":"done","answer":"退款审核通过后 1-3 个工作日原路退回。[1]","hit":true,"sources":[...],"intent":{...},"retrievalTotal":2,"fallback":false,"fallbackReason":"","elapsedMs":2860,"contextApplied":false,"rewrittenQuestion":"","contextFallback":false,"contextReason":""}
```

**边界说明**

- 未命中时只出现 `stage(understand) → stage(retrieve) → done`, 不出现 `generate` 与 `delta`。
- 生成阶段模型故障时: 尚未发出任何增量则用 top1 原文作答(`fallback=true`); 已发出部分增量则保留已生成文本。
- 空问题在响应头发出前校验, 直接返回 HTTP 500 `{code:500,msg:"问答问题不能为空"}`。

---

## 四、数据模型与业务约定

### 4.1 枚举值

| 名称 | 取值 | 说明 |
| --- | --- | --- |
| 会话状态 `sessionStatus` | 0 / 1 | 0 进行中, 1 已结束 |
| 消息角色 `role` | user / assistant | user 客户, assistant AI |
| 命中标记 `hit` | 0 / 1 | 1 命中知识库 |
| 降级标记 `fallback` | 0 / 1 | 1 生成降级 |
| 文档解析状态 `parseStatus` | 0 / 1 / 2 / 3 | 0 待解析, 1 解析中, 2 解析成功, 3 解析失败 |
| 分类状态 `status` | 1 / 0 | 1 启用, 0 停用 |
| 同步结果 `syncStatus` | 0 / 1 / 2 | 0 待同步, 1 已同步, 2 失败(落库只出现 1/2) |
| 来源类型 `sourceType` | faq / chunk | FAQ 与文档切分块 |
| 情绪 `emotion` | positive / neutral / negative | 意图识别结果 |
| 紧急度 `urgency` | high / medium / low | 意图识别结果 |
| 菜单类型 `menuType` | M / C | M 目录, C 菜单 |
| 角色 ID | 1 / 2 | 1 admin(超级管理员), 2 user(普通用户), 均禁止删除 |

### 4.2 核心对象字段

**User(用户)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| userId | long | 用户 ID |
| userName | string | 用户名 |
| sex | integer | 性别 |
| avatar | string | 头像 URL |
| password | string | 密码(明文) |
| createTime | string | 创建时间 `yyyy-MM-dd HH:mm:ss` |
| roleId | long | 角色 ID |
| roleName | string | 角色名称(关联查询, 非表字段) |

**Role(角色)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| roleId | long | 角色 ID |
| roleName | string | 角色名称 |
| roleSort | integer | 显示顺序 |
| remark | string | 备注 |
| createTime | string | 创建时间 |
| menuIds | long[] | 菜单 ID 数组(非表字段, 用于授权) |

**Menu(菜单)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| menuId | long | 菜单 ID |
| menuName | string | 菜单名称 |
| parentId | long | 父菜单 ID(顶级为 0) |
| menuSort | integer | 排序 |
| path | string | 路由地址 |
| component | string | 组件路径 |
| menuType | string | M 目录 / C 菜单 |
| icon | string | 图标 |
| children | Menu[] | 子菜单(非表字段) |

**ChatSession(会话)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| sessionId | long | 会话 ID |
| userId | long | 客户 ID |
| sessionTitle | string | 会话标题(首条消息前 30 字) |
| sessionStatus | integer | 0 进行中 / 1 已结束 |
| messageCount | integer | 消息条数(一问一答 +2) |
| lastMessageTime | string | 最后消息时间 |
| endTime | string | 结束时间 |
| createTime / updateTime | string | 创建 / 更新时间 |

**ChatMessage(消息)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| messageId | long | 消息 ID |
| sessionId | long | 会话 ID |
| userId | long | 客户 ID |
| role | string | user / assistant |
| content | string | 消息内容 |
| sources | string | 来源引用 JSON 数组字符串(仅 AI 消息) |
| intentCode / intentName | string | 意图编码 / 名称(仅 AI 消息) |
| confidence | number | 意图置信度 |
| emotion / urgency | string | 情绪 / 紧急度 |
| hit | integer | 是否命中 |
| retrievalTotal | integer | 召回条数 |
| fallback | integer | 是否生成降级 |
| fallbackReason | string | 降级原因(≤200 字) |
| aiElapsedMs | integer | AI 耗时(毫秒) |
| createTime | string | 创建时间 |

**KnowledgeCategory(知识分类)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| categoryId | long | 分类 ID |
| categoryName | string | 分类名称 |
| description | string | 分类描述 |
| sortNum | integer | 排序号 |
| status | integer | 1 启用 / 0 停用 |
| createTime / updateTime | string | 创建 / 更新时间 |

**KnowledgeDocument(知识文档)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| docId | long | 文档 ID |
| categoryId | long | 分类 ID |
| docName | string | 文档名称 |
| fileName | string | 服务器存储文件名 |
| fileUrl | string | 文件访问路径 `/profile/knowledge/{fileName}` |
| fileType | string | pdf / docx / txt / md |
| fileSize | long | 文件大小(字节) |
| parseStatus | integer | 0 待解析 / 1 解析中 / 2 解析成功 / 3 解析失败 |
| chunkCount | integer | 切分块数 |
| errorMsg | string | 解析失败原因 |
| createTime / updateTime | string | 创建 / 更新时间 |

**KnowledgeDocumentChunk(切分块)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| chunkId | long | 切分块 ID |
| docId | long | 文档 ID |
| categoryId | long | 分类 ID |
| chunkIndex | integer | 块序号(从 1 开始) |
| content | string | 块内容 |
| charCount | integer | 字符数 |
| createTime / updateTime | string | 创建 / 更新时间 |

**KnowledgeFaq(FAQ)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| faqId | long | FAQ ID |
| categoryId | long | 分类 ID |
| question | string | 标准问题 |
| answer | string | 标准答案 |
| similarQuestions | string | 相似问法 JSON 数组字符串 |
| keywords | string | 关键词, 逗号分隔 |
| createTime / updateTime | string | 创建 / 更新时间 |

**Intent(意图配置)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| intentId | long | 意图 ID |
| intentCode | string | 意图编码 |
| intentName | string | 意图名称 |
| description | string | 意图说明 |
| exampleQuestions | string | 示例问法 JSON 数组字符串 |
| keywords | string | 关键词, 逗号分隔 |
| createTime / updateTime | string | 创建 / 更新时间 |

**KnowledgeSync(同步记录)**

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| syncId | long | 记录 ID |
| syncStatus | integer | 1 已同步 / 2 失败 |
| itemCount | integer | 索引条数 |
| faqCount | integer | FAQ 条数 |
| chunkCount | integer | 文档块数 |
| elapsedMs | integer | 同步耗时(毫秒) |
| errorMsg | string | 失败原因 |
| operator | string | 操作人 |
| createTime | string | 同步时间 |

---

## 五、附录

### 5.1 请求参数与业务限制速查

| 项目 | 限制 |
| --- | --- |
| 问题 / 消息内容 | 500 字(超长截断) |
| 历史消息 | 最近 10 条, 单条截断 500 字 |
| 单轮答案 | 2000 字(超长截断) |
| 召回条数 topK | 1~50, 默认 5 |
| 相似度阈值 | 0~1, 默认 0.35 |
| 意图置信度阈值 | 0~1, 默认 0.5 |
| 切分块长度 / 重叠 | 500 字 / 50 字 |
| 文档上传 | 仅 pdf/docx/txt/md, ≤ 20MB |
| 同步重建超时 | 后端读取 180 秒, 前端建议 200 秒 |
| 同步问答超时 | 后端读取 60 秒, 前端建议 90 秒 |
| SSE 超时 | 180 秒 |
| token 有效期 | 300 分钟 |

### 5.2 常见错误提示对照

| 提示 | 来源 | 触发条件 |
| --- | --- | --- |
| `登录已过期, 请重新登录` | 两个服务 | 未携带 / 无效 / 过期 / 已登出 token |
| `用户名或密码为空` / `用户名错误` / `密码错误` | Spring Boot 登录 | 登录参数与账号校验失败 |
| `用户名不能为空` / `密码不能为空` / `注册失败` | Spring Boot 注册 | 注册校验失败 |
| `会话不存在` | Spring Boot 会话 | 会话不存在或不属于当前客户 |
| `该会话已结束，请新建对话` | Spring Boot 消息 | 向已结束会话发送消息 |
| `请输入咨询内容` | Spring Boot 消息 | 内容为空白 |
| `问答问题不能为空` | FastAPI 问答 | 问题为空白 |
| `识别问题不能为空` | FastAPI 意图 | 问题为空白 |
| `检索问题不能为空` | FastAPI 检索 | 问题为空白 |
| `来源类型仅支持 faq 或 chunk` | FastAPI 检索 | `sourceType` 非法 |
| `上传文件为空` / `文档未能产出切分块` | FastAPI 解析 | 文件为空或切分无结果 |
| `无法连接 AI 问答服务，请确认 FastAPI 已启动` | Spring Boot 客户端 | FastAPI 不可达或超时 |
| `参数错误: 字段名 不能为空` | FastAPI | 请求体/查询参数校验失败 |

### 5.3 典型调用链路

**用户端提问(流式)**

```
Vue fetch ──POST /chat/message/sendMessageStream──▶ Spring Boot ChatStreamController
  ──▶ ChatStreamServiceImpl(工作线程: 落库客户消息)
  ──POST /ai/chat/stream──▶ FastAPI(改写 → 意图 → 召回 → 流式生成)
  ──▶ 逐条透传 stage/delta 并推送 user 事件
  ──▶ 收到 done 后落库 AI 消息 + 回写会话 ──▶ 推送 done 事件
```

**知识库管理到生效**

```
上传文档 /knowledge/document/uploadDocument
  ──POST /ai/knowledge/document/parse──▶ FastAPI 解析切分
  ──▶ Java 落库 knowledge_document_chunk
手动重建 /knowledge/sync/rebuildIndex
  ──POST /ai/knowledge/sync/rebuild──▶ FastAPI 全量向量化写入 Chroma
  ──▶ Java 写 knowledge_sync 记录
检索测试 /ai/knowledge/search(前端直连 FastAPI)
```

**认证链路**

```
登录 POST /login ──▶ 返回 token
前端保存 localStorage ──▶ 所有请求携带 Authorization: Bearer {token}
Spring Boot 校验 token ──▶ 调 FastAPI 时透传同一请求头 ──▶ FastAPI 复用同一 JWT 校验
```