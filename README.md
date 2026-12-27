# 校园活动发现与个人计划平台

> JavaEE 课程大项目 · 选题 A · 两人小组
> 前端 Vue 3 + Vite · 后端 Spring Boot 4 + MyBatis · 数据库 MySQL 8

一个面向校园活动的浏览与报名平台：学生可以浏览、搜索、筛选校园活动，报名或取消报名，查看「我的活动」，维护个人资料，并使用最近浏览、月历视图、个性化推荐、报名时间冲突校验和改期通知等扩展功能。

技术链路：

```
Vue 3 (5173) ──HTTP/JSON──> Spring Boot (8080) ──MyBatis──> MySQL (3306)
```

---

## 一、成员与分工

| 成员 | 负责内容 |
|---|---|
| 甲 | 前端公共框架（Vue 工程、路由、Axios 封装、全局样式、导航栏）；活动模块三个页面（列表 / 详情 / 我的活动）；活动与报名的后端接口；`activities`、`user_activity` 表及测试数据；15 项活动接口自动化测试；管理员活动前端页面（列表 / 新增 / 编辑 / 删除） |
| 乙 | 后端公共框架整合（统一响应、全局异常、跨域）；用户模块（注册、登录、JWT、个人中心接口）；`users` 表；注册 / 登录 / 个人中心三个页面；数据库脚本整合；接口文档与本文档；管理员活动后端接口与 9 项管理员测试；7 项用户接口自动化测试 |

共同完成：接口契约、联调测试、PPT 与课堂演示，以及最近浏览、月历视图、规则推荐、报名时间冲突校验和改期通知等扩展功能。

---

## 二、技术栈与版本

| 组件 | 版本 / 说明 |
|---|---|
| JDK | 21 |
| Spring Boot | 4.0.10 |
| MyBatis | mybatis-spring-boot-starter 4.0.1 |
| MySQL | 8.0.46（8.x 均可） |
| JWT | jjwt 0.12.6，HS 算法，Bearer 认证 |
| 前端 | Vue 3 + Vite 6 + Vue Router 4 + Axios |
| 图标 | lucide-vue-next |
| 构建 | Maven Wrapper 3.3.4 / Maven 3.9.x |
| 开发工具 | IntelliJ IDEA + VS Code |

---

## 三、目录结构

```
campus-activity/
├─ backend/                      Spring Boot 后端
│  ├─ src/main/java/com/campus/activity/
│  │  ├─ CampusActivityApplication.java
│  │  ├─ auth/                  @CurrentUser 注解、JWT 解析、参数解析器
│  │  ├─ common/                ApiResponse、BusinessException、全局异常处理
│  │  ├─ config/                WebConfig（跨域 + 参数解析器）
│  │  ├─ controller/            ActivityController、AuthController、UserController、AdminActivityController
│  │  ├─ dto/                   ActivityQuery/ActivityResponse/ActivitySaveRequest、登录注册 DTO
│  │  ├─ entity/                Activity、ActivityStatus、UserActivity、User
│  │  ├─ mapper/                ActivityMapper、UserActivityMapper、UserMapper
│  │  ├─ service/               ActivityService、UserService
│  │  └─ util/                  JwtUtil（签发 token）
│  ├─ src/main/resources/
│  │  ├─ application.yml
│  │  ├─ application-example.yml
│  │  └─ mapper/ActivityMapper.xml
│  └─ src/test/                 31 项接口自动化测试（活动 15 + 管理员 9 + 用户 7，H2 内存库）
├─ frontend/                     Vue 3 前端
│  └─ src/
│     ├─ api/                   request.js（Axios 封装）、auth.js、activity.js、admin.js
│     ├─ components/            Navbar、ActivityCard、ActivityRail、ActivityCalendar、SearchBar、FilterBar、EmptyState、LoadingState
│     ├─ router/index.js        路由与登录守卫
│     ├─ stores/auth.js         token / user 状态
│     ├─ views/                 8 个页面（见下）
│     ├─ utils/                 activity.js、recentlyViewed.js、recommendation.js
│     └─ assets/main.css        全局设计变量与基础样式
├─ database/
│  ├─ init.sql                  完整初始化脚本（四张表 + 20 条活动 + 测试账号）
│  ├─ users.sql                 仅用户表
│  └─ member-a-activity.sql     活动表单独脚本
├─ docs/
│  ├─ api.md                    接口文档（前后端契约）
│  └─ prototype/                登录 / 注册 / 个人中心 HTML 原型
├─ start-dev.ps1                一键启动后端 + 前端并打开浏览器
└─ README.md
```

