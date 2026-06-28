-- 财务系统数据库建表脚本
-- Database: financialSystem

CREATE DATABASE IF NOT EXISTS `financialSystem` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `financialSystem`;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `user_id`    INT          NOT NULL AUTO_INCREMENT COMMENT '用户id',
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`   VARCHAR(100) NOT NULL COMMENT '密码',
    `real_name`  VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `phone`      VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`      VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role`       VARCHAR(20)  DEFAULT NULL COMMENT '岗位',
    `status`     INT          DEFAULT 1 COMMENT '状态(1启用 0禁用)',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 支出表
DROP TABLE IF EXISTS `financial_expense`;
CREATE TABLE `financial_expense` (
    `expense_id`     INT          NOT NULL AUTO_INCREMENT COMMENT '支出单号',
    `user_id`        INT          NOT NULL COMMENT '用户id',
    `expense_amount` DECIMAL(10,2) NOT NULL COMMENT '支出金额',
    `expense_type`   VARCHAR(50)  DEFAULT NULL COMMENT '支出类型',
    `pay_way`        VARCHAR(50)  DEFAULT NULL COMMENT '支付方式',
    `expense_time`   DATETIME     DEFAULT NULL COMMENT '支出时间',
    `remark`         VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`expense_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支出表';

-- 收入表
DROP TABLE IF EXISTS `financial_income`;
CREATE TABLE `financial_income` (
    `income_id`      INT           NOT NULL AUTO_INCREMENT COMMENT '收入单号',
    `user_id`        INT           NOT NULL COMMENT '用户id',
    `income_amount`  DECIMAL(10,2) NOT NULL COMMENT '收入金额',
    `income_type`    VARCHAR(50)   DEFAULT NULL COMMENT '收入类型',
    `income_source`  VARCHAR(100)  DEFAULT NULL COMMENT '收入来源',
    `income_time`    DATETIME      DEFAULT NULL COMMENT '收入时间',
    `remark`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
    `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`income_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收入表';
