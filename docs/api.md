# 校园活动平台 · 接口文档（API Contract）

> 版本：v0.3（2026-12-22）
> 后端：Spring Boot 4.0.10 + MyBatis + MySQL 8.0.46
> 前端：Vue 3 + Vite + Axios
> 维护：乙（用户模块）· 复审：甲（活动模块）

---

## 一、通用约定

### 1.1 地址

| 环境 | 后端地址 |
|---|---|
| 本地开发 | `http://localhost:8080` |
| 前端开发服务器 | `http://localhost:5173` |

前端两种调用方式二选一：

- **Vite proxy**（推荐）：`/api` 代理到 `http://localhost:8080`，请求写相对路径 `/api/xxx`
- **直连**：写完整地址，依赖后端 CORS 配置

### 1.2 认证

登录成功后返回 JWT，之后需要登录的接口都要带请求头：

```
Authorization: Bearer <token>
```

- token 有效期 **7 天**
- 服务端不保存 token，重启后端不影响已签发的 token
- 前端建议存 `localStorage.setItem('token', token)`

### 1.3 统一响应格式

```json
{
  "code": 200,
  "message": "ok",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| code | int | 200 成功；400 参数/业务错误；401 未登录；403 无权限 |
| message | string | 提示文案，可直接展示给用户 |
| data | any | 业务数据，失败时为 null |

### 1.4 HTTP 状态码

| 状态码 | 场景 | 响应体 |
|---|---|---|
| 200 | 成功 | `{code:200, message:"ok", data:...}` |
| 400 | 参数校验失败、业务错误（用户名已存在、密码错误） | `{code:400, message:"...", data:null}` |
| 401 | 未带 token / token 无效或过期 | `{code:401, message:"未登录", data:null}` |
| 403 | 已登录但没有管理员权限 | `{code:403, message:"需要管理员权限", data:null}` |
| 404 | 资源不存在 | `{code:404, message:"活动不存在", data:null}` |

> 前端拦截器建议：`401` → 清掉本地 token 并跳登录页；其他 → 用 `message` 弹提示。

### 1.5 时间格式

统一 **ISO 8601**：`2026-12-07T10:00:00`（由 `LocalDateTime` 序列化产生）。

前端展示时自行格式化为 `2026-12-07 10:00`。

---

## 二、用户模块（乙 · 已实现）

### 2.1 注册

```
POST /api/auth/register
Content-Type: application/json
```

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| username | string | ✅ | 3–20 位，唯一 |
| password | string | ✅ | 6–20 位 |
| nickname | string | ❌ | 不传则默认等于 username |
| college | string | ❌ | 学院 |
| email | string | ❌ | 邮箱格式，≤ 100 个字符 |
| phone | string | ❌ | `^1[3-9]\d{9}$` |

```json
{
  "username": "tom",
  "password": "123456",
  "nickname": "汤姆",
  "college": "软件工程",
  "email": "tom@example.com",
  "phone": "13800138000"
}
```

**成功响应 200**

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "id": 2,
    "username": "tom",
    "nickname": "汤姆",
    "college": "软件工程",
    "email": "tom@example.com",
    "phone": "13800138000",
    "bio": null,
    "avatar": null,
    "createdAt": "2026-12-07T19:20:00"
  }
}
```

**失败**

| 情况 | HTTP | message |
|---|---|---|
| 用户名为空 / 密码太短 | 400 | 具体校验提示 |
| 用户名已存在 | 400 | 用户名已存在 |
| 邮箱格式不正确 | 400 | 邮箱格式不正确 |
| 手机号格式不正确 | 400 | 手机号格式不正确 |

---

### 2.2 登录

```
POST /api/auth/login
Content-Type: application/json
```

**请求体**

| 字段 | 类型 | 必填 |
|---|---|---|
| username | string | ✅ |
| password | string | ✅ |

```json
{ "username": "tom", "password": "123456" }
```