### 前端页面

| 路径 | 页面 | 是否需要登录 |
|---|---|---|
| `/activities` | 活动列表（搜索、筛选、排序、最近浏览、推荐） | 否 |
| `/activities/:id` | 活动详情（报名 / 取消报名） | 否 |
| `/my-activities` | 我的活动（列表 / 月历） | 是 |
| `/notifications` | 消息通知（改期通知 / 时间冲突提醒） | 是 |
| `/profile` | 个人中心（查看 / 编辑资料、头像） | 是 |
| `/admin` | 活动管理（管理员：列表 / 新增 / 编辑 / 删除） | 是（role=admin） |
| `/login` | 登录 | 否 |
| `/register` | 注册 | 否 |

---

## 四、环境准备

1. **JDK 21**，`JAVA_HOME` 指向 JDK 目录
2. **MySQL 8**，本地 3306 端口，服务已启动
3. **Node.js 20+**（含 npm）
4. **Maven**：项目自带 `mvnw`，无需单独安装

> Windows 下如果 `mvnw` 报错，可在 IDEA 中直接使用内置 Maven。

---

## 五、数据库初始化

```bash
mysql -u root -p --default-character-set=utf8mb4 < database/init.sql
```

或在 MySQL 客户端中：

```sql
source <项目目录>/database/init.sql;
```

脚本会创建数据库 `campus_activity`，并建立：

| 表 | 说明 |
|---|---|
| `users` | 用户，`username` 唯一 |
| `activities` | 活动，含时间、地点、类别、主办方 |
| `user_activity` | 报名关系，`(user_id, activity_id)` 唯一，外键级联 |

初始化后自带：

- 测试账号 `tom / 123456`
- 20 条活动（覆盖学术讲座、文体活动、志愿活动、社团活动；`upcoming` / `ongoing` / `ended` 三种状态）
- 新增 8 场主题示例活动：数学建模、CTF 网络安全、校园足球、乒乓球、社区支教、流浪动物救助、辩论赛、话剧公演
- `tom` 的 2 条报名记录

> 脚本可重复执行，时间字段使用相对时间（`DATE_ADD(NOW(), ...)`），重跑后三种状态仍成立。**演示前建议重新执行一次**，并在输出中确认 `upcoming_count`、`ongoing_count`、`ended_count` 均大于 0。

后端默认连接 `localhost:3306/campus_activity`，数据库账号和密码在 `backend/src/main/resources/application.yml` 中配置；也可以通过环境变量 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET` 覆盖，`application-example.yml` 是示例配置。

---

## 六、启动项目

### 方式一：一键启动（推荐）

```powershell
powershell -ExecutionPolicy Bypass -File .\start-dev.ps1
```

脚本会读取 `JAVA_HOME` 或 PATH 中的 Java、PATH 中的 npm，自动启动后端、前端并打开浏览器。若尚未生成后端 jar，请先执行方式二中的 `mvnw.cmd clean package -DskipTests`。

### 方式二：分别启动

**后端**

```powershell
# 项目根目录
.\mvnw.cmd clean package -DskipTests
java -jar .\backend\target\backend-1.0.0.jar
```

或在 IDEA 中运行 `CampusActivityApplication`。

**前端**

```powershell
cd frontend
npm install
npm run dev
```

### 访问地址

| 服务 | 地址 |
|---|---|
| 前端 | http://localhost:5173 |
| 后端 | http://localhost:8080 |

前端通过 Vite proxy 把 `/api` 和 `/uploads` 转发到 8080，无需处理跨域。

### 生产构建预览

```powershell
cd frontend
npm run build
npm run preview
```

- 预览地址：`http://localhost:4173`，`vite preview` 同样把 `/api` 和 `/uploads` 代理到 8080。
- 正式部署时建议用 Nginx 托管 `frontend/dist`，并把 `/api/`、`/uploads/` 反代到后端 8080，保证前端、接口和上传封面同源：

