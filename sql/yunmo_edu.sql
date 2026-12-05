-- ============================================================
-- YunMo Edu · 云墨教务运营平台 数据库初始化脚本 (MySQL 8.0+)
-- 默认库名: yunmo_edu
-- 默认管理员账号: admin / 123456
-- ============================================================

CREATE DATABASE IF NOT EXISTS `yunmo_edu`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `yunmo_edu`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1. 部门表
DROP TABLE IF EXISTS `dept`;
CREATE TABLE `dept` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name`        VARCHAR(20)  NOT NULL COMMENT '部门名称（唯一）',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dept_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='组织部门表';

-- 2. 员工表
DROP TABLE IF EXISTS `emp`;
CREATE TABLE `emp` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `username`    VARCHAR(30)  NOT NULL COMMENT '登录用户名（唯一）',
  `password`    VARCHAR(64)  NOT NULL DEFAULT '123456' COMMENT '登录密码',
  `name`        VARCHAR(20)  NOT NULL COMMENT '员工姓名',
  `gender`      TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '性别: 1男 2女',
  `phone`       CHAR(11)     NOT NULL COMMENT '手机号（唯一）',
  `job`         TINYINT UNSIGNED DEFAULT NULL COMMENT '职位: 1班主任 2讲师 3学工主管 4教研主管 5咨询师',
  `salary`      INT UNSIGNED DEFAULT NULL COMMENT '月薪（元）',
  `image`       VARCHAR(300) DEFAULT NULL COMMENT '头像 URL（OSS）',
  `entry_date`  DATE         DEFAULT NULL COMMENT '入职日期',
  `dept_id`     INT UNSIGNED DEFAULT NULL COMMENT '所属部门 ID',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_emp_username` (`username`),
  UNIQUE KEY `uk_emp_phone` (`phone`),
  KEY `idx_emp_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教职工信息表';

-- 3. 员工工作经历表（与 emp 一对多）
DROP TABLE IF EXISTS `emp_expr`;
CREATE TABLE `emp_expr` (
  `id`      INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `emp_id`  INT UNSIGNED NOT NULL COMMENT '关联员工 ID',
  `begin`   DATE         DEFAULT NULL COMMENT '开始日期',
  `end`     DATE         DEFAULT NULL COMMENT '结束日期',
  `company` VARCHAR(80)  DEFAULT NULL COMMENT '公司名称',
  `job`     VARCHAR(50)  DEFAULT NULL COMMENT '担任职位',
  PRIMARY KEY (`id`),
  KEY `idx_emp_expr_emp_id` (`emp_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工工作经历表';

