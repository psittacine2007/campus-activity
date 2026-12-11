-- 成员甲提交给成员乙的活动模块 SQL。
-- 使用前必须先执行 database/users.sql 创建 users 表和默认用户 tom。
-- 本文件可重复执行，不会删除或修改 users 表。

SET NAMES utf8mb4;
USE campus_activity;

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
-- 4. 活动测试数据（甲负责）
-- 共 12 条，覆盖 4 种类别、多个学院以及 upcoming / ongoing / ended。
-- 使用相对时间，重复执行后仍保留三种状态；固定 ID 配合 ON DUPLICATE KEY 防止重复。
-- ============================================================
INSERT INTO activities
(id, title, category, college, image, location, start_time, end_time, description, organizer)
VALUES
(1, '人工智能前沿：从大模型到校园应用', '学术讲座', '计算机学院', '/images/activities/lecture-ai.svg', '图书馆一楼报告厅', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 7 DAY), INTERVAL 2 HOUR), '围绕大模型的基本原理、校园场景应用与可信使用展开，设置现场提问和案例讨论环节。适合对人工智能感兴趣的同学参加。', '计算机学院人工智能协会'),
(2, '国产芯片与嵌入式系统入门分享', '学术讲座', '电子信息学院', '/images/activities/lecture-chip.svg', '工科楼 A203', DATE_ADD(NOW(), INTERVAL 14 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 14 DAY), INTERVAL 2 HOUR), '从芯片结构、嵌入式开发流程到实际项目经验进行介绍，帮助初学者建立软硬件协同的基础认识。', '电子信息学院'),
(3, '往届学长软件工程就业经验分享', '学术讲座', '软件学院', '/images/activities/lecture-career.svg', '线上会议', DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 30 DAY), INTERVAL 2 HOUR), '邀请往届学生分享课程学习、项目积累、实习准备与求职选择。该活动已结束，用于验证结束状态。', '就业指导中心'),
(4, '校园夜跑：一起完成三公里', '文体活动', '体育学院', '/images/activities/sports-run.svg', '西区田径场集合', DATE_ADD(NOW(), INTERVAL 2 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 2 DAY), INTERVAL 2 HOUR), '志愿者带领热身和分组夜跑，提供不同配速小组。请穿着运动鞋并自备饮用水。', '校园跑团'),
(5, '校园篮球友谊赛', '文体活动', '体育学院', '/images/activities/sports-basketball.svg', '东区体育馆', DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 2 HOUR), '以学院为单位开展友好交流赛，现场观众可报名观赛。请提前二十分钟入场并遵守场馆安排。', '校篮球协会'),
(6, '羽毛球新手体验与双打练习', '文体活动', '体育学院', '/images/activities/sports-badminton.svg', '综合体育馆二层', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 5 DAY), INTERVAL 2 HOUR), '面向零基础同学，包含握拍、发球和步伐练习。球拍数量有限，建议自带装备。', '羽毛球社团'),
(7, '图书馆书籍整理志愿服务', '志愿活动', '图书馆', '/images/activities/volunteer-library.svg', '校图书馆服务台', DATE_ADD(NOW(), INTERVAL 3 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 3 DAY), INTERVAL 3 HOUR), '协助完成图书归架、阅览室引导和分类整理。活动结束后可按要求认定志愿服务时长。', '图书馆志愿服务队'),
(8, '社区老人智能手机教学志愿活动', '志愿活动', '软件学院', '/images/activities/volunteer-community.svg', '阳光社区活动中心', DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 10 DAY), INTERVAL 3 HOUR), '一对一帮助社区老人学习视频通话、线上挂号和防诈骗知识。该活动已结束。', '软件学院青年志愿者协会'),
(9, '校园绿地环保巡查与垃圾分类宣传', '志愿活动', '环境学院', '/images/activities/volunteer-environment.svg', '南门广场集合', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 10 DAY), INTERVAL 3 HOUR), '分组开展校园绿地巡查、垃圾分类宣传和环保知识问答，工具由主办方统一提供。', '绿色校园志愿服务队'),
(10, '草坪音乐夜：校园乐队专场', '社团活动', '艺术学院', '/images/activities/club-music.svg', '中心草坪', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 1 DAY), INTERVAL 2 HOUR), '多支校园乐队带来原创与翻唱曲目。请根据天气情况准备坐垫，保持场地整洁。', '大学生艺术团'),
(11, '校园摄影采风：记录建筑与光影', '社团活动', '艺术学院', '/images/activities/club-photo.svg', '老教学楼前集合', DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 90 MINUTE), '由摄影社带队探索校园建筑构图和光影变化，手机或相机均可参加。', '校园摄影社'),
(12, '机器人社团开放日与巡线小车体验', '社团活动', '自动化学院', '/images/activities/club-robot.svg', '创新实验楼 B101', DATE_ADD(NOW(), INTERVAL 21 DAY), DATE_ADD(DATE_ADD(NOW(), INTERVAL 21 DAY), INTERVAL 3 HOUR), '展示社团机器人项目，提供巡线小车搭建和基础编程体验，欢迎零基础同学参加。', '机器人创新协会')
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

-- 给 tom 准备两条演示报名记录，便于直接查看“我的活动”和热门排序。
-- 唯一键 uk_user_activity 保证重复执行不会产生重复报名。
INSERT INTO user_activity (user_id, activity_id, created_at)
SELECT u.id, 10, DATE_SUB(NOW(), INTERVAL 1 DAY) FROM users u WHERE u.username = 'tom'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO user_activity (user_id, activity_id, created_at)
SELECT u.id, 11, DATE_SUB(NOW(), INTERVAL 2 HOUR) FROM users u WHERE u.username = 'tom'
ON DUPLICATE KEY UPDATE user_id = user_id;