```nginx
server {
    listen 80;
    root /var/www/campus-activity/frontend/dist;
    index index.html;

    location /api/ {
        proxy_pass http://127.0.0.1:8080;
    }
    location /uploads/ {
        proxy_pass http://127.0.0.1:8080;
    }
    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

> 后端运行目录下的 `uploads/activities/` 需要持久化保存；上传文件不要放进前端构建目录。

### 默认测试账号

| 用户名 | 密码 |
|---|---|
| tom | 123456 |
| admin | 123456 |

---

## 七、功能清单

**用户模块（乙）**

- 注册：用户名唯一校验、密码 BCrypt 加密、参数校验
- 注册资料：支持保存邮箱、手机号，并可立即登录使用
- 登录：密码比对、签发 JWT（默认 7 天）
- 登录态：`Authorization: Bearer <token>`，401 自动跳登录页
- 个人中心：查询与修改昵称、学院、邮箱、手机号、简介、头像（支持复制照片后 Ctrl+V 粘贴或点选图片）
- 路由守卫：未登录访问「我的活动」「个人中心」自动跳登录，登录后回到原页面

**活动模块（甲）**

- 列表：关键词搜索、类别 / 状态 / 学院筛选、按时间或热度排序
- 详情：活动信息、当前状态、`joined`、`joinCount`
- 报名 / 取消报名：JWT 识别用户、禁止重复报名、已结束活动禁止报名
- 我的活动：按状态筛选、列表 / 月历切换、显示报名时间
- 活动状态：后端按当前时间实时计算（不存 `status`）；列表、详情、我的活动每 60 秒及切回页面时自动刷新，活动开始或结束后状态标签和报名按钮自动更新

**管理后台（乙后端 / 甲前端）**

- 管理员账号登录后可见「活动管理」入口，普通用户不可见；登录页提供普通用户与管理员演示账号快速填入
- 直接访问 `/admin`：未登录跳登录页，普通用户被路由守卫送回活动列表；后端接口继续用 401/403 兜底
- 活动列表、新增、编辑（标题/类别/学院/封面/地点/开始结束时间/简介/主办方）、删除
- 新增/编辑活动时，封面支持从电脑本地选择图片上传；上传文件保存在 `uploads/activities/`，通过 `/uploads/**` 静态访问
- 新增活动时封面默认为空白“封面待设置”状态，保存时必须先上传封面；编辑已有活动时显示当前封面
- 修改时间后活动状态自动重新计算；改期不会直接拒绝，而是通知所有已报名用户；如果新时间与用户的其他未结束活动冲突，会发送冲突提醒，由用户在「我的活动」自行决定保留哪一项
- 删除活动时级联删除报名记录，并清理其上传的封面文件；编辑活动更换封面时也会清理旧上传封面
- 接口权限：未登录 401，普通用户 403

**扩展功能（共同）**

- 最近浏览：进入详情页自动记录，活动列表页展示最近 6 条并可清空
- 活动月历：在「我的活动」中按日期查看活动分布，支持切换月份、回到今天和点击日期查看当天活动
- 个性化推荐：根据已报名活动的类别与学院、最近浏览类别和报名热度生成「猜你喜欢 / 近期热门」
- 报名时间冲突校验：前端先检查已参加活动，后端报名时再次校验；只比较尚未结束的活动，时间重叠时直接返回 400 并拒绝报名，保证任一时刻只能参加一项活动
- 改期通知：管理员修改活动时间后，已报名用户会在导航栏「消息」、我的活动提示条和「消息通知」页面收到通知；冲突通知提供改期活动、冲突活动和「去我的活动处理」入口，不自动取消任何报名

**页面体验**

- 加载态、空状态、请求失败提示
- 表单必填与格式校验（用户名长度、密码长度、邮箱、手机号）
- 头像支持 Ctrl+V 粘贴、拖拽和点选图片，前端自动压缩为 512×512 后保存
- 响应式布局（宽屏双栏，窄屏堆叠）

---

## 八、接口文档

见 [`docs/api.md`](docs/api.md)，包含：

- 通用约定（认证方式、统一响应、状态码、时间格式）
- 用户模块 4 个接口
- 活动模块 5 个接口
- 管理员活动模块 4 个接口和通知模块 4 个接口
- 四张表的 DDL 与字段说明
- 前端对接约定（token 键名、拦截器示例）
- 扩展功能说明

---

## 九、自动化测试

```powershell
# 项目根目录
.\mvnw.cmd test
```

当前结果：`Tests run: 31, Failures: 0, Errors: 0`

测试基于 H2 内存数据库 + MockMvc：活动接口 15 项，覆盖列表筛选、详情、报名、取消报名、时间冲突拒绝、历史活动过滤、未登录 401 等；管理员接口 9 项，覆盖权限（401/403）、管理列表、新增、参数校验、编辑（含日期与状态重算、改期通知和冲突通知）、删除级联；用户接口 7 项，覆盖注册字段保存、仅填必填字段、重复用户名、邮箱手机号校验、资料修改、未登录访问等。

---

## 十、AI 工具使用说明

本项目在开发过程中使用了 AI 编程助手，主要用于：

- 需求分析与任务拆分、接口契约设计讨论
- 数据库表结构设计与 SQL 辅助
- 代码问题排查（编译错误、依赖冲突、跨域与编码问题）
- 文档撰写与页面文案润色
- 具体协助：注册邮箱/手机号持久化、个人中心头像粘贴与压缩、新增活动主题海报生成、最近浏览与本地存储、我的活动月历组件、轻量推荐算法与报名时间冲突校验、用户模块接口测试、启动脚本路径修复和文档同步

新增的 8 张活动海报使用 Pexels 免费图库照片，经 Pillow 按活动主题排版合成，图片保存在 `frontend/public/images/activities/`。

所有 AI 生成的代码均经过成员理解、修改，并通过实际运行与接口测试验证。

---

## 十一、常见问题

| 现象 | 原因与处理 |
|---|---|
| `Port 8080 was already in use` | 上一次的后端进程未关闭，结束 `java.exe` 后重启 |
| `Unknown database 'campus_activity'` | 未执行 `database/init.sql` |
| `Access denied for user 'root'` | `application.yml` 中数据库密码与实际不符 |
| 前端 401 | token 过期或未登录，重新登录 |
| 页面能打开但列表为空 | 后端 8080 未启动 |
| 中文乱码 | 数据库或连接串未使用 `utf8mb4` |
| 一键启动提示找不到 Java 或 npm | 设置 `JAVA_HOME`，并确认 Node.js 安装目录已加入 PATH |

---

## 十二、提交说明

提交前请确认：

- 排除 `frontend/node_modules`、`frontend/dist`、`backend/target`、`.idea`
- `application.yml` 中不包含真实生产密码（本地默认值仅用于课程演示）
- 数据库脚本可在空库中顺序执行成功
- 最后在项目根目录执行 `.\mvnw.cmd test`，在 `frontend` 目录执行 `npm run build`，确认测试与构建通过
- 按本文档步骤可在一台新机器上启动项目