-- 4. 员工业务变更日志表（独立事务 REQUIRES_NEW 写入）
DROP TABLE IF EXISTS `emp_log`;
CREATE TABLE `emp_log` (
  `id`           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `operate_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `info`         VARCHAR(2000) DEFAULT NULL COMMENT '业务变更详情',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工业务变更日志表';

-- 5. 班级表
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz` (
  `id`          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name`        VARCHAR(50)  NOT NULL COMMENT '班级名称（唯一）',
  `room`        VARCHAR(30)  DEFAULT NULL COMMENT '授课教室',
  `begin_date`  DATE         NOT NULL COMMENT '开班日期',
  `end_date`    DATE         NOT NULL COMMENT '结课日期',
  `master_id`   INT UNSIGNED DEFAULT NULL COMMENT '班主任（员工 ID）',
  `subject`     TINYINT UNSIGNED NOT NULL COMMENT '学科方向: 1Java 2前端 3大数据 4Python/AI 5Go 6测试',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_clazz_name` (`name`),
  KEY `idx_clazz_master_id` (`master_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教学班级表';

-- 6. 学员表
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
  `id`              INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name`            VARCHAR(20)  NOT NULL COMMENT '学员姓名',
  `no`              VARCHAR(20)  NOT NULL COMMENT '学号（唯一）',
  `gender`          TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '性别: 1男 2女',
  `phone`           VARCHAR(11)  NOT NULL COMMENT '手机号（唯一）',
  `id_card`         CHAR(18)     NOT NULL COMMENT '身份证号（唯一）',
  `is_college`      TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT '是否院校学员: 1是 0否',
  `address`         VARCHAR(150) DEFAULT NULL COMMENT '联系地址',
  `degree`          TINYINT UNSIGNED DEFAULT 4 COMMENT '学历: 1初中 2高中 3大专 4本科 5硕士 6博士',
  `graduation_date` DATE         DEFAULT NULL COMMENT '毕业日期',
  `clazz_id`        INT UNSIGNED DEFAULT NULL COMMENT '所属班级 ID',
  `violation_count` TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '违纪次数',
  `violation_score` SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '累计违纪扣分',
  `create_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_no` (`no`),
  UNIQUE KEY `uk_student_phone` (`phone`),
  UNIQUE KEY `uk_student_id_card` (`id_card`),
  KEY `idx_student_clazz_id` (`clazz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在籍学员表';

-- 7. AOP 操作审计日志表
DROP TABLE IF EXISTS `operate_log`;
CREATE TABLE `operate_log` (
  `id`              INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `operate_emp_id`  INT UNSIGNED DEFAULT NULL COMMENT '操作人 ID',
  `operate_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `class_name`      VARCHAR(150) DEFAULT NULL COMMENT '控制器全类名',
  `method_name`     VARCHAR(60)  DEFAULT NULL COMMENT '方法名',
  `method_params`   VARCHAR(2000) DEFAULT NULL COMMENT '方法入参 JSON',
  `return_value`    VARCHAR(2000) DEFAULT NULL COMMENT '返回结果 JSON',
  `cost_time`       INT UNSIGNED DEFAULT NULL COMMENT '执行耗时（ms）',
  PRIMARY KEY (`id`),
  KEY `idx_operate_log_time` (`operate_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AOP 操作审计日志表';

-- ============================================================
-- 初始化演示数据
-- ============================================================

INSERT INTO `dept` (`id`, `name`) VALUES
  (1, '教研中心'),
  (2, '学工运营部'),
  (3, '招生咨询部'),
  (4, '就业发展部'),
  (5, '综合行政部');

INSERT INTO `emp` (`id`, `username`, `password`, `name`, `gender`, `phone`, `job`, `salary`, `entry_date`, `dept_id`) VALUES
  (1, 'admin',    '123456', '林知远', 1, '13800138001', 4, 18500, '2024-03-01', 1),
  (2, 'chenmo',   '123456', '陈墨',   1, '13800138002', 2, 15200, '2024-06-15', 1),
  (3, 'suwan',    '123456', '苏晚晴', 2, '13800138003', 1, 11200, '2024-09-10', 2),
  (4, 'zhouhang', '123456', '周行知', 1, '13800138004', 2, 16000, '2025-01-08', 1),
  (5, 'xuyu',     '123456', '许语桐', 2, '13800138005', 3, 13800, '2025-02-20', 2),
  (6, 'guojing',  '123456', '郭景澄', 1, '13800138006', 5, 10500, '2025-05-12', 3),
  (7, 'shenyi',   '123456', '沈依琳', 2, '13800138007', 1, 11800, '2025-07-01', 2),
  (8, 'heming',   '123456', '何明轩', 1, '13800138008', 5,  9800, '2025-09-18', 4);

INSERT INTO `emp_expr` (`emp_id`, `begin`, `end`, `company`, `job`) VALUES
  (1, '2020-07-01', '2024-02-20', '星辰云科技', '高级后端架构师'),
  (2, '2021-04-01', '2024-05-30', '极光数科',   'Java 技术专家');

INSERT INTO `clazz` (`id`, `name`, `room`, `begin_date`, `end_date`, `master_id`, `subject`) VALUES
  (1, '2026 秋季 Java 全栈精英 01 期', '云墨楼 A-302', '2026-09-01', '2027-02-28', 3, 1),
  (2, '2026 前端架构与工程化 02 期',   '云墨楼 B-205', '2026-10-10', '2027-03-15', 7, 2),
  (3, '2026 Python 与 AI 应用实战班',  '云墨楼 A-401', '2026-12-20', '2027-05-20', 3, 4),
  (4, '2026 春季 Go 云原生特训营',     '云墨楼 C-108', '2026-03-01', '2026-08-30', 7, 5);

INSERT INTO `student` (`id`, `name`, `no`, `gender`, `phone`, `id_card`, `is_college`, `address`, `degree`, `graduation_date`, `clazz_id`, `violation_count`, `violation_score`) VALUES
  (1, '陆子昂', 'YM20260901', 1, '13911002201', '310104200105121234', 1, '上海市徐汇区漕河泾', 4, '2026-06-30', 1, 0, 0),
  (2, '温若溪', 'YM20260902', 2, '13911002202', '330106200208194521', 1, '浙江省杭州市西湖区', 5, '2026-06-30', 1, 0, 0),
  (3, '顾景明', 'YM20260903', 1, '13911002203', '320102200011033318', 0, '江苏省南京市鼓楼区', 3, '2023-06-30', 1, 1, 2),
  (4, '唐诗语', 'YM20261001', 2, '13911002204', '440305200203218824', 1, '广东省深圳市南山区', 4, '2026-06-30', 2, 0, 0),
  (5, '宋泽宇', 'YM20261002', 1, '13911002205', '110108200107154410', 1, '北京市海淀区中关村', 4, '2025-06-30', 2, 2, 5),
  (6, '江清韵', 'YM20261201', 2, '13911002206', '510107200304116629', 1, '四川省成都市武侯区', 5, '2027-06-30', 3, 0, 0),
  (7, '梁嘉禾', 'YM20260301', 1, '13911002207', '420106199912082217', 0, '湖北省武汉市武昌区', 3, '2022-06-30', 4, 0, 0);

SET FOREIGN_KEY_CHECKS = 1;
