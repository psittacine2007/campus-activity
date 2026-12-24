INSERT INTO users(id, username, password, role, nickname, college, email, phone, bio) VALUES
(1, 'tom', '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6', 'user', '汤姆', '软件工程', 'tom@example.com', '13800138000', '接口测试用户甲'),
(2, 'jerry', '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6', 'user', '杰瑞', '计算机学院', 'jerry@example.com', '13800138001', '接口测试用户乙'),
(3, 'admin', '$2a$10$.gZMl4p/u/3M9eKdcDidmePL4gD9IT91eGloJFj0Ldgt0pPS6ZRf6', 'admin', '管理员', '信息中心', 'admin@example.com', '13800138002', '接口测试管理员');

INSERT INTO activities(id, title, category, college, image, location, start_time, end_time, description, organizer) VALUES
(1, '人工智能前沿讲座', '学术讲座', '计算机学院', '/images/activities/lecture-ai.jpg', '图书馆报告厅', '2099-01-01 19:00:00', '2099-01-01 21:00:00', '用于测试未来活动、搜索与报名。', '计算机学院'),
(2, '校园篮球友谊赛', '文体活动', '体育学院', '/images/activities/sports-basketball.jpg', '东区体育馆', '2020-01-01 14:00:00', '2099-01-02 16:00:00', '用于测试进行中状态与时间冲突。', '校篮球协会'),
(3, '往届就业分享会', '学术讲座', '软件学院', '/images/activities/lecture-career.jpg', '线上会议', '2020-01-01 19:00:00', '2020-01-01 21:00:00', '用于测试已结束活动不能报名。', '就业指导中心'),
(4, '图书馆整理志愿活动', '志愿活动', '图书馆', '/images/activities/volunteer-library.jpg', '校图书馆', '2099-02-01 08:00:00', '2099-02-01 11:00:00', '用于测试热门排序。', '图书馆志愿服务队');
