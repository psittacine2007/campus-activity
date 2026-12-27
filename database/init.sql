-- ============================================================
-- 校园活动发现与个人计划平台 · 数据库初始化脚本
-- 用法：
--   mysql -u root -p --default-character-set=utf8mb4 < database/init.sql
--   或在 mysql 客户端中： source <项目目录>/database/init.sql
--
-- 说明：
--   1. 脚本可重复执行（CREATE IF NOT EXISTS + INSERT ... ON DUPLICATE KEY）
--   2. 执行顺序：users → activities → user_activity → notifications（外键依赖）
--   3. users 由乙负责，activities / user_activity 及活动数据由甲提供
--   4. 活动时间基于执行时的 NOW() 生成，演示前重新执行可恢复三种状态
-- ============================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS campus_activity
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_activity;

-- ============================================================
-- 1. users（乙负责）
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
  id         INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
  username   VARCHAR(50)  NOT NULL UNIQUE     COMMENT '登录名',
  password   VARCHAR(100) NOT NULL            COMMENT 'BCrypt 密文，长度 60',
  role       VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色：user / admin',
  nickname   VARCHAR(50)                      COMMENT '昵称',
  college    VARCHAR(50)                      COMMENT '学院',
  email      VARCHAR(100)                     COMMENT '邮箱',
  phone      VARCHAR(20)                      COMMENT '手机号',
  bio        VARCHAR(255)                     COMMENT '个人简介',
  avatar     MEDIUMTEXT                       COMMENT '头像：URL 或 data:image base64',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 兼容旧库：头像改为 MEDIUMTEXT，支持前端粘贴图片后保存的 base64 数据
ALTER TABLE users MODIFY COLUMN avatar MEDIUMTEXT COMMENT '头像：URL 或 data:image base64';

-- 已有数据库升级：若 users 缺少 role 字段则自动补上（兼容之前执行过 init.sql 的库）
SET @role_column_exists = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = 'campus_activity' AND TABLE_NAME = 'users' AND COLUMN_NAME = 'role'
);
SET @add_role_sql = IF(@role_column_exists = 0,
  'ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''user'' COMMENT ''角色：user / admin'' AFTER password',
  'SELECT 1');
PREPARE add_role_stmt FROM @add_role_sql;
EXECUTE add_role_stmt;
DEALLOCATE PREPARE add_role_stmt;

-- 管理员账号：admin / 123456
INSERT INTO users (username, password, role, nickname, college, email, phone, bio)
VALUES (
  'admin',
  '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6',
  'admin',
  '管理员',
  '信息中心',
  'admin@example.com',
  '13800138002',
  '活动平台管理员'
)
ON DUPLICATE KEY UPDATE username = username;

-- 默认测试账号：tom / 123456
INSERT INTO users (username, password, nickname, college, email, phone, bio)
VALUES (
  'tom',
  '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6',
  '汤姆',
  '软件工程',
  'tom@example.com',
  '13800138000',
  '华东师大软件工程'
)
ON DUPLICATE KEY UPDATE username = username;