**成功响应 200**

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "user": {
      "id": 2,
      "username": "tom",
      "nickname": "汤姆",
      "college": "软件工程",
      "email": "tom@example.com",
      "phone": "13800138000",
      "bio": "华东师大软件工程",
      "avatar": null,
      "createdAt": "2026-12-07T19:20:00"
    }
  }
}
```

**失败**

| 情况 | HTTP | message |
|---|---|---|
| 用户不存在或密码错误 | 400 | 用户名或密码错误 |

> 两种情况故意返回同一句，防止被枚举用户名。

---

### 2.3 获取当前用户资料

```
GET /api/users/me
Authorization: Bearer <token>
```

**成功响应 200**

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "id": 2,
    "username": "tom",
    "nickname": "汤姆",
    "college": "软件工程",
    "email": "tom@example.com",
    "phone": "13800138000",
    "bio": "华东师大软件工程",
    "avatar": null,
    "createdAt": "2026-12-07T19:20:00"
  }
}
```

**失败**：`401 未登录`

---

### 2.4 修改当前用户资料

```
PUT /api/users/me
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**（全部可选；不传表示不修改，传空字符串表示清空该字段）

| 字段 | 类型 | 校验 |
|---|---|---|
| nickname | string | ≤ 50 字符 |
| college | string | ≤ 50 字符 |
| email | string | 邮箱格式，≤ 100 |
| phone | string | `^1[3-9]\d{9}$` |
| bio | string | ≤ 255 字符 |
| avatar | string | 支持 http(s) 链接、站内路径或 `data:image/...;base64,...`；≤ 2,000,000 字符 |

```json
{
  "nickname": "汤姆猫",
  "email": "tom@example.com",
  "phone": "13800138000",
  "bio": "华东师大软件工程",
  "avatar": "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD..."
}
```

前端在个人中心支持复制照片后按 Ctrl+V 粘贴、拖拽或点选图片，先压缩为 512×512 的 JPEG data URL 再提交；头像字段因此由 `VARCHAR(255)` 调整为 `MEDIUMTEXT`。

**成功响应 200**

```json
{
  "code": 200,
  "message": "ok",
  "data": { "id": 2, "nickname": "汤姆猫", "...": "..." }
}
```

**失败**

| 情况 | HTTP | message |
|---|---|---|
| 手机号格式错误 | 400 | 手机号格式不正确 |
| 邮箱格式错误 | 400 | 邮箱格式不正确 |
| token 无效或过期 | 401 | 未登录 |

> 修改接口的 userId **只从 token 解析**，请求体里传 id 会被忽略，不存在越权改他人资料的可能。

---

## 三、活动模块（甲 · 已实现）

> 以下 4 项已于 2026-12-10 与甲确认，实现时按此执行，不再变更：
> 1. `status` 使用英文枚举 `upcoming / ongoing / ended`，前端负责映射成中文标签
> 2. `joined` 由后端根据 token 中的 userId 计算，前端不计算
> 3. “我的活动”路径为 `/api/users/me/activities`
> 4. 活动对象包含 `joinCount`（当前报名人数）

### 3.1 活动列表

```
GET /api/activities?keyword=&category=&status=&college=&sort=
```

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| keyword | string | ❌ | 按标题模糊搜索 |
| category | string | ❌ | 学术讲座 / 文体活动 / 志愿活动 / 社团活动 |
| status | string | ❌ | upcoming / ongoing / ended |
| college | string | ❌ | 学院筛选 |
| sort | string | ❌ | `time`（默认，按开始时间）/ `hot`（按报名人数） |

**成功响应 200**

```json
{
  "code": 200,
  "message": "ok",
  "data": [
    {
      "id": 1,
      "title": "人工智能前沿讲座",
      "category": "学术讲座",
      "college": "计算机科学与技术学院",
      "image": "/images/activity1.jpg",
      "location": "理科大楼 A504",
      "startTime": "2026-12-10T14:00:00",
      "endTime": "2026-12-10T16:00:00",
      "description": "介绍大模型的最新进展……",
      "organizer": "计算机学院学生会",
      "status": "upcoming",
      "joined": false,
      "joinCount": 42
    }
  ]
}
```

**字段说明**

| 字段 | 说明 |
|---|---|
| status | 后端按 `now` 与 start/end 实时计算，前端不计算；前端列表、详情、我的活动每 60 秒及切回页面时自动重新请求 |
| joined | 当前登录用户是否已报名；未登录时恒为 false |
| joinCount | 报名人数，用于热门排序和展示 |

---

### 3.2 活动详情

```
GET /api/activities/{id}
```

**成功响应 200**：`data` 为单个活动对象（字段同上）

**失败**：`404` 活动不存在

---

### 3.3 报名

```
POST /api/activities/{id}/join
Authorization: Bearer <token>
```

**成功响应 200**

```json
{ "code": 200, "message": "报名成功", "data": true }
```

**失败**

| 情况 | HTTP | message |
|---|---|---|
| 未登录 | 401 | 未登录 |
| 活动不存在 | 404 | 活动不存在 |
| 重复报名 | 400 | 已报名该活动 |
| 活动已结束 | 400 | 活动已结束，无法报名 |
| 与已报名且未结束活动时间冲突 | 400 | 该活动与已报名活动「活动标题」时间冲突，同一时间只能参加一项活动 |

> 时间冲突只比较尚未结束的活动（`end_time > NOW()`）；已经结束的活动视为历史行程，不再阻挡当前或未来报名。

---

### 3.4 取消报名

```
DELETE /api/activities/{id}/join
Authorization: Bearer <token>
```

**成功响应 200**

```json
{ "code": 200, "message": "已取消报名", "data": true }
```

**失败**：401 未登录 / 400 未报名该活动

---

### 3.5 我的活动

```
GET /api/users/me/activities
Authorization: Bearer <token>
```

**成功响应 200**：`data` 为活动数组，每个对象在 3.1 的字段基础上加：

| 字段 | 类型 | 说明 |
|---|---|---|
| joinedAt | string | 报名时间 |

**失败**：401

---

### 3.6 管理员活动列表

```
GET /api/admin/activities
Authorization: Bearer <token>
```

- 仅管理员可访问；未登录 `401`，普通用户 `403`
- 返回全部活动（含即将开始 / 进行中 / 已结束），字段与活动对象一致，包含 `status`、`joinCount`

**成功响应 200**

```json
{ "code": 200, "message": "ok", "data": [ { "id": 1, "title": "...", "status": "upcoming", "...": "..." } ] }
```

### 3.7 管理员新增活动

```
POST /api/admin/activities
Authorization: Bearer <token>
Content-Type: application/json
```

**请求体**

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| title | string | ✅ | 最多 100 字符 |
| category | string | ✅ | 学术讲座 / 文体活动 / 志愿活动 / 社团活动 |
| college | string | | 主办学院 |
| image | string | | 活动封面路径，可先调用 3.10 上传封面后填入 |
| location | string | ✅ | 最多 100 字符 |
| startTime | string | ✅ | ISO-8601，例如 `2026-12-24T14:00:00` |
| endTime | string | ✅ | 必须晚于 `startTime` |
| description | string | | 最多 2000 字符 |
| organizer | string | | 主办方 |

**成功响应 200**：`message` 为 `活动已创建`，`data` 为新活动对象，`status` 按当前时间自动计算。

### 3.8 管理员编辑活动

```
PUT /api/admin/activities/{id}
Authorization: Bearer <token>
Content-Type: application/json
```

- 请求体字段与新增一致；会整体更新标题、类别、学院、图片、地点、时间、简介、主办方
- 修改开始/结束时间后，`upcoming / ongoing / ended` 自动重新计算
- 不影响已有报名记录，`joinCount` 保持
- 修改时间后，所有已报名用户都会收到站内通知；如果新时间与该用户的其他未结束活动重叠，则发送 `reschedule_conflict` 冲突通知，由用户自行决定取消哪一项，后端不会自动取消报名
- 成功 `message` 为 `活动已更新`；活动不存在返回 `404 活动不存在`

### 3.9 管理员删除活动

```
DELETE /api/admin/activities/{id}
Authorization: Bearer <token>
```

- 成功 `message` 为 `活动已删除`，`data` 为 `true`
- 外键 `ON DELETE CASCADE` 会同时删除该活动的报名记录
- 活动不存在返回 `404 活动不存在`

> 管理员账号已内置：`admin / 123456`。登录后返回的 user 带 `role` 字段，前端据此显示「活动管理」入口。

### 3.10 管理员上传活动封面

```
POST /api/admin/activities/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data
```

- 表单字段：`file`（JPG / PNG / WebP / GIF，单张不超过 8MB）
- 仅管理员可调用；未登录 `401`，普通用户 `403`
- 文件保存到 `app.upload.dir/activities/`，默认是项目根目录下的 `uploads/activities/`
- 成功响应 `data` 为上传后的站内路径，例如 `/uploads/activities/<uuid>.jpg`，可直接作为活动 `image` 提交
- 通过 `/uploads/**` 静态访问；Vite 开发服务器已把 `/uploads` 代理到 8080
- 删除活动或更换封面时，后端会清理 `uploads/activities/` 下对应的旧上传文件

```json
{
  "code": 200,
  "message": "封面上传成功",
  "data": "/uploads/activities/3f8c2a1b9d7e4c6f8a1b2c3d4e5f6a7b.jpg"
}
```

### 3.11 站内通知

以下接口都需要登录，且只能访问当前用户自己的通知。

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/users/me/notifications` | 通知列表，未读在前，按创建时间倒序 |
| GET | `/api/users/me/notifications/unread-count` | 当前用户未读通知数 |
| PUT | `/api/users/me/notifications/{id}/read` | 单条通知标为已读；不存在或不属于当前用户返回 `404 通知不存在` |
| PUT | `/api/users/me/notifications/read-all` | 当前用户全部通知标为已读 |

通知字段：

| 字段 | 说明 |
|---|---|
| id | 通知 ID |
| type | `reschedule` 改期通知 / `reschedule_conflict` 冲突通知 |
| title | 通知标题 |
| content | 通知正文，包含改期前后时间、冲突活动标题和处理建议 |
| activityId | 被改期的活动 ID，可用于跳转 |
| relatedActivityId | 冲突的另一活动 ID，仅冲突通知有值 |
| isRead | 是否已读 |
| createdAt | 创建时间 |

> 管理员改期不会自动取消任何报名。冲突通知会引导用户前往「我的活动」，由用户自行保留一项并取消另一项。

## 四、数据模型

### 4.1 users（乙）

```sql
CREATE TABLE users (
  id         INT PRIMARY KEY AUTO_INCREMENT,
  username   VARCHAR(50)  NOT NULL UNIQUE,
  password   VARCHAR(100) NOT NULL,           -- BCrypt 密文
  role       VARCHAR(20)  NOT NULL DEFAULT 'user', -- user / admin
  nickname   VARCHAR(50),
  college    VARCHAR(50),
  email      VARCHAR(100),
  phone      VARCHAR(20),
  bio        VARCHAR(255),
  avatar     MEDIUMTEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 4.2 activities（甲）

```sql
CREATE TABLE activities (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  title       VARCHAR(100) NOT NULL,
  category    VARCHAR(30)  NOT NULL,
  college     VARCHAR(50),
  image       VARCHAR(255),
  location    VARCHAR(100),
  start_time  DATETIME NOT NULL,
  end_time    DATETIME NOT NULL,
  description TEXT,
  organizer   VARCHAR(100),
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 4.3 user_activity（甲）

```sql
CREATE TABLE user_activity (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  user_id     INT NOT NULL,
  activity_id INT NOT NULL,
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_activity (user_id, activity_id),
  CONSTRAINT fk_ua_user     FOREIGN KEY (user_id)     REFERENCES users(id)      ON DELETE CASCADE,
  CONSTRAINT fk_ua_activity FOREIGN KEY (activity_id) REFERENCES activities(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

> `UNIQUE(user_id, activity_id)` 是防重复报名的最后一道防线，Service 里也要先判断一次。

### 4.4 notifications（站内通知）

```sql
CREATE TABLE notifications (
  id                  INT PRIMARY KEY AUTO_INCREMENT,
  user_id             INT NOT NULL,
  type                VARCHAR(32) NOT NULL,          -- reschedule / reschedule_conflict
  title               VARCHAR(120) NOT NULL,
  content             VARCHAR(500) NOT NULL,
  activity_id         INT,
  related_activity_id INT,
  is_read             TINYINT(1) NOT NULL DEFAULT 0,
  created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_notifications_activity FOREIGN KEY (activity_id) REFERENCES activities(id) ON DELETE SET NULL,
  CONSTRAINT fk_notifications_related_activity FOREIGN KEY (related_activity_id) REFERENCES activities(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

> 通知与用户、活动之间使用外键；删除活动时通知保留但活动 ID 置空，删除用户时级联删除通知。

---

## 五、前端对接约定

| 事项 | 约定 |
|---|---|
| token 键名 | `localStorage.getItem('token')` |
| 请求头 | `Authorization: Bearer ${token}` |
| 401 处理 | 清除 token，跳转 `/login` |
| 错误提示 | 优先显示 `response.data.message` |
| 时间展示 | 后端返回 ISO 字符串，前端格式化 |
| 开发代理 | `/api` → `http://localhost:8080` |
| 最近浏览 | `localStorage` 键 `campus-recently-viewed`，最多保留 6 条 |

**Axios 拦截器建议（甲实现）**

```js
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  res => res.data,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(err)
  }
)
```

---

## 六、扩展功能说明（前端实现）

以下功能复用现有接口，不新增后端端点：

| 功能 | 数据来源 | 说明 |
|---|---|---|
| 最近浏览 | `localStorage` | 进入活动详情时记录；活动列表页展示最近 6 条，支持一键清空 |
| 我的活动月历 | `GET /api/users/me/activities` | 按 `startTime` 日期分组，支持切换月份、回到今天和点击日期查看当天活动 |
| 猜你喜欢 / 近期热门 | `GET /api/activities?status=upcoming`、`GET /api/users/me/activities`、最近浏览 | 按已报名活动类别与学院、最近浏览类别和报名人数计算得分，取前 3 条；无个性化信号时展示近期热门 |
| 报名时间冲突校验与改期通知 | 前端报名前查询 `GET /api/users/me/activities`；后端报名接口再次校验；管理员改期后生成通知 | 只比较尚未结束的活动；报名冲突时拒绝新报名；管理员改期不拦截，改为通知已报名用户，由用户自行决定取消哪一项 |

> 推荐与冲突检查失败时不会改变后端报名数据。报名接口由 JWT、活动状态、时间冲突校验、用户行锁和唯一约束共同保证最终一致性；管理员改期通过站内通知让用户自行处理冲突。

## 七、变更记录

| 日期 | 版本 | 变更 | 负责人 |
|---|---|---|---|
| 2026-12-07 | v0.1 | 初版：用户模块接口定稿，活动模块契约先行 | 乙 |
| 2026-12-10 | v0.2 | 活动模块 4 项约定（status 枚举 / joined / 路径 / joinCount）确认 | 乙、甲 |
| 2026-12-22 | v0.3 | 注册支持邮箱/手机号；活动模块标记为已实现；补充 404 响应和扩展功能说明 | 甲乙 |
