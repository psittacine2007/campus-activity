# 校园活动平台 · 教室演示包说明

这个包已经包含编译好的后端 jar、前端源码、`node_modules`、前端构建产物和数据库脚本，**到教室后不需要再执行 `npm install`，也不需要 Maven 构建**。

## 环境要求

- Windows，Java 21
- Node.js 18 或更高版本
- MySQL 8，MySQL 服务已启动
- 知道 MySQL 的账号和密码

可以先在命令行确认：

```powershell
java -version
node -v
mysql --version
```

## 首次使用：初始化数据库

1. 把压缩包解压到教室电脑，例如 `D:\campus-activity-classroom`。
2. 确认 MySQL 服务已经启动。
3. 双击 `init-demo-db.bat`。
4. 按提示输入 MySQL 用户名和密码。若直接回车，默认使用 `root / 123456`。
5. 看到 `[OK] database initialized` 即完成。

如果提示找不到 `mysql.exe`，可以用 MySQL Workbench 打开并执行 `database\init.sql`，然后直接进入下一步。

## 启动演示

双击 `start-demo.bat`，按提示再次输入 MySQL 用户名和密码。脚本会启动后端和前端，并自动打开浏览器。

访问地址：

```text
http://localhost:5173
```

测试账号：

| 账号 | 密码 | 角色 |
|---|---|---|
| tom | 123456 | 普通用户 |
| admin | 123456 | 管理员 |

如果浏览器没有自动打开，手动访问上面的地址。

## 如果 MySQL 密码不是 123456

不需要修改文件。直接重新双击脚本，在提示处输入教室电脑的 MySQL 用户名和密码即可。

注意：

- `init-demo-db.bat` 只需要在第一次使用，或想重置活动时间时运行。
- `start-demo.bat` 每次演示前运行。
- 如果提示端口被占用，关闭之前启动的 Java 或 Node 窗口后重试。

## 常见问题

### 页面打开但登录失败

先确认 MySQL 服务在运行，再确认 `init-demo-db.bat` 执行成功；也可以查看 `backend\target\app-err.log` 末尾的错误信息。

### 提示找不到 Java 或 Node

确认 `java -version`、`node -v` 在命令行能执行，且版本满足要求。

### 想通过局域网让另一台电脑访问

在**你自己的笔记本**上运行项目根目录的 `start-dev.ps1`。脚本会打印形如：

```text
http://192.168.x.x:5173
```

让教室电脑连接同一个 WiFi 或手机热点，打开这个地址即可。若打不开，检查 Windows 防火墙是否允许 Node 入站。

## 说明

- 这个包用于课堂演示，前端由 Vite 开发服务器提供，后端读取 MySQL。
- 最终提交的源码包不包含 `node_modules`、`target` 和 `dist`；这个演示包是额外准备的运行版本。