-- ============================================================
-- 2. activities（甲负责）
-- ============================================================
CREATE TABLE IF NOT EXISTS activities (
  id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '活动 ID',
  title       VARCHAR(100) NOT NULL          COMMENT '活动标题',
  category    VARCHAR(30)  NOT NULL          COMMENT '活动类别',
  college     VARCHAR(50)                    COMMENT '主办学院',
  image       VARCHAR(255)                   COMMENT '活动图片路径',
  location    VARCHAR(100)                   COMMENT '活动地点',
  start_time  DATETIME NOT NULL              COMMENT '开始时间',
  end_time    DATETIME NOT NULL              COMMENT '结束时间',
  description TEXT                           COMMENT '活动简介',
  organizer   VARCHAR(100)                   COMMENT '主办方',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_activities_time (start_time, end_time),
  INDEX idx_activities_category (category),
  INDEX idx_activities_college (college)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- ============================================================
-- 3. user_activity（甲负责）
-- ============================================================
CREATE TABLE IF NOT EXISTS user_activity (
  id          INT PRIMARY KEY AUTO_INCREMENT COMMENT '报名记录 ID',
  user_id     INT NOT NULL                   COMMENT '用户 ID',
  activity_id INT NOT NULL                   COMMENT '活动 ID',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  UNIQUE KEY uk_user_activity (user_id, activity_id),
  INDEX idx_user_activity_activity (activity_id),
  CONSTRAINT fk_ua_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_ua_activity FOREIGN KEY (activity_id)
    REFERENCES activities(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户报名关系表';

-- ============================================================
-- 4. notifications（站内通知）
-- 管理员改期后通知已报名用户；冲突通知引导用户自行决定取消哪一项报名
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
  id                  INT PRIMARY KEY AUTO_INCREMENT COMMENT '通知 ID',
  user_id             INT NOT NULL                   COMMENT '接收用户 ID',
  type                VARCHAR(32) NOT NULL           COMMENT 'reschedule / reschedule_conflict',
  title               VARCHAR(120) NOT NULL          COMMENT '通知标题',
  content             VARCHAR(500) NOT NULL          COMMENT '通知正文',
  activity_id         INT                            COMMENT '改期活动 ID',
  related_activity_id INT                            COMMENT '冲突的另一活动 ID',
  is_read             TINYINT(1) NOT NULL DEFAULT 0  COMMENT '是否已读',
  created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_notifications_user_read (user_id, is_read, created_at),
  CONSTRAINT fk_notifications_user FOREIGN KEY (user_id)
    REFERENCES users(id) ON DELETE CASCADE,
  CONSTRAINT fk_notifications_activity FOREIGN KEY (activity_id)
    REFERENCES activities(id) ON DELETE SET NULL,
  CONSTRAINT fk_notifications_related_activity FOREIGN KEY (related_activity_id)
    REFERENCES activities(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知表';

-- ============================================================
-- 5. 活动测试数据（甲提供，20 条）
-- 覆盖 4 种类别、多个学院、upcoming / ongoing / ended 三种状态
-- 使用相对时间，重复执行后仍保留三种状态
-- ============================================================
INSERT INTO activities
(id, title, category, college, image, location, start_time, end_time, description, organizer)
VALUES
(1, '人工智能前沿：从大模型到校园应用', '学术讲座', '计算机学院', '/images/activities/lecture-ai.jpg', '图书馆一楼报告厅', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 7 DAY), INTERVAL 2 HOUR), '围绕大模型的基本原理、校园场景应用与可信使用展开，设置现场提问和案例讨论环节。适合对人工智能感兴趣的同学参加。', '计算机学院人工智能协会'),
(2, '国产芯片与嵌入式系统入门分享', '学术讲座', '电子信息学院', '/images/activities/lecture-chip.jpg', '工科楼 A203', DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 14 DAY), INTERVAL 2 HOUR), '从芯片结构、嵌入式开发流程到实际项目经验进行介绍，帮助初学者建立软硬件协同的基础认识。', '电子信息学院'),
(3, '往届学长软件工程就业经验分享', '学术讲座', '软件学院', '/images/activities/lecture-career.jpg', '线上会议', DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 30 DAY), INTERVAL 2 HOUR), '邀请往届学生分享课程学习、项目积累、实习准备与求职选择。该活动已结束，用于验证结束状态。', '就业指导中心'),
(4, '校园夜跑：一起完成三公里', '文体活动', '体育学院', '/images/activities/sports-run.jpg', '西区田径场集合', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 2 HOUR), '志愿者带领热身和分组夜跑，提供不同配速小组。请穿着运动鞋并自备饮用水。', '校园跑团'),
(5, '校园篮球友谊赛', '文体活动', '体育学院', '/images/activities/sports-basketball.jpg', '东区体育馆', DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), '以学院为单位开展友好交流赛，现场观众可报名观赛。请提前二十分钟入场并遵守场馆安排。', '校篮球协会'),
(6, '羽毛球新手体验与双打练习', '文体活动', '体育学院', '/images/activities/sports-badminton.jpg', '综合体育馆二层', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 5 DAY), INTERVAL 2 HOUR), '面向零基础同学，包含握拍、发球和步伐练习。球拍数量有限，建议自带装备。', '羽毛球社团'),
(7, '图书馆书籍整理志愿服务', '志愿活动', '图书馆', '/images/activities/volunteer-library.jpg', '校图书馆服务台', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 3 HOUR), '协助完成图书归架、阅览室引导和分类整理。活动结束后可按要求认定志愿服务时长。', '图书馆志愿服务队'),
(8, '社区老人智能手机教学志愿活动', '志愿活动', '软件学院', '/images/activities/volunteer-community.jpg', '阳光社区活动中心', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 10 DAY), INTERVAL 3 HOUR), '一对一帮助社区老人学习视频通话、线上挂号和防诈骗知识。该活动已结束。', '软件学院青年志愿者协会'),
(9, '校园绿地环保巡查与垃圾分类宣传', '志愿活动', '环境学院', '/images/activities/volunteer-environment.jpg', '南门广场集合', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 10 DAY), INTERVAL 3 HOUR), '分组开展校园绿地巡查、垃圾分类宣传和环保知识问答，工具由主办方统一提供。', '绿色校园志愿服务队'),
(10, '草坪音乐夜：校园乐队专场', '社团活动', '艺术学院', '/images/activities/club-music.jpg', '中心草坪', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 2 HOUR), '多支校园乐队带来原创与翻唱曲目。请根据天气情况准备坐垫，保持场地整洁。', '大学生艺术团'),
(11, '校园摄影采风：记录建筑与光影', '社团活动', '艺术学院', '/images/activities/club-photo.jpg', '老教学楼前集合', DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 90 MINUTE), '由摄影社带队探索校园建筑构图和光影变化，手机或相机均可参加。', '校园摄影社'),
(12, '机器人社团开放日与巡线小车体验', '社团活动', '自动化学院', '/images/activities/club-robot.jpg', '创新实验楼 B101', DATE_ADD(NOW(), INTERVAL 21 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 21 DAY), INTERVAL 3 HOUR), '展示社团机器人项目，提供巡线小车搭建和基础编程体验，欢迎零基础同学参加。', '机器人创新协会'),
(13, '数学建模竞赛校内培训', '学术讲座', '理学院', '/images/activities/lecture-math.jpg', '理科楼 B201', DATE_ADD(NOW(), INTERVAL 4 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 4 DAY), INTERVAL 150 MINUTE), '面向准备参加全国大学生数学建模竞赛的同学，讲解赛题分析、模型选择、论文写作和团队分工，并安排往届优秀论文复盘。', '理学院数学建模协会'),
(14, 'CTF 网络安全攻防入门', '学术讲座', '计算机学院', '/images/activities/lecture-cyber.jpg', '信息安全实验室 A305', DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 8 DAY), INTERVAL 3 HOUR), '从 Web 安全、二进制基础和密码学入门，结合靶场演示常见漏洞与防护思路。适合零基础但对网络安全感兴趣的同学。', '计算机学院网络安全协会'),
(15, '校园足球友谊赛', '文体活动', '体育学院', '/images/activities/sports-soccer.jpg', '东区足球场', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 2 HOUR), '以学院为单位组队进行 8 人制友谊赛，请提前热身、穿运动鞋并自备饮水。', '校足球协会'),
(16, '乒乓球新生挑战赛', '文体活动', '体育学院', '/images/activities/sports-pingpong.jpg', '综合体育馆一层', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 6 DAY), INTERVAL 2 HOUR), '面向新生的乒乓球单打挑战赛，设男子组和女子组，现场提供比赛用球，球拍建议自带。', '乒乓球社团'),
(17, '周末社区支教志愿活动', '志愿活动', '教育学院', '/images/activities/volunteer-teaching.jpg', '阳光社区活动中心', DATE_ADD(NOW(), INTERVAL 9 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 9 DAY), INTERVAL 3 HOUR), '为社区小朋友提供作业辅导、阅读陪伴和趣味科普，报名后可选择教学或助教岗位。', '教育学院青年志愿者协会'),
(18, '流浪动物救助站义工日', '志愿活动', '生命科学学院', '/images/activities/volunteer-animal.jpg', '城南流浪动物救助站', DATE_ADD(NOW(), INTERVAL 12 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 12 DAY), INTERVAL 4 HOUR), '协助救助站清洁犬舍、准备食物、陪伴动物，并宣传领养代替购买。请穿耐脏衣物，听从现场安排。', '生命科学学院动物保护协会'),
(19, '校园辩论赛：AI 时代的独立思考', '社团活动', '人文学院', '/images/activities/club-debate.jpg', '人文楼报告厅', DATE_ADD(NOW(), INTERVAL 15 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 15 DAY), INTERVAL 150 MINUTE), '围绕“AI 时代更需要独立思考吗”展开正反方辩论，设置开篇立论、自由辩论和观众提问环节。', '校辩论社'),
(20, '话剧社年度公演《青春之歌》', '社团活动', '艺术学院', '/images/activities/club-drama.jpg', '大学生活动中心剧场', DATE_ADD(NOW(), INTERVAL 18 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 18 DAY), INTERVAL 3 HOUR), '话剧社年度公演，讲述一群大学生在校园里寻找方向的故事。演出结束后设置演员交流环节。', '大学生话剧社')
ON DUPLICATE KEY UPDATE
  title = VALUES(title),
  category = VALUES(category),
  college = VALUES(college),
  image = VALUES(image),
  location = VALUES(location),
  start_time = VALUES(start_time),
  end_time = VALUES(end_time),
  description = VALUES(description),
  organizer = VALUES(organizer);

-- 给 tom 准备两条演示报名记录，便于查看“我的活动”和热门排序
INSERT INTO user_activity (user_id, activity_id, created_at)
SELECT u.id, 10, DATE_SUB(NOW(), INTERVAL 1 DAY) FROM users u WHERE u.username = 'tom'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO user_activity (user_id, activity_id, created_at)
SELECT u.id, 11, DATE_SUB(NOW(), INTERVAL 2 HOUR) FROM users u WHERE u.username = 'tom'
ON DUPLICATE KEY UPDATE user_id = user_id;

-- ============================================================
-- 5. 执行结果自检
-- ============================================================
SELECT 'users' AS table_name, COUNT(*) AS rows_count FROM users
UNION ALL
SELECT 'activities', COUNT(*) FROM activities
UNION ALL
SELECT 'user_activity', COUNT(*) FROM user_activity;

-- 演示前检查三种状态是否都有数据
SELECT
  SUM(CASE WHEN start_time > NOW() THEN 1 ELSE 0 END) AS upcoming_count,
  SUM(CASE WHEN start_time <= NOW() AND end_time > NOW() THEN 1 ELSE 0 END) AS ongoing_count,
  SUM(CASE WHEN end_time <= NOW() THEN 1 ELSE 0 END) AS ended_count
FROM activities;
