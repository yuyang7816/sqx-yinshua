/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80409
 Source Host           : localhost:3306
 Source Schema         : xiangcexiufu

 Target Server Type    : MySQL
 Target Server Version : 80409
 File Encoding         : 65001

 Date: 13/11/2026 10:02:38
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for address
-- ----------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '地址id',
  `consignee` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '收货人',
  `create_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '详细地址',
  `mobile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '电话',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `is_default` int(0) NULL DEFAULT NULL COMMENT '是否默认地址',
  `provinces` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '省市区',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 144 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of address
-- ----------------------------

-- ----------------------------
-- Table structure for adverti
-- ----------------------------
DROP TABLE IF EXISTS `adverti`;
CREATE TABLE `adverti`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '广告id',
  `create_at` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `img_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片路径',
  `link_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '页面路由',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '广告' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of adverti
-- ----------------------------
INSERT INTO `adverti` VALUES (1, '2023-10-25 13:32:46', 'https://ysx.xianmxkj.com/file/uploadPath/2023/10/25/27c0c47503d0b557138ec79888683d19.png', '/pages/index/mian');

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `android_wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `create_at` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `des` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `ios_version` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `ios_wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `method` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `version` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `wgt_url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'app升级' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of app
-- ----------------------------
INSERT INTO `app` VALUES (5, 'https://www.pgyer.com/hb2v', '2020-07-20 18:35:00', '升级', NULL, '', 'false', '1.1', 'https://www.pgyer.com/hb2v');
INSERT INTO `app` VALUES (6, '6', '2023-07-18 10:19:35', '6', '6', '6', 'false', '6', '6rrr66');

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `image_url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图片地址',
  `classify` int(0) NULL DEFAULT NULL COMMENT '分类1banner图 2金刚区分类 9境外banner',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '跳转地址 ',
  `sort` int(0) NULL DEFAULT NULL COMMENT '顺序',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '描述',
  `state` int(0) NULL DEFAULT NULL COMMENT '状态1正常 2隐藏',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = 'banner' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner
-- ----------------------------
INSERT INTO `banner` VALUES (1, '', 'https://tu.mianyazuju.com/2025/12/17/1bdf176f-2c6a-4372-8201-fcd0593dcef4.png', 1, 'https://ly2.xianmaxiong.com/', 1, '23123', 1, '2025-07-18 15:38:36', '2025-12-17 16:31:26');
INSERT INTO `banner` VALUES (2, '', 'https://xianyu.xianmaxiong.com/file/uploadPath/2025/08/14/5d1e3d3c1abe6194a14b8db3cb0f891c.png', 9, '1', 1, '123', 1, '2025-08-14 18:03:07', NULL);
INSERT INTO `banner` VALUES (3, '', 'https://tu.mianyazuju.com/2025/12/17/aebe8a24-c92a-4b4c-98e4-e5a4a5991c40.jpg', 1, 'https://ly2.xianmaxiong.com/', 2, '1', 1, '2025-11-10 14:40:38', '2025-12-17 16:31:41');
INSERT INTO `banner` VALUES (4, '', 'https://tu.mianyazuju.com/2025/12/17/0fe8001d-38f6-4582-bb88-90effd786d0c.png', 2, '/pages/index/category?name=周边路线', 1, '周边路线', 1, '2025-11-17 11:27:38', '2025-12-17 16:31:58');
INSERT INTO `banner` VALUES (5, '', 'https://tu.mianyazuju.com/2025/12/17/1199e533-a8dd-4b33-8785-a1cbbaac2670.png', 2, '/pages/index/category?name=境内精品', 2, '境内精品', 1, '2025-11-17 11:28:04', '2025-12-17 16:32:09');
INSERT INTO `banner` VALUES (6, '', 'https://tu.mianyazuju.com/2025/12/17/ab9acb54-7504-43b6-a676-fe618dac29d1.png', 2, '/pages/index/category?name=全球精品', 3, '全球精品', 1, '2025-11-17 11:28:37', '2025-12-17 16:32:55');
INSERT INTO `banner` VALUES (7, '', 'https://tu.mianyazuju.com/2025/12/17/4cfa9a4b-8dae-4b2a-a287-e52e23123522.png', 2, '/pages/index/category?name=清凉云贵', 4, '清凉云贵', 1, '2025-11-17 11:28:52', '2025-12-17 16:33:08');
INSERT INTO `banner` VALUES (8, '', 'https://tu.mianyazuju.com/2025/12/17/826e64fc-9143-439f-b69b-2ac350fc437e.png', 2, '/pages/index/category?name=奇域大西北', 5, '奇域大西北', 1, '2025-11-17 11:29:16', '2025-12-17 16:33:19');
INSERT INTO `banner` VALUES (9, '', 'https://tu.mianyazuju.com/2025/12/17/946e3b55-c019-476a-93bf-d0724a789520.png', 2, '/pages/index/category?name=出境游', 6, '出境游', 1, '2025-11-17 11:29:35', '2025-12-17 16:33:31');
INSERT INTO `banner` VALUES (10, '', 'https://tu.mianyazuju.com/2025/12/17/fc308b8a-e9ab-48aa-810d-34fd9a31d69d.png', 2, '/pages/index/category?name=团队定制', 7, '团队定制', 1, '2025-11-17 11:30:17', '2025-12-17 16:33:41');
INSERT INTO `banner` VALUES (11, '', 'https://tu.mianyazuju.com/2025/12/17/ac91076c-b047-4c49-8da9-99d3a67692f1.png', 2, '/pages/index/category?name=小众轻奢', 8, '小众轻奢', 1, '2025-11-17 11:30:56', '2025-12-17 16:33:51');
INSERT INTO `banner` VALUES (12, '', 'https://tu.mianyazuju.com/2025/12/17/0642655a-9101-4868-a17e-a08d52dd68d4.png', 2, '/pages/index/category?name=品质徒步', 9, '品质徒步', 1, '2025-11-17 11:31:14', '2025-12-17 16:34:01');
INSERT INTO `banner` VALUES (13, '', 'https://tu.mianyazuju.com/2025/12/17/37cb4502-4b7f-46b7-9a59-4bca91838361.png', 2, '/pages/index/category?name=暑期亲子', 10, '暑期亲子', 1, '2025-11-17 11:31:35', '2025-12-17 16:34:12');
INSERT INTO `banner` VALUES (14, '', 'https://tcxx.xianmaxiong.com/file/uploadPath/2025/11/17/a914d1e1e79e4132a6c4bd758142d042.png', 5, NULL, 1, NULL, 2, '2025-11-17 13:18:48', '2025-11-26 15:24:09');
INSERT INTO `banner` VALUES (15, '', 'https://tcxx.xianmaxiong.com/file/uploadPath/2025/11/17/f511b8ae1fe0893dfd8aa4cc610bbbe5.png', 3, NULL, NULL, NULL, 2, '2025-11-17 13:19:13', '2025-11-26 15:24:09');
INSERT INTO `banner` VALUES (16, '', 'https://tu.mianyazuju.com/2026/01/06/1ed7855f-f9e1-4f14-ae4d-d1963db09855.png', 7, NULL, NULL, NULL, 1, '2026-01-06 17:15:59', '2026-01-06 17:27:14');

-- ----------------------------
-- Table structure for banner_tour
-- ----------------------------
DROP TABLE IF EXISTS `banner_tour`;
CREATE TABLE `banner_tour`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `banner_id` bigint(0) NOT NULL COMMENT 'banner id',
  `tour_id` bigint(0) NULL DEFAULT NULL COMMENT '旅游ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of banner_tour
-- ----------------------------
INSERT INTO `banner_tour` VALUES (1, 5, 26);
INSERT INTO `banner_tour` VALUES (2, 5, 27);
INSERT INTO `banner_tour` VALUES (5, 5, 41);
INSERT INTO `banner_tour` VALUES (6, 4, 26);
INSERT INTO `banner_tour` VALUES (7, 4, 27);

-- ----------------------------
-- Table structure for breach_policy
-- ----------------------------
DROP TABLE IF EXISTS `breach_policy`;
CREATE TABLE `breach_policy`  (
  `id` bigint(0) NOT NULL COMMENT 'id',
  `days` int(0) NOT NULL COMMENT '天数',
  `times` time(0) NOT NULL COMMENT '时间',
  `rule` tinyint(1) NULL DEFAULT NULL COMMENT '1=之前 2=之后',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '违约金(0.1=10%)',
  `type` tinyint(1) NULL DEFAULT NULL COMMENT '1=用户 2=商家',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '违约规则' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of breach_policy
-- ----------------------------
INSERT INTO `breach_policy` VALUES (1, 7, '00:00:00', 1, 0.30, 1, '2025-12-18 16:13:15', NULL);
INSERT INTO `breach_policy` VALUES (2, 4, '00:00:00', 1, 0.60, 1, '2025-12-18 16:14:04', NULL);
INSERT INTO `breach_policy` VALUES (3, 1, '00:00:00', 1, 0.80, 1, '2025-12-18 16:14:26', NULL);
INSERT INTO `breach_policy` VALUES (4, 1, '00:00:00', 2, 1.00, 1, '2025-12-18 16:14:47', NULL);
INSERT INTO `breach_policy` VALUES (5, 7, '00:00:00', 1, 0.10, 2, '2025-12-18 16:15:30', '2026-01-06 16:47:44');
INSERT INTO `breach_policy` VALUES (6, 4, '00:00:00', 1, 0.20, 2, '2025-12-18 16:15:46', '2026-01-06 16:47:36');
INSERT INTO `breach_policy` VALUES (7, 1, '00:00:00', 1, 0.30, 2, '2025-12-18 16:16:03', '2026-01-06 16:47:29');
INSERT INTO `breach_policy` VALUES (8, 1, '00:00:00', 2, 0.40, 2, '2025-12-18 16:16:25', '2026-01-06 16:47:21');

-- ----------------------------
-- Table structure for cancel_account
-- ----------------------------
DROP TABLE IF EXISTS `cancel_account`;
CREATE TABLE `cancel_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `status` int(0) NOT NULL COMMENT '状态: 1申请中 2已注销 3撤销申请',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户注销申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cancel_account
-- ----------------------------

-- ----------------------------
-- Table structure for cash_out
-- ----------------------------
DROP TABLE IF EXISTS `cash_out`;
CREATE TABLE `cash_out`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '申请提现id',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '提现金额',
  `out_flag` int(0) NULL DEFAULT NULL COMMENT '是否转账',
  `out_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '转账时间',
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `state` int(0) NULL DEFAULT NULL COMMENT '状态 0待转账 1成功 -1退款',
  `refund` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '退款原因',
  `classify` int(0) NULL DEFAULT NULL COMMENT '提现方式 1支付宝 2微信',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '申请时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 25 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cash_out
-- ----------------------------

-- ----------------------------
-- Table structure for cash_out_account
-- ----------------------------
DROP TABLE IF EXISTS `cash_out_account`;
CREATE TABLE `cash_out_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `type` tinyint(1) NULL DEFAULT NULL COMMENT '账户类型 1支付宝 2微信',
  `account_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户账号',
  `account_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户名称',
  `status` tinyint(1) NULL DEFAULT NULL COMMENT '状态 1启用 2禁用',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cash_out_account
-- ----------------------------

-- ----------------------------
-- Table structure for chat_content
-- ----------------------------
DROP TABLE IF EXISTS `chat_content`;
CREATE TABLE `chat_content`  (
  `chat_content_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天内容id',
  `chat_conversation_id` int(0) NULL DEFAULT NULL COMMENT '聊天会话id',
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `message_type` int(0) NULL DEFAULT NULL COMMENT '类型 1文字 2图片 3语音',
  `width` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片宽度',
  `height` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片高度',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '发送用户id',
  `status` int(0) NULL DEFAULT NULL COMMENT '0未读 1已读',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '发送时间',
  `voice_length` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天内容' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_content
-- ----------------------------

-- ----------------------------
-- Table structure for chat_conversation
-- ----------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation`  (
  `chat_conversation_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天会话id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '发送用户id',
  `focused_user_id` int(0) NULL DEFAULT NULL COMMENT '接受用户id',
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '状态',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `is_send_msg` int(0) NULL DEFAULT NULL,
  `is_wx_msg` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`chat_conversation_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_conversation
-- ----------------------------

-- ----------------------------
-- Table structure for chats
-- ----------------------------
DROP TABLE IF EXISTS `chats`;
CREATE TABLE `chats`  (
  `chat_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '会话id',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `user_count` int(0) NULL DEFAULT 0 COMMENT '用户未读条数',
  `user_count2` int(0) NULL DEFAULT 0 COMMENT '好友未读条数',
  `user_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户头像',
  `user_head2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '好友头像',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(0) NULL DEFAULT NULL COMMENT '好友id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户昵称',
  `user_name2` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '好友昵称',
  `store_count` int(0) NULL DEFAULT 0 COMMENT '后台未读条数',
  `store_head` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '后台头像',
  `store_id` bigint(0) NULL DEFAULT NULL COMMENT '总后台id(总后台传0',
  `store_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '商户昵称',
  PRIMARY KEY (`chat_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats
-- ----------------------------

-- ----------------------------
-- Table structure for chats_content
-- ----------------------------
DROP TABLE IF EXISTS `chats_content`;
CREATE TABLE `chats_content`  (
  `chat_content_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '会话内容id',
  `chat_id` bigint(0) NULL DEFAULT NULL COMMENT '会话Id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '聊天内容',
  `create_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `send_type` bigint(0) NULL DEFAULT NULL COMMENT '消息来源（1用户消息 2好友消息）',
  `status` int(0) NULL DEFAULT 1 COMMENT '是否已读(1未读 2已读)',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型（1文字 2图片 3链接）',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(0) NULL DEFAULT NULL COMMENT '好友id',
  `store_id` bigint(0) NULL DEFAULT NULL COMMENT '后台id（总后台传0）',
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '聊天会话内容' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chats_content
-- ----------------------------

-- ----------------------------
-- Table structure for common_info
-- ----------------------------
DROP TABLE IF EXISTS `common_info`;
CREATE TABLE `common_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '配置文件id',
  `create_at` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `max` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `min` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '配置文件名称',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '值',
  `condition_from` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 895 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of common_info
-- ----------------------------
INSERT INTO `common_info` VALUES (1, '2023-07-18 09:40:54', NULL, '客服二维码', 1, '', 'xitong');
INSERT INTO `common_info` VALUES (6, '2020-07-09 17:59:45', NULL, '微信公众号APPID	', 5, '', 'weixin');
INSERT INTO `common_info` VALUES (7, '2021-03-15 21:16:30', NULL, '短信签名', 6, '', 'duanxin');
INSERT INTO `common_info` VALUES (16, '2020-02-25 20:43:38', NULL, '微信公众号秘钥	', 21, '', 'weixin');
INSERT INTO `common_info` VALUES (17, '2020-02-25 20:43:59', NULL, '公众号Token', 16, '', 'weixin');
INSERT INTO `common_info` VALUES (18, '2020-02-25 20:44:15', NULL, '公众号EncodingAESKey	', 17, '', 'weixin');
INSERT INTO `common_info` VALUES (20, '2023-07-17 15:26:13', NULL, '后台管理平台域名配置	', 20, '', 'xitong');
INSERT INTO `common_info` VALUES (21, '2023-07-07 13:32:18', NULL, 'h5服务域名配置	', 19, '', 'xitong');
INSERT INTO `common_info` VALUES (22, '2020-07-27 15:17:00', NULL, '短信服务商（1 腾讯云  2阿里云  3短信宝）', 79, '', 'duanxin');
INSERT INTO `common_info` VALUES (23, '2026-03-26 17:52:50', NULL, '后台服务名称 后台管理', 12, '', 'xitong');
INSERT INTO `common_info` VALUES (27, '2020-03-09 20:46:10', NULL, '通用APP下载地址	', 25, '', 'xitong');
INSERT INTO `common_info` VALUES (33, '2021-03-15 21:19:27', NULL, '腾讯云短信clientId	', 31, '', 'duanxin');
INSERT INTO `common_info` VALUES (34, '2020-03-28 00:47:00', NULL, '腾讯云短信clientSecret	', 32, '', 'duanxin');
INSERT INTO `common_info` VALUES (44, '2022-03-10 20:38:21', NULL, '客服微信号', 44, '', 'xitong');
INSERT INTO `common_info` VALUES (47, '2022-01-22 20:52:42', NULL, '微信小程序APPID', 45, '', 'weixin');
INSERT INTO `common_info` VALUES (48, '2022-01-22 20:52:48', NULL, '微信小程序秘钥', 46, '', 'weixin');
INSERT INTO `common_info` VALUES (51, '2020-03-29 00:21:00', NULL, '分享安卓下载地址', 49, '', 'xitong');
INSERT INTO `common_info` VALUES (52, '2020-03-29 00:21:00', NULL, '分享苹果下载地址', 50, '', 'xitong');
INSERT INTO `common_info` VALUES (58, '2020-03-29 00:21:00', NULL, '开启微信登录', 53, '', 'kaiguan');
INSERT INTO `common_info` VALUES (69, '2020-06-04 16:34:00', NULL, 'APP消息推送PushAppKey', 60, '', 'push');
INSERT INTO `common_info` VALUES (70, '2020-06-04 16:34:00', NULL, 'APP消息推送PushAppId', 61, '', 'push');
INSERT INTO `common_info` VALUES (71, '2020-06-04 16:34:00', NULL, 'APP消息推送PushMasterSecret', 62, '', 'push');
INSERT INTO `common_info` VALUES (72, '2020-06-04 16:34:00', NULL, '企业支付宝APPID', 63, '', 'zhifubao');
INSERT INTO `common_info` VALUES (73, '2020-06-04 16:34:00', NULL, '企业支付宝公钥', 64, '', 'zhifubaos');
INSERT INTO `common_info` VALUES (74, '2020-06-04 16:34:00', NULL, '企业支付宝商户秘钥', 65, '', 'zhifubao');
INSERT INTO `common_info` VALUES (77, '2021-03-15 21:22:30', NULL, '文件上传阿里云Endpoint', 68, '', 'oss');
INSERT INTO `common_info` VALUES (78, '2021-03-15 21:22:38', NULL, '文件上传阿里云账号accessKeyId', 69, '', 'oss');
INSERT INTO `common_info` VALUES (79, '2021-03-15 21:22:46', NULL, '文件上传阿里云账号accessKeySecret', 70, '', 'oss');
INSERT INTO `common_info` VALUES (80, '2021-03-15 21:22:53', NULL, '文件上传阿里云Bucket名称', 71, '', 'oss');
INSERT INTO `common_info` VALUES (81, '2021-03-15 21:23:00', NULL, '文件上传阿里云Bucket域名', 72, '', 'oss');
INSERT INTO `common_info` VALUES (83, '2020-07-27 15:17:00', NULL, '微信APPappId', 74, '', 'weixin');
INSERT INTO `common_info` VALUES (84, '2020-07-27 15:17:00', NULL, '微信商户key', 75, '', 'weixins');
INSERT INTO `common_info` VALUES (85, '2020-07-27 15:17:00', NULL, '微信商户号mchId', 76, '', 'weixin');
INSERT INTO `common_info` VALUES (96, '2020-07-27 15:17:00', NULL, '阿里云登陆或注册模板code（开启阿里云短信必须配置）', 80, '', 'duanxin');
INSERT INTO `common_info` VALUES (97, '2020-07-27 15:17:00', NULL, '阿里云找回密码模板code（开启阿里云短信必须配置）', 81, '', 'duanxin');
INSERT INTO `common_info` VALUES (98, '2020-07-27 15:17:00', NULL, '阿里云绑定手机号模板code（开启阿里云短信必须配置）', 82, '', 'duanxin');
INSERT INTO `common_info` VALUES (99, '2020-07-27 15:17:00', NULL, '阿里云短信accessKeyId', 83, '', 'duanxin');
INSERT INTO `common_info` VALUES (100, '2020-07-27 15:17:00', NULL, '阿里云短信accessSecret', 84, '', 'duanxin');
INSERT INTO `common_info` VALUES (102, '2022-04-21 19:40:07', NULL, '转账方式 1支付宝证书  2支付宝秘钥 3手动', 98, '', 'zhifubao');
INSERT INTO `common_info` VALUES (108, '2023-07-14 16:40:21', NULL, '公众号是否自动登录', 108, '', 'kaiguans');
INSERT INTO `common_info` VALUES (118, '2020-07-27 15:17:00', NULL, '邀请推广内容', 101, '', 'xitongs');
INSERT INTO `common_info` VALUES (120, '2020-07-27 15:17:00', NULL, '邀请微信分享内容', 103, '', 'xitongs');
INSERT INTO `common_info` VALUES (130, '2020-11-04 10:31:40', NULL, '提现最低额度', 112, '', 'fuwufei');
INSERT INTO `common_info` VALUES (134, '2023-07-07 15:28:39', NULL, '海报邀请语', 116, '', 'xitong');
INSERT INTO `common_info` VALUES (154, '2023-07-18 10:03:34', NULL, '是否开启APP微信分享', 136, '', 'kaiguan');
INSERT INTO `common_info` VALUES (159, '2021-11-02 14:53:27', NULL, 'H5推广是否分享APP下载页面', 141, '', 'kaiguan');
INSERT INTO `common_info` VALUES (170, '2022-03-17 18:03:01', NULL, '提现手续费（用户提现时候的手续费，可以作为平台服务费使用，设置0.3就是百分之30，举例提现100服务费30，到账70）', 152, '', 'fuwufei');
INSERT INTO `common_info` VALUES (171, '2021-09-06 16:19:51', NULL, '最高提现金额', 153, '', 'fuwufei');
INSERT INTO `common_info` VALUES (182, '2022-03-20 15:06:28', NULL, '短信宝用户名', 164, '', 'duanxin');
INSERT INTO `common_info` VALUES (183, '2022-03-20 15:06:40', NULL, '短信宝密码', 165, '', 'duanxin');
INSERT INTO `common_info` VALUES (200, '2021-07-19 11:32:12', NULL, '帮助中心', 175, '', 'xieyi');
INSERT INTO `common_info` VALUES (201, '2022-04-18 14:05:03', NULL, '隐私政策', 176, '', 'xieyi');
INSERT INTO `common_info` VALUES (202, '2021-08-14 19:09:54', NULL, '注册协议', 177, '', 'xieyi');
INSERT INTO `common_info` VALUES (203, '2021-08-14 19:09:54', NULL, '关于我们', 187, '', 'xieyi');
INSERT INTO `common_info` VALUES (204, '2023-07-18 09:36:04', NULL, '登录是否获取手机号', 188, '', 'kaiguan');
INSERT INTO `common_info` VALUES (217, '2020-07-27 15:17:00', NULL, '腾讯地图key', 217, '', 'xitong');
INSERT INTO `common_info` VALUES (234, '2020-11-04 10:31:40', NULL, '上传方式 1阿里云oss  2本地', 234, '', 'oss');
INSERT INTO `common_info` VALUES (236, '2020-11-04 10:31:40', NULL, '退款微信通知', 236, '', 'weixin');
INSERT INTO `common_info` VALUES (240, '2020-11-04 10:31:40', NULL, '微信消息通知模版', 240, '', 'weixin');
INSERT INTO `common_info` VALUES (241, '2020-11-04 10:31:40', NULL, '超时几分钟短信通知', 241, '', 'xitong');
INSERT INTO `common_info` VALUES (242, '2020-11-04 10:31:40', NULL, '几条未读短信通知', 242, '', 'xitong');
INSERT INTO `common_info` VALUES (243, '2020-11-04 10:31:40', NULL, '是否开启微信提现', 243, '', 'kaiguan');
INSERT INTO `common_info` VALUES (244, '2021-12-22 10:11:36', NULL, '微信提现方式 1自动 2手动', 244, '', 'xitong');
INSERT INTO `common_info` VALUES (245, '2020-11-04 10:31:40', NULL, '是否开启支付宝提现', 245, '', 'kaiguan');
INSERT INTO `common_info` VALUES (246, '2020-10-28 16:57:07', NULL, '微信证书地址', 201, '', 'weixin');
INSERT INTO `common_info` VALUES (257, '2020-11-04 10:31:40', NULL, '身份验证SecretID', 257, '', 'xitong');
INSERT INTO `common_info` VALUES (258, '2020-11-04 10:31:40', NULL, '身份验证SecretKey', 258, '', 'xitong');
INSERT INTO `common_info` VALUES (259, '2020-11-04 10:31:40', NULL, '身份验证实例ID', 259, '', 'xitong');
INSERT INTO `common_info` VALUES (262, '2022-05-26 21:31:52', NULL, '小程序是否上架', 262, '', 'kaiguan');
INSERT INTO `common_info` VALUES (276, '2023-07-13 16:32:33', NULL, '推广文案', 276, '', 'xitong');
INSERT INTO `common_info` VALUES (289, '2026-01-07 16:52:59', NULL, '推广图片', 289, '', 'image');
INSERT INTO `common_info` VALUES (290, '2023-07-10 10:32:30', NULL, '关键词过滤', 290, '', 'xitong');
INSERT INTO `common_info` VALUES (291, '2023-07-10 10:36:08', NULL, '聊天警告文字提醒', 291, '', 'xitong');
INSERT INTO `common_info` VALUES (292, '2023-07-10 17:31:30', NULL, '审核状态通知', 292, '', 'weixin');
INSERT INTO `common_info` VALUES (293, '2023-07-10 17:31:30', NULL, '用户注销协议', 293, '', 'xieyi');
INSERT INTO `common_info` VALUES (294, '2023-07-11 13:32:12', NULL, 'vip到期提醒', 294, '', 'weixin');
INSERT INTO `common_info` VALUES (295, '2023-07-11 13:32:12', NULL, 'vip到期提前几天提醒', 295, '', 'weixin');
INSERT INTO `common_info` VALUES (303, '2023-07-12 09:42:00', NULL, '是否开启分佣提成', 303, '', 'kaiguan');
INSERT INTO `common_info` VALUES (304, '2023-07-12 09:42:00', NULL, '佣金比例', 304, '', 'fuwufei');
INSERT INTO `common_info` VALUES (306, '2023-07-13 17:50:00', NULL, '新人赠送vip天数(0表示不赠送)', 306, '', 'xitong');
INSERT INTO `common_info` VALUES (309, '2023-07-17 15:23:54', NULL, '用户小程序名称配置', 309, '', 'xitong');
INSERT INTO `common_info` VALUES (414, '2023-07-26 16:27:15', NULL, '地图方式 1腾讯 2天地图', 414, '', 'xitong');
INSERT INTO `common_info` VALUES (415, '2023-07-26 16:27:15', NULL, '天地图key', 415, '', 'xitong');
INSERT INTO `common_info` VALUES (417, '2024-07-03 09:09:54', NULL, '会员充值协议', 417, '', 'xieyi');
INSERT INTO `common_info` VALUES (418, '2024-07-03 10:31:54', NULL, '使用服务规则', 418, '', 'xieyi');
INSERT INTO `common_info` VALUES (855, '2025-07-08 17:35:13', NULL, '短信平台 1腾讯云 2阿里云 3短信宝', 423, '', 'xitong');
INSERT INTO `common_info` VALUES (856, '2025-12-25 19:37:18', NULL, '积分兑换比例 100表示100积分兑换1元', 424, '', 'xitong');
INSERT INTO `common_info` VALUES (857, '2025-07-22 16:24:48', NULL, '是否开启审核', 850, '', 'xitong');
INSERT INTO `common_info` VALUES (858, '2025-08-07 09:50:11', NULL, '企业微信客服链接', 320, '', 'xitong');
INSERT INTO `common_info` VALUES (859, '2025-08-07 09:50:11', NULL, '企业微信客服appid', 321, '', 'xitong');
INSERT INTO `common_info` VALUES (860, '2025-11-18 16:47:32', NULL, '客服类型(1:电话，2:企业微信，3:客服二维码)', 322, '', 'xitong');
INSERT INTO `common_info` VALUES (861, '2025-08-07 09:50:11', NULL, '客服电话', 323, '', 'xitong');
INSERT INTO `common_info` VALUES (862, '2025-08-05 14:40:12', NULL, '支付宝appid', 425, '', 'pay');
INSERT INTO `common_info` VALUES (863, '2025-08-05 14:40:12', NULL, '支付宝公钥', 426, '', 'pay');
INSERT INTO `common_info` VALUES (864, '2025-08-05 14:40:12', NULL, '支付宝商户秘钥', 427, '', 'pay');
INSERT INTO `common_info` VALUES (865, '2025-08-05 14:40:12', NULL, '支付宝应用公钥证书路径', 428, '', 'pay');
INSERT INTO `common_info` VALUES (866, '2025-08-05 14:40:12', NULL, '支付宝公钥证书路径', 429, '', 'pay');
INSERT INTO `common_info` VALUES (867, '2025-08-05 14:40:12', NULL, '支付宝根证书路径', 430, '', 'pay');
INSERT INTO `common_info` VALUES (868, '2025-08-05 14:40:12', NULL, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 431, '', 'pay');
INSERT INTO `common_info` VALUES (869, '2025-08-05 14:40:12', NULL, '支付宝是否开启沙箱模式 1: 是 2: 否', 432, '', 'pay');
INSERT INTO `common_info` VALUES (870, '2026-01-07 15:58:53', NULL, '旅游服务协议', 433, '', 'xieyi');
INSERT INTO `common_info` VALUES (871, '2026-01-07 15:59:15', NULL, '货费用说明及报名须知', 434, '', 'xieyi');
INSERT INTO `common_info` VALUES (872, '2026-01-07 15:59:25', NULL, '中国公民国内旅游文明行为公约', 435, '', 'xieyi');
INSERT INTO `common_info` VALUES (873, '2025-08-18 11:00:18', NULL, '添加客服微信', 436, '', 'xitong');
INSERT INTO `common_info` VALUES (874, '2025-09-04 13:55:51', NULL, '微信登录是否获取手机号', 437, '', 'xitong');
INSERT INTO `common_info` VALUES (875, '2025-11-17 15:23:23', NULL, '官方邀请码', 438, '', 'xitong');
INSERT INTO `common_info` VALUES (876, '2025-11-26 13:46:23', NULL, '策划师微信二维码', 439, '', 'xitong');
INSERT INTO `common_info` VALUES (877, '2025-11-26 14:12:15', NULL, '个推appid', 440, '', 'xitong');
INSERT INTO `common_info` VALUES (878, '2025-11-26 14:12:46', NULL, '个推appkey', 441, '', 'xitong');
INSERT INTO `common_info` VALUES (879, '2025-11-26 14:13:14', NULL, '个推mastersecret', 442, '', 'xitong');
INSERT INTO `common_info` VALUES (881, '2025-12-12 18:07:55', NULL, '本地上传文件夹', 740, '', 'oss');
INSERT INTO `common_info` VALUES (882, '2025-12-23 15:59:02', NULL, '订单超时时间（单位: 分钟）', 445, '', 'xitong');
INSERT INTO `common_info` VALUES (883, '2026-01-08 16:47:41', NULL, '保证金', 446, '', 'xitong');
INSERT INTO `common_info` VALUES (884, '2025-12-19 13:25:43', NULL, '保证金缴纳规则', 447, '', 'xitong');
INSERT INTO `common_info` VALUES (885, '2025-12-19 13:26:06', NULL, '保证金退款规则', 448, '', 'xitong');
INSERT INTO `common_info` VALUES (886, '2025-12-19 13:49:28', NULL, '用户取消规则说明', 449, '', 'xitong');
INSERT INTO `common_info` VALUES (887, '2025-12-19 13:49:39', NULL, '企业取消规则说明', 450, '', 'xitong');
INSERT INTO `common_info` VALUES (888, '2025-12-29 14:26:44', NULL, '用户端是否展示企业入驻', 451, '', 'kaiguan');
INSERT INTO `common_info` VALUES (889, '2025-12-23 16:25:54', NULL, '结算延迟天数', 452, '', 'xitong');
INSERT INTO `common_info` VALUES (890, '2025-12-24 19:23:39', NULL, '用户注销协议', 453, '', 'xieyi');
INSERT INTO `common_info` VALUES (891, '2025-12-24 19:23:55', NULL, '会员开通协议', 454, '', 'xieyi');
INSERT INTO `common_info` VALUES (892, '2026-01-06 14:13:14', NULL, '微信公众号appid', 455, '', 'pay');
INSERT INTO `common_info` VALUES (893, '2026-01-06 14:13:31', NULL, '微信APP appid', 456, '', 'pay');
INSERT INTO `common_info` VALUES (894, '2026-01-13 18:03:23', NULL, '微信支付p12证书路径', 457, '', 'pay');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `opinion` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '意见',
  `contact` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系方式',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '意见反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of feedback
-- ----------------------------

-- ----------------------------
-- Table structure for help_article
-- ----------------------------
DROP TABLE IF EXISTS `help_article`;
CREATE TABLE `help_article`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `category_id` bigint(0) NULL DEFAULT NULL COMMENT '分类id',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '内容',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '帮助中心文章' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_article
-- ----------------------------
INSERT INTO `help_article` VALUES (6, 1, '如何注册登录？', '<p>请查看文章详情话费卡数控刀具分即可大师傅</p>', 1, '2026-01-05 14:58:45', '2026-01-06 17:36:00');
INSERT INTO `help_article` VALUES (7, 2, 'asdf ', '333333333', 1, '2026-01-06 13:18:22', '2026-01-06 13:23:28');
INSERT INTO `help_article` VALUES (8, NULL, '11111111', 'kkk', 0, '2026-01-06 17:20:40', NULL);
INSERT INTO `help_article` VALUES (9, 2, '如何开通会员？', '<ol><li>ADHD卡上科技大厦；</li><li>是的科技科技圣诞快乐；</li><li>快乐就是抵抗力反对势力开始；对方的身份</li></ol>', 2, '2026-01-06 17:36:46', '2026-01-06 17:41:08');

-- ----------------------------
-- Table structure for help_category
-- ----------------------------
DROP TABLE IF EXISTS `help_category`;
CREATE TABLE `help_category`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `client_type` int(0) NULL DEFAULT NULL COMMENT '客户端类型 1: 用户端',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '帮助中心分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_category
-- ----------------------------
INSERT INTO `help_category` VALUES (1, '登录问题1', 1, 1, '2025-09-30 14:05:12', '2025-10-14 16:43:53');
INSERT INTO `help_category` VALUES (2, '会员问题1', 1, 2, '2025-09-30 14:05:27', '2025-10-14 16:44:03');

-- ----------------------------
-- Table structure for help_question
-- ----------------------------
DROP TABLE IF EXISTS `help_question`;
CREATE TABLE `help_question`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `category_id` bigint(0) NOT NULL COMMENT '分类ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '内容',
  `sort` int(0) NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '状态 1启用',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_help_question_category`(`category_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '帮助问题' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of help_question
-- ----------------------------

-- ----------------------------
-- Table structure for invite
-- ----------------------------
DROP TABLE IF EXISTS `invite`;
CREATE TABLE `invite`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '邀请者id',
  `invitee_user_id` int(0) NULL DEFAULT NULL COMMENT '被邀请者id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '收益',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `money_type` int(0) NULL DEFAULT NULL COMMENT '1会员2陪玩',
  `state` int(0) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '邀请信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite
-- ----------------------------

-- ----------------------------
-- Table structure for invite_money
-- ----------------------------
DROP TABLE IF EXISTS `invite_money`;
CREATE TABLE `invite_money`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '收益钱包id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `money_sum` decimal(10, 2) NULL DEFAULT NULL COMMENT '总获取收益',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '当前金额',
  `cash_out` decimal(10, 2) NULL DEFAULT NULL COMMENT '累计提现',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '收益钱包' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of invite_money
-- ----------------------------

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `create_at` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '创建时间',
  `image` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '图片',
  `is_see` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `send_state` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `send_time` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `state` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '1为公告2位用户反馈 3为投诉服务 4为投诉店铺 5为用户消息 6客服消息',
  `title` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `url` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '地址',
  `type` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `platform` int(0) NULL DEFAULT NULL COMMENT '来源',
  `user_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `audit_content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  `status` int(0) NULL DEFAULT NULL,
  `by_user_id` int(0) NULL DEFAULT NULL,
  `platform_id` int(0) NULL DEFAULT NULL,
  `shop_id` int(0) NULL DEFAULT NULL COMMENT '店铺id',
  `data_id` int(0) NULL DEFAULT NULL COMMENT '服务id',
  `phone` varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '联系方式',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message_info
-- ----------------------------

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `id` bigint(0) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '消息内容',
  `image_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图片URL，逗号分隔',
  `url` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '跳转链接',
  `type` tinyint(0) NOT NULL COMMENT '消息类型: 1=系统公告, 2=用户消息',
  `user_id` bigint(0) UNSIGNED NOT NULL COMMENT '接收用户ID',
  `data_id` bigint(0) UNSIGNED NULL DEFAULT NULL COMMENT '关联数据ID（如服务ID、订单ID等）',
  `is_read` tinyint(1) NULL DEFAULT 0 COMMENT '是否已读: 0=未读, 1=已读',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id_is_read`(`user_id`, `is_read`) USING BTREE COMMENT '用户消息状态查询索引',
  INDEX `idx_type_create_time`(`type`, `create_time`) USING BTREE COMMENT '按类型和时间查询索引',
  INDEX `idx_user_id_create_time`(`user_id`, `create_time`) USING BTREE COMMENT '用户消息时间线索引'
) ENGINE = InnoDB AUTO_INCREMENT = 99 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '消息信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of messages
-- ----------------------------

-- ----------------------------
-- Table structure for pay_classify
-- ----------------------------
DROP TABLE IF EXISTS `pay_classify`;
CREATE TABLE `pay_classify`  (
  `pay_classify_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '充值分类id',
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '售价',
  `give_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '赠送数量',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '水晶数量',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`pay_classify_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '充值分类' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_classify
-- ----------------------------

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '充值id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `platform` varchar(8) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付平台 1微信 2支付宝 3paypal 4stripe 5余额',
  `trade_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '支付类型 应用：APP 网页：WEB 小程序：JSAPI',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '第三方平台支付流水号',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `business_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '业务类型',
  `state` tinyint(0) NULL DEFAULT NULL COMMENT '0待支付 1支付成功 2失败',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `extend` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '扩展字段',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 459 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户支付详情' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of pay_details
-- ----------------------------

-- ----------------------------
-- Table structure for photo_case_display
-- ----------------------------
DROP TABLE IF EXISTS `photo_case_display`;
CREATE TABLE `photo_case_display`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `source_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'library' COMMENT '来源 library/review',
  `review_id` bigint(0) NULL DEFAULT NULL COMMENT '评价ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标题',
  `subtitle` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '副标题',
  `before_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修复前图',
  `after_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修复后图',
  `service_id` bigint(0) NULL DEFAULT NULL COMMENT '服务ID',
  `scene` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '场景',
  `highlights_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '亮点JSON',
  `story` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '案例故事',
  `result_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结果描述',
  `review_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '满意度',
  `review_label` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '满意度标签',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1展示 0隐藏',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '首页案例' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_case_display
-- ----------------------------
INSERT INTO `photo_case_display` VALUES (1, 'review', 1, '把爷爷年轻时的照片修好了，全家人都很感动。', '老照片修复', 'https://tu.mianyazuju.com/2026/07/02/9022ce4b-52be-4cef-a415-487ad769659a.jpg', 'https://tu.mianyazuju.com/2026/07/02/72dff606-941c-409c-a830-2b72e36e1c28.jpg', 1, NULL, NULL, '把爷爷年轻时的照片修好了，全家人都很感动。', NULL, 'satisfied', '满意', 1, 1, '2026-07-02 10:27:01', '2026-07-02 10:27:00');
INSERT INTO `photo_case_display` VALUES (2, 'review', 2, '真的是修复非常好', '老照片修复', 'https://tu.mianyazuju.com/2026/07/07/d948b8aa-db66-4fc3-ba46-9ff61e9ff45f.png', 'https://tu.mianyazuju.com/2026/07/07/88f59a79-3acd-49c3-a6c0-d6194ecab8e1.jpg', 1, NULL, NULL, '真的是修复非常好', NULL, 'satisfied', '满意', 2, 1, '2026-07-07 16:04:17', '2026-07-07 16:04:17');
INSERT INTO `photo_case_display` VALUES (3, 'review', 3, '修复结果简直超乎预期', '老照片修复', 'https://tu.mianyazuju.com/2026/07/08/8ab896c6-0412-4d22-b410-8872e5af19f4.jpg', 'https://tu.mianyazuju.com/2026/07/08/10eb732f-9602-4db4-a76f-7d620cfbcb1f.jpg', 1, NULL, NULL, '修复结果简直超乎预期', NULL, 'satisfied', '满意', 3, 1, '2026-07-08 17:30:37', '2026-07-08 17:30:36');

-- ----------------------------
-- Table structure for photo_content_config
-- ----------------------------
DROP TABLE IF EXISTS `photo_content_config`;
CREATE TABLE `photo_content_config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '配置编码',
  `config_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '配置名称',
  `config_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '配置类型',
  `content_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '内容JSON',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_code`(`config_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '内容配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_content_config
-- ----------------------------
INSERT INTO `photo_content_config` VALUES (1, 'home_hero', '首页运营', 'home', '{\"eyebrow\":\"限时福利\",\"title\":\"新人首次修复 0 元\",\"desc\":\"AI 算法深度还原，留住珍贵记忆\",\"vipTitle\":\"开通会员享无限修复\",\"vipDesc\":\"新客特惠 39 元 / 月\",\"caseMeta\":\"已有 482 人修复成功\"}', 1, '2026-06-30 13:51:34', '2026-07-02 15:50:55');
INSERT INTO `photo_content_config` VALUES (2, 'customer_service', '客服配置', 'service', '{\"title\":\"时光修复馆在线客服\",\"desc\":\"工作日 09:00 - 21:00 在线响应，支持修复问题咨询、订单售后和会员服务。\",\"phoneEnabled\":true,\"phone\":\"400-888-6688\",\"wechatEnabled\":true,\"wechatId\":\"aiphoto_service\",\"wechatQrCode\":\"\",\"onlineEnabled\":true}', 1, '2026-06-30 13:51:34', '2026-07-08 17:57:53');
INSERT INTO `photo_content_config` VALUES (3, 'help_faq', '帮助中心', 'faq', '[{\"title\":\"修复需要多久？\",\"content\":\"通常 8-15 秒完成 AI 修复。\"},{\"title\":\"如何保存原图？\",\"content\":\"修复完成后可在结果页保存，会员或已支付用户可免费保存。\"},{\"title\":\"新增帮助中心\",\"content\":\"新增帮助中心内容\"}]', 1, '2026-06-30 13:51:34', '2026-07-02 15:50:29');
INSERT INTO `photo_content_config` VALUES (4, 'user_agreement', '隐私与协议', 'agreement', '{\"title\":\"用户服务与隐私说明\",\"content\":\"上传照片即表示您同意平台使用 AI 技术处理您的图片，用于修复服务顶顶顶顶顶顶顶顶顶顶。\"}', 1, '2026-06-30 13:51:34', '2026-07-02 15:50:48');
INSERT INTO `photo_content_config` VALUES (5, 'about_us', '关于我们', 'about', '{\"title\":\"AI 相册修复\",\"content\":\"专注老照片修复与色彩还原，基于 AI 技术帮助用户修复破损、模糊、黑白老照片顶顶顶顶顶顶顶顶顶顶顶。\\n\\n联系我们：support@aiphoto.com\"}', 1, '2026-06-30 13:51:34', '2026-07-02 15:50:42');
INSERT INTO `photo_content_config` VALUES (6, 'invite_config', '邀请配置', 'invite', '{\"posterUrl\":\"https://tu.mianyazuju.com/2026/07/10/e32a36c9-9967-44c2-b746-d0ec36c680b8.png\",\"shareText\":\"邀请你来使用AI相册修复\",\"inviteRules\":[\"好友需通过邀请链接注册，并填写链接中的邀请码，邀请才算成功。\",\"邀请成功后，您将获得 1 次免费提现保存权益。\",\"已邀请成功的好友会同步展示在邀请好友列表中。\"]}', 1, '2026-07-03 09:41:48', '2026-07-10 13:11:26');

-- ----------------------------
-- Table structure for photo_cs_message
-- ----------------------------
DROP TABLE IF EXISTS `photo_cs_message`;
CREATE TABLE `photo_cs_message`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` bigint(0) NOT NULL COMMENT '会话ID',
  `sender_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '发送方 user/admin',
  `sender_id` bigint(0) NULL DEFAULT NULL COMMENT '发送方ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `is_read` int(0) NULL DEFAULT 0 COMMENT '是否已读',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客服消息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_cs_message
-- ----------------------------

-- ----------------------------
-- Table structure for photo_cs_session
-- ----------------------------
DROP TABLE IF EXISTS `photo_cs_session`;
CREATE TABLE `photo_cs_session`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `last_message` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '最后一条消息',
  `user_unread` int(0) NULL DEFAULT 0 COMMENT '用户未读数',
  `admin_unread` int(0) NULL DEFAULT 0 COMMENT '客服未读数',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'open' COMMENT '状态',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '客服会话' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_cs_session
-- ----------------------------

-- ----------------------------
-- Table structure for photo_feedback
-- ----------------------------
DROP TABLE IF EXISTS `photo_feedback`;
CREATE TABLE `photo_feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `feedback_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '反馈类型',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `contact` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系方式',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pending' COMMENT '处理状态',
  `reply` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '处理回复',
  `reply_time` datetime(0) NULL DEFAULT NULL COMMENT '回复时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '意见反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for photo_invite_friend
-- ----------------------------
DROP TABLE IF EXISTS `photo_invite_friend`;
CREATE TABLE `photo_invite_friend`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inviter_user_id` bigint(0) NOT NULL COMMENT '邀请人ID',
  `invitee_user_id` bigint(0) NULL DEFAULT NULL COMMENT '被邀请人ID',
  `nickname` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '好友昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '头像',
  `channel` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邀请渠道',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'pending' COMMENT '状态',
  `reward_text` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '奖励说明',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_inviter_user_id`(`inviter_user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '邀请好友记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_invite_friend
-- ----------------------------

-- ----------------------------
-- Table structure for photo_invite_reward
-- ----------------------------
DROP TABLE IF EXISTS `photo_invite_reward`;
CREATE TABLE `photo_invite_reward`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `invite_count` int(0) NOT NULL DEFAULT 0 COMMENT '累计邀请人数',
  `reward_times` int(0) NOT NULL DEFAULT 0 COMMENT '剩余奖励次数',
  `total_reward_times` int(0) NOT NULL DEFAULT 0 COMMENT '累计奖励次数',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '邀请奖励账户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_invite_reward
-- ----------------------------

-- ----------------------------
-- Table structure for photo_order
-- ----------------------------
DROP TABLE IF EXISTS `photo_order`;
CREATE TABLE `photo_order`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单号',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `order_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '订单类型 repair/print/vip',
  `biz_id` bigint(0) NULL DEFAULT NULL COMMENT '业务ID',
  `repair_record_id` bigint(0) NULL DEFAULT NULL COMMENT '修复记录ID',
  `service_id` bigint(0) NULL DEFAULT NULL COMMENT '服务ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单标题',
  `amount` decimal(10, 2) NOT NULL COMMENT '订单金额',
  `pay_amount` decimal(10, 2) NOT NULL COMMENT '实付金额',
  `order_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pending_pay' COMMENT '订单状态',
  `pay_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'unpaid' COMMENT '支付状态',
  `pay_channel` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付渠道',
  `pay_trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '第三方支付流水号',
  `pay_app_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '支付应用AppId',
  `pay_time` datetime(0) NULL DEFAULT NULL COMMENT '支付时间',
  `receiver_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货人',
  `receiver_phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货电话',
  `province` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省',
  `city` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '市',
  `district` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '区',
  `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '详细地址',
  `logistics_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物流状态',
  `logistics_company` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物流公司',
  `logistics_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '物流单号',
  `ship_time` datetime(0) NULL DEFAULT NULL COMMENT '发货时间',
  `receive_time` datetime(0) NULL DEFAULT NULL COMMENT '收货时间',
  `cancel_time` datetime(0) NULL DEFAULT NULL COMMENT '取消时间',
  `refund_time` datetime(0) NULL DEFAULT NULL COMMENT '退款时间',
  `vip_plan_id` bigint(0) NULL DEFAULT NULL COMMENT '会员套餐ID',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order_type`(`order_type`) USING BTREE,
  INDEX `idx_order_status`(`order_status`) USING BTREE,
  INDEX `idx_repair_record_id`(`repair_record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '业务订单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_order
-- ----------------------------

-- ----------------------------
-- Table structure for photo_order_refund_apply
-- ----------------------------
DROP TABLE IF EXISTS `photo_order_refund_apply`;
CREATE TABLE `photo_order_refund_apply`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `order_id` bigint(0) NOT NULL COMMENT '订单ID',
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单号',
  `order_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '订单类型',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '申请原因',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  `admin_reply` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '审核回复',
  `audit_time` datetime(0) NULL DEFAULT NULL COMMENT '审核时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单退款申请' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_order_refund_apply
-- ----------------------------

-- ----------------------------
-- Table structure for photo_print_addon
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_addon`;
CREATE TABLE `photo_print_addon`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `addon_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '增值项编码',
  `addon_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '增值项名称',
  `price` decimal(10, 2) NOT NULL COMMENT '单价',
  `vip_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员单价',
  `charge_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'quantity' COMMENT '计费方式 order/quantity',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `default_selected` tinyint(0) NOT NULL DEFAULT 0 COMMENT '是否默认勾选',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1上架 0下架',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_addon_code`(`addon_code`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '冲印增值项' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_addon
-- ----------------------------
INSERT INTO `photo_print_addon` VALUES (1, 'lamination', '塑封', 5.00, 0.00, 'quantity', '防水防褪色，按张计费', 0, 1, 1, '2026-07-03 15:20:01', '2026-07-03 15:20:01');
INSERT INTO `photo_print_addon` VALUES (2, 'retro_frame', '复古相框', 29.00, 25.00, 'order', '含相框包装，按单计费', 0, 1, 2, '2026-07-03 15:20:01', '2026-07-03 15:20:01');
INSERT INTO `photo_print_addon` VALUES (3, 'simple_album', '简易相册', 39.00, 35.00, 'order', '10页简易相册，按单计费', 0, 1, 3, '2026-07-03 15:20:01', '2026-07-03 15:20:01');

-- ----------------------------
-- Table structure for photo_print_order_item
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_order_item`;
CREATE TABLE `photo_print_order_item`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint(0) NOT NULL COMMENT '冲印订单ID',
  `repair_record_id` bigint(0) NOT NULL COMMENT '修复记录ID',
  `print_sku_id` bigint(0) NULL DEFAULT NULL COMMENT '冲印SKU ID',
  `print_size` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '冲印尺寸',
  `print_quantity` int(0) NOT NULL DEFAULT 1 COMMENT '冲印数量',
  `addon_ids` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '增值项ID，逗号分隔',
  `item_remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '明细备注',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE,
  INDEX `idx_repair_record_id`(`repair_record_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '冲印订单明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_order_item
-- ----------------------------
INSERT INTO `photo_print_order_item` VALUES (1, 12, 67, 1, '6寸', 1, NULL, 'batch:3|冲印规格:6寸|paper:绒面相纸×1|skuId:1|含数字保存', '2026-07-06 18:12:45');
INSERT INTO `photo_print_order_item` VALUES (2, 12, 66, 1, '6寸', 1, NULL, 'batch:3|冲印规格:6寸|paper:绒面相纸×1|skuId:1|含数字保存', '2026-07-06 18:12:45');
INSERT INTO `photo_print_order_item` VALUES (3, 12, 65, 1, '6寸', 1, NULL, 'batch:3|冲印规格:6寸|paper:绒面相纸×1|skuId:1|含数字保存', '2026-07-06 18:12:45');
INSERT INTO `photo_print_order_item` VALUES (4, 19, 78, 1, '6寸', 1, NULL, 'batch:2|冲印规格:6寸|paper:绒面相纸×1|skuId:1|含数字保存', '2026-07-11 18:35:53');
INSERT INTO `photo_print_order_item` VALUES (5, 19, 77, 1, '6寸', 1, NULL, 'batch:2|冲印规格:6寸|paper:绒面相纸×1|skuId:1|含数字保存', '2026-07-11 18:35:53');

-- ----------------------------
-- Table structure for photo_print_paper
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_paper`;
CREATE TABLE `photo_print_paper`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `paper_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '相纸编码',
  `paper_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '相纸名称，如绒面相纸',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_paper_code`(`paper_code`) USING BTREE,
  UNIQUE INDEX `uk_paper_name`(`paper_name`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '冲印相纸类型' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_paper
-- ----------------------------
INSERT INTO `photo_print_paper` VALUES (1, 'velvet', '绒面相纸', '质感细腻，适合人像', 1, 1, '2026-07-06 10:51:15', '2026-07-06 10:51:15');
INSERT INTO `photo_print_paper` VALUES (2, 'glossy', '光面相纸', '色彩鲜艳，适合风景', 1, 2, '2026-07-06 10:51:15', '2026-07-06 10:51:15');
INSERT INTO `photo_print_paper` VALUES (3, 'matte', '亚光相纸', '减少反光，适合老照片', 1, 3, '2026-07-06 10:51:15', '2026-07-06 10:51:15');

-- ----------------------------
-- Table structure for photo_print_setting
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_setting`;
CREATE TABLE `photo_print_setting`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `shipping_fee` decimal(10, 2) NOT NULL COMMENT '运费',
  `free_shipping_amount` decimal(10, 2) NOT NULL COMMENT '包邮门槛，0表示始终按运费规则',
  `include_save` tinyint(0) NOT NULL DEFAULT 1 COMMENT '冲印支付成功是否赠送数字保存',
  `promo_text` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '冲印权益文案',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '冲印全局配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_setting
-- ----------------------------
INSERT INTO `photo_print_setting` VALUES (1, 0.00, 0.00, 1, '冲印即赠高清数字保存，专业相纸冲印并快递到家', '2026-07-03 15:20:01', '2026-07-03 15:20:01');

-- ----------------------------
-- Table structure for photo_print_size
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_size`;
CREATE TABLE `photo_print_size`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `size_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '尺寸编码',
  `size_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '尺寸名称，如6寸',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '说明',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_size_code`(`size_code`) USING BTREE,
  UNIQUE INDEX `uk_size_name`(`size_name`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '冲印尺寸' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_size
-- ----------------------------
INSERT INTO `photo_print_size` VALUES (1, 'size_6', '6寸', '标准6寸冲印', 1, 1, '2026-07-06 10:51:15', '2026-07-06 10:51:15');
INSERT INTO `photo_print_size` VALUES (2, 'size_7', '7寸', '标准7寸冲印', 1, 2, '2026-07-06 10:51:15', '2026-07-06 10:51:15');
INSERT INTO `photo_print_size` VALUES (3, 'size_8', '8寸', '标准8寸冲印', 1, 3, '2026-07-06 10:51:15', '2026-07-06 10:51:15');

-- ----------------------------
-- Table structure for photo_print_sku
-- ----------------------------
DROP TABLE IF EXISTS `photo_print_sku`;
CREATE TABLE `photo_print_sku`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `sku_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sku_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `print_size_id` bigint(0) NULL DEFAULT NULL COMMENT '尺寸ID',
  `paper_type_id` bigint(0) NULL DEFAULT NULL COMMENT '相纸类型ID',
  `print_size` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `paper_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `price` decimal(10, 2) NOT NULL,
  `vip_price` decimal(10, 2) NULL DEFAULT NULL,
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` tinyint(0) NOT NULL DEFAULT 1,
  `sort` int(0) NOT NULL DEFAULT 0,
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0),
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0),
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_code`(`sku_code`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_print_sku
-- ----------------------------
INSERT INTO `photo_print_sku` VALUES (1, 'print_6', '6寸绒面相纸冲印', 1, 1, '6寸', '绒面相纸', 0.01, 0.01, '表面光滑、色彩鲜艳、对比度高、易反光	', 1, 1, '2026-07-03 15:21:00', '2026-07-07 13:20:26');
INSERT INTO `photo_print_sku` VALUES (2, 'print_7', '7寸光面相纸冲印', 2, 2, '7寸', '光面相纸', 24.90, 22.90, '	表面无光泽、不反光、质感柔和', 1, 2, '2026-07-03 15:21:00', '2026-07-06 10:55:53');
INSERT INTO `photo_print_sku` VALUES (3, 'print_8', '8寸亚光相纸冲印', 3, 3, '8寸', '亚光相纸', 29.90, 16.70, NULL, 1, 3, '2026-07-03 15:21:01', '2026-07-06 11:24:39');
INSERT INTO `photo_print_sku` VALUES (4, 'size_6_glossy', '6寸光面相纸冲印', 1, 2, '6寸', '光面相纸', 19.90, 17.90, NULL, 1, 1, '2026-07-06 10:57:13', '2026-07-06 11:24:51');
INSERT INTO `photo_print_sku` VALUES (5, 'size_6_matte', '6寸亚光相纸冲印', 1, 3, '6寸', '亚光相纸', 19.90, 16.90, NULL, 1, 1003, '2026-07-06 11:23:25', '2026-07-06 11:24:30');
INSERT INTO `photo_print_sku` VALUES (6, 'size_7_velvet', '7寸绒面相纸冲印', 2, 1, '7寸', '绒面相纸', 19.90, 15.80, NULL, 1, 2001, '2026-07-06 11:23:25', '2026-07-06 11:24:25');
INSERT INTO `photo_print_sku` VALUES (7, 'size_7_matte', '7寸亚光相纸冲印', 2, 3, '7寸', '亚光相纸', 19.90, 15.90, NULL, 1, 2003, '2026-07-06 11:23:25', '2026-07-06 11:24:15');
INSERT INTO `photo_print_sku` VALUES (8, 'size_8_velvet', '8寸绒面相纸冲印', 3, 1, '8寸', '绒面相纸', 19.90, 18.90, NULL, 1, 3001, '2026-07-06 11:23:25', '2026-07-06 11:24:03');
INSERT INTO `photo_print_sku` VALUES (9, 'size_8_glossy', '8寸光面相纸冲印', 3, 2, '8寸', '光面相纸', 19.90, 17.90, NULL, 1, 3002, '2026-07-06 11:23:25', '2026-07-06 11:24:08');

-- ----------------------------
-- Table structure for photo_repair_record
-- ----------------------------
DROP TABLE IF EXISTS `photo_repair_record`;
CREATE TABLE `photo_repair_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `task_id` bigint(0) NOT NULL COMMENT '任务ID',
  `service_id` bigint(0) NOT NULL COMMENT '服务ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '记录标题',
  `source_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'album' COMMENT '来源',
  `origin_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '原图地址',
  `result_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结果图地址',
  `thumb_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '缩略图',
  `saved_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '是否已保存 0否 1是',
  `saved_at` datetime(0) NULL DEFAULT NULL COMMENT '保存时间',
  `record_status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'normal' COMMENT '记录状态 normal/pending_pay/unsaved/saved',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_task_id`(`task_id`) USING BTREE,
  INDEX `idx_saved_flag`(`saved_flag`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 94 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '修复记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_repair_record
-- ----------------------------

-- ----------------------------
-- Table structure for photo_repair_task
-- ----------------------------
DROP TABLE IF EXISTS `photo_repair_task`;
CREATE TABLE `photo_repair_task`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `task_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '任务编号',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `service_id` bigint(0) NOT NULL COMMENT '服务ID',
  `source_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'album' COMMENT '来源 album/camera',
  `origin_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '原图地址',
  `result_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '结果图地址',
  `progress` int(0) NOT NULL DEFAULT 0 COMMENT '进度百分比',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'CREATED' COMMENT '任务状态',
  `fail_reason` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '失败原因',
  `engine_provider` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'doubao' COMMENT '引擎提供方',
  `submit_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '提交时间',
  `finish_time` datetime(0) NULL DEFAULT NULL COMMENT '完成时间',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_task_no`(`task_no`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_service_id`(`service_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 94 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '修复任务' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_repair_task
-- ----------------------------

-- ----------------------------
-- Table structure for photo_review
-- ----------------------------
DROP TABLE IF EXISTS `photo_review`;
CREATE TABLE `photo_review`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `order_id` bigint(0) NULL DEFAULT NULL COMMENT '订单ID',
  `repair_record_id` bigint(0) NULL DEFAULT NULL COMMENT '修复记录ID',
  `service_id` bigint(0) NULL DEFAULT NULL COMMENT '服务ID',
  `review_level` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '满意度 satisfied/okay/unsatisfied',
  `review_label` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '满意度标签',
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价内容',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'pending_review' COMMENT '审核状态',
  `recommend_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '是否推荐首页',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_repair_record_id`(`repair_record_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '修复评价' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_review
-- ----------------------------
INSERT INTO `photo_review` VALUES (1, 41, NULL, 61, 1, 'satisfied', '满意', '把爷爷年轻时的照片修好了，全家人都很感动。', 'approved', 1, '2026-07-02 10:26:43', '2026-07-02 10:26:41');
INSERT INTO `photo_review` VALUES (2, 41, NULL, 71, 1, 'satisfied', '满意', '真的是修复非常好', 'approved', 1, '2026-07-07 16:03:02', '2026-07-07 16:03:02');
INSERT INTO `photo_review` VALUES (3, 51, NULL, 79, 1, 'satisfied', '满意', '修复结果简直超乎预期', 'approved', 1, '2026-07-08 17:26:02', '2026-07-08 17:26:02');

-- ----------------------------
-- Table structure for photo_service_product
-- ----------------------------
DROP TABLE IF EXISTS `photo_service_product`;
CREATE TABLE `photo_service_product`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务编码',
  `service_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '服务名称',
  `service_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '服务描述',
  `icon` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标名称或图片地址',
  `color` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '图标颜色',
  `bg_color` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '背景色',
  `price` decimal(10, 2) NOT NULL COMMENT '单次价格',
  `price_text` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '价格展示文案',
  `ai_prompt` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'AI修复提示词',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1上架 0下架',
  `sort` int(0) NOT NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_service_code`(`service_code`) USING BTREE,
  INDEX `idx_status_sort`(`status`, `sort`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '修复服务项目' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of photo_service_product
-- ----------------------------
INSERT INTO `photo_service_product` VALUES (1, 'old_photo_repair', '老照片修复', '破损/去褶皱/去霉斑', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/2026/07/01/b6225ff8-6c1d-4961-992d-b45579012781.png', '#d3ab72', 'linear-gradient(180deg, #fbf2e4 0%, #fff7ef 100%)', 0.01, '¥9.9', '请对这张老照片进行专业修复，去除破损、褶皱、霉斑和噪点，恢复清晰细节，保持人物和场景真实自然，输出高清修复后的照片', 1, 1, '2026-06-30 13:51:34', '2026-07-07 13:09:04');
INSERT INTO `photo_service_product` VALUES (2, 'hd_enhance', '高清超清', '模糊变清晰/人脸优化', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/2026/07/01/5247af38-1e75-40f2-8cf5-b6c5db4eb931.png', '#5a95ff', 'linear-gradient(180deg, #edf4ff 0%, #f5f9ff 100%)', 19.90, '¥19.9', '请对这张照片进行高清增强处理，提升清晰度，优化人脸细节，减少模糊和噪点，输出超清画质', 1, 2, '2026-06-30 13:51:34', '2026-07-01 10:52:09');
INSERT INTO `photo_service_product` VALUES (3, 'colorize', '黑白上色', '智能还原真实色彩', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/2026/07/01/2043983b-91f0-4bc4-b985-6d0b4bfc69e2.png', '#4abf79', 'linear-gradient(180deg, #ebfaf0 0%, #f4fff7 100%)', 24.90, '¥24.9', '请对这张黑白老照片进行智能上色，还原真实自然的色彩，肤色、服装和背景色调协调，输出彩色高清照片', 1, 3, '2026-06-30 13:51:34', '2026-07-01 10:50:22');
INSERT INTO `photo_service_product` VALUES (4, 'lossless_upscale', '无损放大', '2-4 倍细节增强', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/2026/07/01/f6d93688-516b-4009-92b6-42517f0dae96.png', '#b176ff', 'linear-gradient(180deg, #f7efff 0%, #fbf7ff 100%)', 24.90, '¥24.9', '请对这张照片进行无损放大和细节增强，提升分辨率同时保持清晰自然，输出高分辨率照片', 1, 4, '2026-06-30 13:51:34', '2026-07-01 10:50:57');

-- ----------------------------
-- Table structure for referral_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_commission`;
CREATE TABLE `referral_commission`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `order_id` bigint(0) NOT NULL COMMENT '订单id',
  `rate` decimal(10, 2) NOT NULL COMMENT '佣金比例',
  `amount` decimal(10, 2) NOT NULL COMMENT '佣金金额',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型 0: 提现 1: 订单佣金 2: 充值佣金',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '佣金信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_commission
-- ----------------------------
INSERT INTO `referral_commission` VALUES (5, 20, 87, 0.10, 168.00, 1, '2025-12-02 11:08:52', NULL);
INSERT INTO `referral_commission` VALUES (6, 15, 89, 0.10, 714.00, 1, '2025-12-18 17:51:46', NULL);
INSERT INTO `referral_commission` VALUES (7, 15, 92, 0.10, 98.00, 1, '2025-12-19 18:50:30', NULL);

-- ----------------------------
-- Table structure for referral_user_commission
-- ----------------------------
DROP TABLE IF EXISTS `referral_user_commission`;
CREATE TABLE `referral_user_commission`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `commission` decimal(10, 2) NOT NULL COMMENT '佣金',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 36 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户佣金' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of referral_user_commission
-- ----------------------------

-- ----------------------------
-- Table structure for search
-- ----------------------------
DROP TABLE IF EXISTS `search`;
CREATE TABLE `search`  (
  `search_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '搜索id',
  `search_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '搜索名称',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `type` int(0) NULL DEFAULT NULL COMMENT '1服务 2店铺',
  PRIMARY KEY (`search_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '搜索' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of search
-- ----------------------------

-- ----------------------------
-- Table structure for sign_in_config
-- ----------------------------
DROP TABLE IF EXISTS `sign_in_config`;
CREATE TABLE `sign_in_config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `days` int(0) NULL DEFAULT NULL COMMENT '签到天数',
  `reward` int(0) NULL DEFAULT NULL COMMENT '签到奖励数',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '签到配置' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sign_in_config
-- ----------------------------

-- ----------------------------
-- Table structure for sign_in_record
-- ----------------------------
DROP TABLE IF EXISTS `sign_in_record`;
CREATE TABLE `sign_in_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '记录id',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  `sign_time` date NULL DEFAULT NULL COMMENT '签到日期',
  `consecutive_days` int(0) NOT NULL COMMENT '用户连续签到天数',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 115 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '签到记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sign_in_record
-- ----------------------------

-- ----------------------------
-- Table structure for sms_template
-- ----------------------------
DROP TABLE IF EXISTS `sms_template`;
CREATE TABLE `sms_template`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `biz_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '业务标识 例如: login register',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '模板内容',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '短信模板' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sms_template
-- ----------------------------
INSERT INTO `sms_template` VALUES (1, 'login', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:12:39', '2026-02-11 08:54:44');
INSERT INTO `sms_template` VALUES (2, 'register', '【%s】验证码：%s,此验证码可用于登录或注册，10分钟内有效，如非您本人操作，可忽略本条消息。', '2025-07-09 13:13:21', '2026-02-11 08:54:50');
INSERT INTO `sms_template` VALUES (3, 'common', '【%s】您的验证码是%s。如非本人操作，请忽略本短信', '2025-07-09 13:14:02', '2026-02-11 08:54:55');

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha`  (
  `uuid` char(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'uuid',
  `code` varchar(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '验证码',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_captcha
-- ----------------------------

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'key',
  `param_value` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'value',
  `status` tinyint(0) NULL DEFAULT 1 COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `param_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '类型',
  `param_type_desc` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '类型描述',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `param_key`(`param_key`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 87 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统配置信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'file_storage_type', '', 1, '上传文件存储平台 local:本地 s3:s3云存储 ali: 阿里OSS', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (2, 'file_local_upload_path', '', 1, '本地上传路径', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (3, 'sms_platform', '', 1, '短信平台 1:腾讯云 2: 阿里云 3: 短信宝', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (4, 'sms_smsbao_username', '', 1, '短信宝用户名', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (5, 'sms_smsbao_password', '', 1, '短信宝密码', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (6, 'sms_ali_access_key', '', 1, '阿里云短信accessKeyId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (7, 'sms_ali_access_secret', '', 1, '阿里云短信accessSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (8, 'sys_server_name', '', 1, '后台服务名称', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (9, 'sms_tencent_client_id', '', 1, '腾讯云短信clientId', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (10, 'sms_tencent_client_secret', '', 1, '腾讯云短信clientSecret', 'sms', '短信配置');
INSERT INTO `sys_config` VALUES (11, 'sys_h5_domain', '', 1, 'h5服务域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (12, 'sys_admin_domain', '', 1, '后台管理平台域名配置', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (18, 'pay_ali_appid', '', 1, '支付宝appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (19, 'pay_ali_public_key', '', 1, '支付宝公钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (20, 'pay_ali_private_key', '', 1, '支付宝商户秘钥', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (28, 'sys_wechat_app_appid', '', 1, '微信APPappId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (29, 'pay_wechat_mch_key', '', 1, '微信商户key', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (30, 'pay_wechat_mch_id', '', 1, '微信商户号mchId', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (31, 'sys_wechat_h5_appid', '', 1, '微信公众号appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (32, 'sys_wechat_jsapi_appid', '', 1, '微信小程序appId', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (33, 'mail_host', '', 1, '邮箱服务器地址', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (34, 'mail_send_mail', '', 1, '发送信息邮箱', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (35, 'mail_port', '', 1, '邮箱端口号', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (36, 'mail_auth_code', '', 1, '邮箱授权码', 'mail', '邮件配置');
INSERT INTO `sys_config` VALUES (39, 'file_bt_endpoint', '', 1, '宝塔上传地址', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (41, 'sys_domain', '', 1, '域名', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (46, 'pay_wx_h5_app_id', '', 1, '微信支付h5 appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (47, 'pay_wx_jsapi_app_id', '', 1, '微信支付jsapi appid', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (50, 'file_endpoint', '', 1, '第三方文件存储endpoint', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (51, 'file_bucket', '', 1, '第三方文件存储bucket', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (52, 'file_ali_oss_accessKeyId', '', 1, '阿里oss accessKeyId', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (53, 'file_ali_oss_secretAccessKey', '', 1, '阿里oss secretAccessKey', 'file', '文件配置');
INSERT INTO `sys_config` VALUES (54, 'pay_ali_app_cert_path', '', 1, '支付宝应用公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (59, 'pay_ali_alipay_public_cert_path', '', 1, '支付宝公钥证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (60, 'pay_ali_root_cert_path', '', 1, '支付宝根证书路径', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (61, 'pay_ali_mode', '', 1, '支付宝支付模式 1: 普通公钥模式 2: 证书模式', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (62, 'pay_ali_sandbox', '', 1, '支付宝是否开启沙箱模式 1: 是 2: 否', 'pay', '支付配置');
INSERT INTO `sys_config` VALUES (63, 'map_type', '', 1, '地图类型 1: 腾讯地图 2：天地图 3：谷歌地图', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (64, 'google_map_key', '', 1, '谷歌地图key', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (67, 'sys_wx_key_path', '', 1, '微信证书路径', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (68, 'sys_wechat_jsapi_secret', '', 1, '微信小程序秘钥', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (69, 'sys_wechat_h5_secret', '', 1, '微信公众号秘钥', 'map', '地图配置');
INSERT INTO `sys_config` VALUES (70, 'huoshan_key', '', 1, '火山key', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (71, 'doubao_model', '', 1, '豆包模型', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (72, 'doubao_url', '', 1, '豆包调用地址', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (73, 'doubao_image_model', '', 1, '豆包 Seedream 图生图模型 ID，用于相册修复 images/generations 单图生图', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (74, 'file_cdn_domain', '', 1, 'OSS 文件公网访问域名，如 https://cdn.example.com；留空则使用 bucket 默认域名', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (75, 'doubao_img_url', '', 1, '豆包图片调用地址', 'sys', '系统配置');
INSERT INTO `sys_config` VALUES (76, 'aiphoto_balance_pay_enabled', '', 1, '是否展示余额支付：1=展示，0=不展示。关闭后用户端不展示余额支付，即便钱包有余额。', 'switch', '开关配置');
INSERT INTO `sys_config` VALUES (77, 'aiphoto_aliyun_express_appcode', '', 1, '阿里云快递查询 AppCode，用于同步物流轨迹；配额用尽或未配置时展示订单基础物流信息', 'logistics', '物流配置');
INSERT INTO `sys_config` VALUES (78, 'aiphoto_aliyun_express_api_url', '', 1, '阿里云快递查询接口地址，一般无需修改', 'logistics', '物流配置');
INSERT INTO `sys_config` VALUES (79, 'aiphoto_order_pay_expire_hours', '', 1, '待支付订单超时关单（小时），0 表示不自动关单', 'order', '订单配置');
INSERT INTO `sys_config` VALUES (80, 'aiphoto_order_auto_receive_days', '', 1, '发货后自动确认收货（天），0 表示不自动确认', 'order', '订单配置');
INSERT INTO `sys_config` VALUES (81, 'aiphoto_user_wallet_enabled', '', 1, '是否展示用户钱包：1=展示，0=不展示。关闭后用户端不展示我的钱包入口，且不可使用余额支付。', 'switch', '开关配置');
INSERT INTO `sys_config` VALUES (82, 'sys_withdraw_max', '', 1, '单次最大提现金额（元）', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (83, 'sys_withdraw_min', '', 1, '单次最小提现金额（元）', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (84, 'sys_withdraw_rate', '', 1, '提现手续费率，例如 0.01 表示 1%', 'withdraw', '提现配置');
INSERT INTO `sys_config` VALUES (85, 'aiphoto_notify_subscribe_template_id', '', 1, '小程序消息订阅模板ID，模板字段需包含 thing1、thing2、time3', 'notify', '消息推送');
INSERT INTO `sys_config` VALUES (86, 'sys_mp_login_enabled', '', 1, '是否开启公众号登录：1=开启，0=关闭。关闭后用户端微信公众号环境不展示微信登录，仅支持手机号密码登录。', 'switch', '开关配置');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典名称',
  `type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典类型',
  `code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典码',
  `value` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '字典值',
  `order_num` int(0) NULL DEFAULT 0 COMMENT '排序',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `del_flag` int(0) NULL DEFAULT 0 COMMENT '删除标记  -1：已删除  0：正常',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `type`(`type`, `code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '数据字典表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO `sys_dict` VALUES (1, '首页位置1', 'index_position', 'first', '1', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (2, '首页位置2', 'index_position', 'second', '2', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (3, '首页位置3', 'index_position', 'third', '3', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (4, '首页位置4', 'index_position', 'fourth', '4', 0, NULL, 0);
INSERT INTO `sys_dict` VALUES (5, '首页位置5', 'index_position', 'fifth', '5', 0, NULL, 0);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '请求参数',
  `time` bigint(0) NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 320 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, 'nyy', '修改菜单', 'com.sqx.modules.sys.controller.SysMenuController.update()', '[{\"menuId\":72,\"parentId\":0,\"name\":\"资料类型\",\"url\":\"locality\",\"perms\":\"\",\"type\":1,\"icon\":\"order\",\"orderNum\":5}]', 8, '192.168.0.110', '2024-06-11 15:40:00');

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `menu_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(0) NULL DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(0) NULL DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 349 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '菜单管理' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (300, 0, '数据统计', 'home', NULL, 1, 'tubiao', 1);
INSERT INTO `sys_menu` VALUES (301, 0, 'C端用户', 'userList', NULL, 1, 'admin', 2);
INSERT INTO `sys_menu` VALUES (302, 0, '修复业务', NULL, NULL, 0, 'zonghe', 3);
INSERT INTO `sys_menu` VALUES (303, 302, '修复服务', 'photoService', NULL, 1, 'bianji', 1);
INSERT INTO `sys_menu` VALUES (304, 302, '修复任务', 'photoTask', NULL, 1, 'config', 2);
INSERT INTO `sys_menu` VALUES (305, 302, '修复记录', 'photoRecord', NULL, 1, 'log', 3);
INSERT INTO `sys_menu` VALUES (306, 0, '订单中心', NULL, NULL, 0, 'ordercenter', 4);
INSERT INTO `sys_menu` VALUES (307, 306, '业务订单', 'photoOrder', NULL, 1, 'fenleilist', 1);
INSERT INTO `sys_menu` VALUES (308, 0, '评价与案例', NULL, NULL, 0, 'duanxin', 5);
INSERT INTO `sys_menu` VALUES (309, 308, '修复评价', 'photoReview', NULL, 1, 'bianji', 1);
INSERT INTO `sys_menu` VALUES (310, 308, '首页案例', 'photoCase', NULL, 1, 'peizhi', 2);
INSERT INTO `sys_menu` VALUES (311, 0, '内容配置', 'photoContent', NULL, 1, 'bianji', 6);
INSERT INTO `sys_menu` VALUES (312, 0, '系统管理', NULL, NULL, 0, 'zhedie', 11);
INSERT INTO `sys_menu` VALUES (313, 312, '管理员管理', 'user', 'sys:user:list', 1, 'yonghu', 1);
INSERT INTO `sys_menu` VALUES (314, 312, '角色管理', 'role', 'sys:role:list', 1, 'youxuan', 2);
INSERT INTO `sys_menu` VALUES (315, 312, '菜单管理', 'menu', 'sys:menu:list', 1, 'menu', 3);
INSERT INTO `sys_menu` VALUES (316, 312, '权限管理', 'permission', 'sys:menu:list', 1, 'suoding', 4);
INSERT INTO `sys_menu` VALUES (317, 312, '字典管理', 'dict', 'sys:dict:list', 1, 'tianjia', 5);
INSERT INTO `sys_menu` VALUES (318, 0, '系统配置', 'allocationList', 'sys:config:list', 1, 'system', 10);
INSERT INTO `sys_menu` VALUES (319, 312, '短信模板', 'smsTemplate', NULL, 1, NULL, 7);
INSERT INTO `sys_menu` VALUES (320, 312, '操作日志', 'log', 'sys:log:list', 1, NULL, 8);
INSERT INTO `sys_menu` VALUES (321, 313, '查看', NULL, 'sys:user:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (322, 313, '新增', NULL, 'sys:user:save', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (323, 313, '修改', NULL, 'sys:user:update', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (324, 313, '删除', NULL, 'sys:user:delete', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (325, 314, '查看', NULL, 'sys:role:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (326, 314, '新增', NULL, 'sys:role:save', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (327, 314, '修改', NULL, 'sys:role:update', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (328, 314, '删除', NULL, 'sys:role:delete', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (329, 315, '查看', NULL, 'sys:menu:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (330, 315, '新增', NULL, 'sys:menu:save', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (331, 315, '修改', NULL, 'sys:menu:update', 2, NULL, 2);
INSERT INTO `sys_menu` VALUES (332, 315, '删除', NULL, 'sys:menu:delete', 2, NULL, 3);
INSERT INTO `sys_menu` VALUES (333, 301, '查看', NULL, 'app:user:list', 2, NULL, 0);
INSERT INTO `sys_menu` VALUES (334, 301, '修改用户状态', NULL, 'app:user:update', 2, NULL, 1);
INSERT INTO `sys_menu` VALUES (335, 0, '会员管理', NULL, NULL, 0, 'mudedi', 5);
INSERT INTO `sys_menu` VALUES (336, 335, '会员套餐', 'vipPlan', NULL, 1, 'renwu', 1);
INSERT INTO `sys_menu` VALUES (337, 335, '会员权益', 'vipRights', NULL, 1, 'tianjia', 2);
INSERT INTO `sys_menu` VALUES (338, 0, '意见反馈', 'photoFeedback', NULL, 1, 'tianjia', 7);
INSERT INTO `sys_menu` VALUES (339, 335, '会员购买记录', 'vipOrder', NULL, 1, 'caiwu', 3);
INSERT INTO `sys_menu` VALUES (340, 0, '消息列表', 'photoMessageList', NULL, 1, 'xiaoxi', 9);
INSERT INTO `sys_menu` VALUES (341, 302, '冲印商品', 'photoPrint', NULL, 1, 'shangpin', 4);
INSERT INTO `sys_menu` VALUES (342, 0, '财务管理', NULL, NULL, 0, 'pdd', 8);
INSERT INTO `sys_menu` VALUES (343, 342, '提现管理', 'financeWithdraw', NULL, 1, 'editor', 1);
INSERT INTO `sys_menu` VALUES (344, 342, '用户钱包', 'userWallet', NULL, 1, 'caiwu', 2);
INSERT INTO `sys_menu` VALUES (345, 342, '资金明细', 'userWalletTransaction', NULL, 1, 'order', 3);
INSERT INTO `sys_menu` VALUES (346, 306, '售后管理', 'photoRefundApply', NULL, 1, 'log', 2);
INSERT INTO `sys_menu` VALUES (347, 315, '下拉选择', NULL, 'sys:menu:select', 2, NULL, 4);
INSERT INTO `sys_menu` VALUES (348, 315, '详情', NULL, 'sys:menu:info', 2, NULL, 5);

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'URL地址',
  `create_date` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '文件上传' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_oss
-- ----------------------------

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `role_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(0) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'super', 10, '2021-06-04 17:38:28');
INSERT INTO `sys_role` VALUES (4, '普通用户', '普通用户', 10, '2021-09-10 15:33:47');

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(0) NULL DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(0) NULL DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14496 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '角色与菜单对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (14403, 1, 300);
INSERT INTO `sys_role_menu` VALUES (14404, 1, 301);
INSERT INTO `sys_role_menu` VALUES (14405, 1, 333);
INSERT INTO `sys_role_menu` VALUES (14406, 1, 334);
INSERT INTO `sys_role_menu` VALUES (14407, 1, 302);
INSERT INTO `sys_role_menu` VALUES (14408, 1, 303);
INSERT INTO `sys_role_menu` VALUES (14409, 1, 304);
INSERT INTO `sys_role_menu` VALUES (14410, 1, 305);
INSERT INTO `sys_role_menu` VALUES (14411, 1, 306);
INSERT INTO `sys_role_menu` VALUES (14412, 1, 307);
INSERT INTO `sys_role_menu` VALUES (14413, 1, 308);
INSERT INTO `sys_role_menu` VALUES (14414, 1, 309);
INSERT INTO `sys_role_menu` VALUES (14415, 1, 310);
INSERT INTO `sys_role_menu` VALUES (14416, 1, 335);
INSERT INTO `sys_role_menu` VALUES (14417, 1, 336);
INSERT INTO `sys_role_menu` VALUES (14418, 1, 337);
INSERT INTO `sys_role_menu` VALUES (14419, 1, 311);
INSERT INTO `sys_role_menu` VALUES (14420, 1, 312);
INSERT INTO `sys_role_menu` VALUES (14421, 1, 313);
INSERT INTO `sys_role_menu` VALUES (14422, 1, 321);
INSERT INTO `sys_role_menu` VALUES (14423, 1, 322);
INSERT INTO `sys_role_menu` VALUES (14424, 1, 323);
INSERT INTO `sys_role_menu` VALUES (14425, 1, 324);
INSERT INTO `sys_role_menu` VALUES (14426, 1, 314);
INSERT INTO `sys_role_menu` VALUES (14427, 1, 325);
INSERT INTO `sys_role_menu` VALUES (14428, 1, 326);
INSERT INTO `sys_role_menu` VALUES (14429, 1, 327);
INSERT INTO `sys_role_menu` VALUES (14430, 1, 328);
INSERT INTO `sys_role_menu` VALUES (14431, 1, 315);
INSERT INTO `sys_role_menu` VALUES (14432, 1, 329);
INSERT INTO `sys_role_menu` VALUES (14433, 1, 330);
INSERT INTO `sys_role_menu` VALUES (14434, 1, 331);
INSERT INTO `sys_role_menu` VALUES (14435, 1, 332);
INSERT INTO `sys_role_menu` VALUES (14436, 1, 316);
INSERT INTO `sys_role_menu` VALUES (14437, 1, 317);
INSERT INTO `sys_role_menu` VALUES (14438, 1, 319);
INSERT INTO `sys_role_menu` VALUES (14439, 1, 320);
INSERT INTO `sys_role_menu` VALUES (14440, 1, 338);
INSERT INTO `sys_role_menu` VALUES (14441, 1, 318);
INSERT INTO `sys_role_menu` VALUES (14442, 1, -666666);
INSERT INTO `sys_role_menu` VALUES (14443, 4, 300);
INSERT INTO `sys_role_menu` VALUES (14444, 4, 301);
INSERT INTO `sys_role_menu` VALUES (14445, 4, 333);
INSERT INTO `sys_role_menu` VALUES (14446, 4, 334);
INSERT INTO `sys_role_menu` VALUES (14447, 4, 302);
INSERT INTO `sys_role_menu` VALUES (14448, 4, 303);
INSERT INTO `sys_role_menu` VALUES (14449, 4, 304);
INSERT INTO `sys_role_menu` VALUES (14450, 4, 305);
INSERT INTO `sys_role_menu` VALUES (14451, 4, 306);
INSERT INTO `sys_role_menu` VALUES (14452, 4, 307);
INSERT INTO `sys_role_menu` VALUES (14453, 4, 308);
INSERT INTO `sys_role_menu` VALUES (14454, 4, 309);
INSERT INTO `sys_role_menu` VALUES (14455, 4, 310);
INSERT INTO `sys_role_menu` VALUES (14456, 4, 335);
INSERT INTO `sys_role_menu` VALUES (14457, 4, 336);
INSERT INTO `sys_role_menu` VALUES (14458, 4, 337);
INSERT INTO `sys_role_menu` VALUES (14459, 4, 311);
INSERT INTO `sys_role_menu` VALUES (14460, 4, 312);
INSERT INTO `sys_role_menu` VALUES (14461, 4, 313);
INSERT INTO `sys_role_menu` VALUES (14462, 4, 321);
INSERT INTO `sys_role_menu` VALUES (14463, 4, 322);
INSERT INTO `sys_role_menu` VALUES (14464, 4, 323);
INSERT INTO `sys_role_menu` VALUES (14465, 4, 324);
INSERT INTO `sys_role_menu` VALUES (14466, 4, 314);
INSERT INTO `sys_role_menu` VALUES (14467, 4, 325);
INSERT INTO `sys_role_menu` VALUES (14468, 4, 326);
INSERT INTO `sys_role_menu` VALUES (14469, 4, 327);
INSERT INTO `sys_role_menu` VALUES (14470, 4, 328);
INSERT INTO `sys_role_menu` VALUES (14471, 4, 315);
INSERT INTO `sys_role_menu` VALUES (14472, 4, 329);
INSERT INTO `sys_role_menu` VALUES (14473, 4, 330);
INSERT INTO `sys_role_menu` VALUES (14474, 4, 331);
INSERT INTO `sys_role_menu` VALUES (14475, 4, 332);
INSERT INTO `sys_role_menu` VALUES (14476, 4, 316);
INSERT INTO `sys_role_menu` VALUES (14477, 4, 317);
INSERT INTO `sys_role_menu` VALUES (14478, 4, 319);
INSERT INTO `sys_role_menu` VALUES (14479, 4, 320);
INSERT INTO `sys_role_menu` VALUES (14480, 4, 338);
INSERT INTO `sys_role_menu` VALUES (14481, 4, 318);
INSERT INTO `sys_role_menu` VALUES (14482, 4, -666666);
INSERT INTO `sys_role_menu` VALUES (14483, 1, 339);
INSERT INTO `sys_role_menu` VALUES (14484, 1, 340);
INSERT INTO `sys_role_menu` VALUES (14485, 1, 341);
INSERT INTO `sys_role_menu` VALUES (14486, 1, 342);
INSERT INTO `sys_role_menu` VALUES (14487, 1, 343);
INSERT INTO `sys_role_menu` VALUES (14488, 1, 344);
INSERT INTO `sys_role_menu` VALUES (14489, 1, 345);
INSERT INTO `sys_role_menu` VALUES (14490, 1, 346);
INSERT INTO `sys_role_menu` VALUES (14491, 1, 347);
INSERT INTO `sys_role_menu` VALUES (14492, 1, 348);
INSERT INTO `sys_role_menu` VALUES (14494, 4, 347);
INSERT INTO `sys_role_menu` VALUES (14495, 4, 348);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '盐',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '手机号',
  `status` tinyint(0) NULL DEFAULT NULL COMMENT '状态  0：禁用   1：正常',
  `create_user_id` bigint(0) NULL DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `inviter_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '1cc7f0f4e29524bfbfb2a299dde135e6ebad047b2c0ef70eceb7fbc198293927', 'YKJpTRPDurwTYVsIhd0P', 'root', '13612345678', 1, 1, '2016-11-11 11:11:11', NULL);

-- ----------------------------
-- Table structure for sys_user_address
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_address`;
CREATE TABLE `sys_user_address`  (
  `address_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户姓名',
  `user_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户地址',
  `lng` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '经度',
  `lat` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '纬度',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '省',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '市',
  `county` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '区/县',
  `address_details` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '详细地址',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `is_default` int(0) NULL DEFAULT NULL COMMENT '默认地址 0：非默认   1：默认',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`address_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 680 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_address
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(0) NULL DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 34 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户与角色对应关系' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (2, 4, 1);
INSERT INTO `sys_user_role` VALUES (3, 5, 1);
INSERT INTO `sys_user_role` VALUES (5, 7, 1);
INSERT INTO `sys_user_role` VALUES (7, 9, 1);
INSERT INTO `sys_user_role` VALUES (8, 8, 1);
INSERT INTO `sys_user_role` VALUES (10, 11, 1);
INSERT INTO `sys_user_role` VALUES (20, 10, 1);
INSERT INTO `sys_user_role` VALUES (22, 2, 1);
INSERT INTO `sys_user_role` VALUES (28, 6, 1);
INSERT INTO `sys_user_role` VALUES (29, 13, 1);
INSERT INTO `sys_user_role` VALUES (30, 12, 4);
INSERT INTO `sys_user_role` VALUES (31, 14, 1);
INSERT INTO `sys_user_role` VALUES (32, 15, 1);
INSERT INTO `sys_user_role` VALUES (33, 16, 1);

-- ----------------------------
-- Table structure for sys_user_token
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_token`;
CREATE TABLE `sys_user_token`  (
  `user_id` bigint(0) NOT NULL,
  `token` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT 'token',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `token`(`token`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '系统用户Token' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_token
-- ----------------------------
INSERT INTO `sys_user_token` VALUES (1, 'e298806306da27085dd489d1cac6f0e3', '2025-09-04 02:36:03', '2025-09-03 14:36:03');
INSERT INTO `sys_user_token` VALUES (2, '40c75bb5ecabcd58d85427ba273e053d', '2026-05-07 02:50:43', '2026-05-06 14:50:43');
INSERT INTO `sys_user_token` VALUES (10, '8cc6d3486f037055b6aec13a006a4ac5', '2026-01-08 22:01:15', '2026-01-08 10:01:15');
INSERT INTO `sys_user_token` VALUES (14, 'f7e44a416273d2c29c3c4960c212a406', '2025-09-23 22:47:30', '2025-09-23 10:47:30');
INSERT INTO `sys_user_token` VALUES (15, '37c8cd572124baf67cbf5e9cbcae9df7', '2026-04-28 04:29:21', '2026-04-27 16:29:21');
INSERT INTO `sys_user_token` VALUES (16, 'd07276328045391eee874799664b9e47', '2026-01-09 04:08:57', '2026-01-08 16:08:57');

-- ----------------------------
-- Table structure for tb_coupon
-- ----------------------------
DROP TABLE IF EXISTS `tb_coupon`;
CREATE TABLE `tb_coupon`  (
  `coupon_id` int(0) NOT NULL AUTO_INCREMENT,
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券名称',
  `coupon_picture` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `valid_days` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '有效期天数',
  `min_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券可使用订单最低金额',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券抵扣金额',
  `delete_flag` int(0) NULL DEFAULT 0 COMMENT '是否删除 0未删除 -1已删除',
  `is_enable` int(0) NULL DEFAULT NULL COMMENT '是否启用 0未启用 1已启用',
  `coupon_type` int(0) NULL DEFAULT NULL COMMENT '优惠券类型 0全部可用 1活动优惠券',
  `max_receive` int(0) NULL DEFAULT NULL COMMENT '最多领取或购买数量(0为不限制数量)',
  `coupon_num` int(0) NULL DEFAULT NULL COMMENT '优惠券数量',
  PRIMARY KEY (`coupon_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_coupon
-- ----------------------------
INSERT INTO `tb_coupon` VALUES (18, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '1', 1.01, 1.00, 0, 1, NULL, 1, 93);
INSERT INTO `tb_coupon` VALUES (19, '新人注册优惠', 'https://tu.mianyazuju.com/2025/12/25/9f64055f-ea69-4a2c-b19a-7a1d1f7e1f44.png', '7', 100.00, 10.00, 0, 1, 1, 1, 94);
INSERT INTO `tb_coupon` VALUES (21, '扣完的优惠券', 'https://tu.mianyazuju.com/2026/01/08/17c7dacd-e37d-40c4-b6fc-2b5c627db4b5.jpg', '1', 1.01, 1.00, 0, 1, NULL, 0, 0);
INSERT INTO `tb_coupon` VALUES (22, '说说说', 'https://tu.mianyazuju.com/2026/01/08/82d25be5-80e7-4daa-8c59-015a38666bd3.jpg', '1', 1.02, 1.02, 0, 1, NULL, 0, 0);

-- ----------------------------
-- Table structure for tb_coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_coupon_user`;
CREATE TABLE `tb_coupon_user`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券名称',
  `coupon_picture` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '优惠券图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券领取时间',
  `employ_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券使用时间',
  `expiration_time` datetime(0) NULL DEFAULT NULL COMMENT '优惠券过期时间',
  `min_money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券可使用订单最低金额',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '优惠券金额',
  `status` int(0) NULL DEFAULT NULL COMMENT '优惠券状态 0正常  1已使用  2已失效',
  `valid_days` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '有效天数',
  `coupon_id` int(0) NULL DEFAULT NULL COMMENT '绑定的优惠券id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 162 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户优惠券' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_coupon_user
-- ----------------------------
INSERT INTO `tb_coupon_user` VALUES (141, 4, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2024-07-01 14:54:29', NULL, '2024-07-31 14:54:29', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (142, 1, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2024-07-03 20:09:24', NULL, '2024-07-04 20:09:24', 1.01, 1.00, 2, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (143, 10, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2024-07-11 16:52:11', NULL, '2024-07-12 16:52:11', 1.01, 1.00, 2, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (144, 10, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2024-07-15 09:25:11', NULL, '2024-07-16 09:25:11', 1.01, 1.00, 2, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (145, 13, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2024-07-23 14:01:01', NULL, '2024-07-24 14:01:01', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (146, 16, '新人注册优惠', '1.png', '2024-08-14 16:08:43', NULL, '2026-08-21 16:08:43', 1.00, 0.50, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (147, 15, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-09-11 14:10:30', NULL, '2025-09-12 14:10:30', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (148, 18, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-09-22 10:02:54', NULL, '2025-09-23 10:02:54', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (149, 20, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-11-17 17:51:30', NULL, '2025-11-18 17:51:30', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (150, 20, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-11-17 17:52:02', NULL, '2025-11-18 17:52:02', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (151, 18, '新人注册优惠', '1.png', '2025-11-18 13:36:23', NULL, '2025-11-25 13:36:23', 1.00, 0.50, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (152, 20, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-11-18 13:37:11', NULL, '2025-11-19 13:37:11', 1.01, 1.00, 0, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (153, 32, '新人注册优惠', '1.png', '2025-12-24 11:12:46', NULL, '2025-12-31 11:12:46', 100.00, 10.00, 1, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (154, 22, '新人注册优惠', '1.png', '2025-12-24 19:02:41', NULL, '2025-12-31 19:02:41', 1000.00, 100.00, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (155, 22, '新用户注册送优惠劵', 'https://shegnqx.oss-cn-beijing.aliyuncs.com/20240701/66a7a2011c0a4428811c3da6c40ebce0.png', '2025-12-24 19:02:42', NULL, '2025-12-25 19:02:42', 1.01, 1.00, 1, '1', 18);
INSERT INTO `tb_coupon_user` VALUES (156, 35, '新人注册优惠', 'https://tu.mianyazuju.com/2025/12/25/9f64055f-ea69-4a2c-b19a-7a1d1f7e1f44.png', '2025-12-25 09:48:09', NULL, '2026-01-01 09:48:09', 100.00, 10.00, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (157, 37, '新人注册优惠', 'https://tu.mianyazuju.com/2025/12/25/9f64055f-ea69-4a2c-b19a-7a1d1f7e1f44.png', '2025-12-26 19:24:16', NULL, '2026-01-02 19:24:16', 100.00, 10.00, 1, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (158, 39, '新人注册优惠', 'https://tu.mianyazuju.com/2025/12/25/9f64055f-ea69-4a2c-b19a-7a1d1f7e1f44.png', '2026-01-05 14:54:36', NULL, '2026-01-12 14:54:36', 100.00, 10.00, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (159, 42, '新人注册优惠', 'https://tu.mianyazuju.com/2025/12/25/9f64055f-ea69-4a2c-b19a-7a1d1f7e1f44.png', '2026-01-07 14:46:32', NULL, '2026-01-14 14:46:32', 100.00, 10.00, 0, '7', 19);
INSERT INTO `tb_coupon_user` VALUES (160, 22, '扣完的优惠券', 'https://tu.mianyazuju.com/2026/01/08/17c7dacd-e37d-40c4-b6fc-2b5c627db4b5.jpg', '2026-01-08 17:32:44', NULL, '2026-01-09 17:32:44', 1.01, 1.00, 0, '1', 21);
INSERT INTO `tb_coupon_user` VALUES (161, 39, '说说说', 'https://tu.mianyazuju.com/2026/01/08/82d25be5-80e7-4daa-8c59-015a38666bd3.jpg', '2026-01-08 18:01:07', NULL, '2026-01-09 18:01:07', 1.02, 1.02, 0, '1', 22);

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `user_id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '头像',
  `sex` int(0) NULL DEFAULT NULL COMMENT '性别 1男 2女',
  `age` int(0) NULL DEFAULT NULL COMMENT '年龄',
  `ma_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信小程序openId',
  `mp_open_id` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信公众号openId',
  `points` int(0) NULL DEFAULT 0 COMMENT '用户积分',
  `password` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '加密盐',
  `apple_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '苹果id',
  `sys_phone` int(0) NULL DEFAULT NULL COMMENT '手机类型 1安卓 2ios',
  `status` int(0) NULL DEFAULT 1 COMMENT '状态 1正常 2禁用',
  `platform` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '来源 APP 小程序  公众号',
  `cid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT 'app推送id',
  `is_send_msg` int(0) NULL DEFAULT NULL COMMENT '是否推送消息',
  `wx_img` varchar(600) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '微信提现图片',
  `user_type` int(0) NULL DEFAULT 0 COMMENT '用户类型 0未认证 1普通用户 2企业用户',
  `is_vip` int(0) NULL DEFAULT 0 COMMENT '是否是会员(0不是 1是)',
  `vip_expire_time` datetime(0) NULL DEFAULT NULL COMMENT '会员到期时间',
  `vip_end_time` datetime(0) NULL DEFAULT NULL COMMENT 'vip到期时间',
  `invitation_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '邀请码',
  `commission_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '佣金比例',
  `fei_rate` decimal(10, 2) NULL DEFAULT NULL COMMENT '非直属佣金',
  `publish_num` int(0) NULL DEFAULT 0 COMMENT '团游发布次数',
  `photo` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '背景图',
  `signature` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '个人签名',
  `inviter_user_id` bigint(0) NULL DEFAULT NULL COMMENT '邀请人用户id',
  `superior_invitation_code` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '上级邀请码',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `deposit` decimal(10, 2) NULL DEFAULT NULL COMMENT '保证金',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 56 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user
-- ----------------------------

-- ----------------------------
-- Table structure for tb_user_address
-- ----------------------------
DROP TABLE IF EXISTS `tb_user_address`;
CREATE TABLE `tb_user_address`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `receiver_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '收货人',
  `receiver_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '联系电话',
  `province` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '省',
  `city` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '市',
  `district` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '区',
  `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '详细地址',
  `is_default` int(0) NULL DEFAULT 0 COMMENT '是否默认 0否 1是',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户收货地址' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tb_user_address
-- ----------------------------

-- ----------------------------
-- Table structure for user_certification
-- ----------------------------
DROP TABLE IF EXISTS `user_certification`;
CREATE TABLE `user_certification`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '用户实名认证id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `user_type` int(0) NULL DEFAULT NULL COMMENT '认证类型  1普通用户 2企业用户',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '真实姓名|法人姓名',
  `identity_card_number` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '证件号码|法人身份证',
  `enterprise_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '企业名称',
  `enterprise_phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '企业联系电话',
  `business_license` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '营业执照',
  `business_license_img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '营业执照图片',
  `status` int(0) NULL DEFAULT NULL COMMENT '0待审核 1已通过 2未通过',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '审核原因',
  `identity_card_front` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '身份证正面图片',
  `identity_card_verso` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '身份证反面图片',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `enterprise_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '个人详细地址|企业地址',
  `is_submit` int(0) NULL DEFAULT 0 COMMENT '是否允许提交0是 1否',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '实名认证' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_certification
-- ----------------------------

-- ----------------------------
-- Table structure for user_device
-- ----------------------------
DROP TABLE IF EXISTS `user_device`;
CREATE TABLE `user_device`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `device_id` bigint(0) NOT NULL COMMENT '设备ID',
  `custom_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '自定义名称',
  `is_default` tinyint(0) NOT NULL DEFAULT 0 COMMENT '是否默认 1是 0否',
  `bind_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '绑定时间',
  `unbind_time` datetime(0) NULL DEFAULT NULL COMMENT '解绑时间',
  `status` tinyint(0) NOT NULL DEFAULT 1 COMMENT '状态 1已绑定 0已解绑',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_device_user`(`user_id`) USING BTREE,
  INDEX `idx_user_device_default`(`user_id`, `is_default`, `status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户设备绑定' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_device
-- ----------------------------
INSERT INTO `user_device` VALUES (1, 4747, 1, 'QN-Rope', 1, '2026-05-27 19:51:31', NULL, 1, '2026-05-27 19:51:31', '2026-05-27 19:51:30', 0);

-- ----------------------------
-- Table structure for user_feedback
-- ----------------------------
DROP TABLE IF EXISTS `user_feedback`;
CREATE TABLE `user_feedback`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '反馈类型',
  `contact` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '联系方式',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '反馈内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '图片JSON数组',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'PENDING' COMMENT '状态',
  `reply_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '回复内容',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_feedback_user`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户反馈' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_feedback
-- ----------------------------

-- ----------------------------
-- Table structure for user_member
-- ----------------------------
DROP TABLE IF EXISTS `user_member`;
CREATE TABLE `user_member`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '成员ID',
  `user_id` bigint(0) NOT NULL COMMENT '所属用户ID',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '成员姓名',
  `avatar` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '头像',
  `gender` tinyint(0) NULL DEFAULT 0 COMMENT '性别',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `height` decimal(5, 2) NULL DEFAULT NULL COMMENT '身高',
  `weight` decimal(5, 2) NULL DEFAULT NULL COMMENT '体重',
  `relation` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '关系',
  `remark` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  `create_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `del_flag` tinyint(0) NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_member_user`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户成员' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_member
-- ----------------------------

-- ----------------------------
-- Table structure for user_money
-- ----------------------------
DROP TABLE IF EXISTS `user_money`;
CREATE TABLE `user_money`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '钱包id',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '钱包金额',
  `user_id` bigint(0) NULL DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '用户钱包' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money
-- ----------------------------

-- ----------------------------
-- Table structure for user_money_details
-- ----------------------------
DROP TABLE IF EXISTS `user_money_details`;
CREATE TABLE `user_money_details`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '钱包详情id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `by_user_id` int(0) NULL DEFAULT NULL COMMENT '邀请用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `classify` int(0) NULL DEFAULT NULL COMMENT '用途 1购买会员 2支付订单',
  `type` int(0) NULL DEFAULT NULL COMMENT '类型 1增加 2减少',
  `state` int(0) NULL DEFAULT 1 COMMENT '状态 1待支付 2已到账 3取消',
  `money` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `user_level` int(0) NULL DEFAULT NULL COMMENT '1一级 2二级',
  `relation_id` int(0) NULL DEFAULT NULL COMMENT '关联id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1779 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '钱包明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_money_details
-- ----------------------------

-- ----------------------------
-- Table structure for user_points_detail
-- ----------------------------
DROP TABLE IF EXISTS `user_points_detail`;
CREATE TABLE `user_points_detail`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '标题',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '内容',
  `points` int(0) NULL DEFAULT NULL COMMENT '积分',
  `type` tinyint(1) NOT NULL COMMENT '类型 1: 增加 2: 减少',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 97 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '积分明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_points_detail
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet`;
CREATE TABLE `user_wallet`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '钱包ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '钱包余额（单位：元）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户钱包主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet
-- ----------------------------

-- ----------------------------
-- Table structure for user_wallet_transaction
-- ----------------------------
DROP TABLE IF EXISTS `user_wallet_transaction`;
CREATE TABLE `user_wallet_transaction`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '交易记录ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `transaction_type` int(0) NULL DEFAULT NULL COMMENT '交易类型: 1=充值, 2=消费, 3=退款, 5=系统调整, 6=退保证金',
  `amount` decimal(10, 2) NOT NULL COMMENT '交易金额（正数）',
  `direction` int(0) NULL DEFAULT NULL COMMENT '资金流向: 1=收入, 2=支出',
  `biz_type` int(0) NULL DEFAULT NULL COMMENT '业务类型: 1=会员购买, 2=订单支付, 3=活动奖励, 5=退款, 6=退保证金',
  `biz_id` bigint(0) NULL DEFAULT NULL COMMENT '关联业务ID',
  `status` int(0) NULL DEFAULT 2 COMMENT '状态: 1=待处理, 2=已完成, 3=已取消, 4=失败',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易标题',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '交易描述',
  `extra_data` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '扩展信息',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户钱包交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_wallet_transaction
-- ----------------------------

-- ----------------------------
-- Table structure for verify_code
-- ----------------------------
DROP TABLE IF EXISTS `verify_code`;
CREATE TABLE `verify_code`  (
  `id` bigint(0) NOT NULL COMMENT 'id',
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '手机号',
  `code` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '验证码',
  `status` tinyint(1) NOT NULL COMMENT '状态 1: 未使用 2: 已使用',
  `expire_time` datetime(0) NULL DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '验证码' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of verify_code
-- ----------------------------

-- ----------------------------
-- Table structure for vip_plan
-- ----------------------------
DROP TABLE IF EXISTS `vip_plan`;
CREATE TABLE `vip_plan`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '会员名称',
  `month` int(0) NULL DEFAULT NULL COMMENT '月数',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '会员价格',
  `original_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '原价',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '会员套餐\r\n' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_plan
-- ----------------------------
INSERT INTO `vip_plan` VALUES (2, '普通月卡', 1, 0.02, 100.00, 1, '2025-08-07 16:50:06', '2026-07-01 21:01:12');
INSERT INTO `vip_plan` VALUES (3, '普通季卡', 3, 30.00, 200.00, 2, '2025-08-07 16:50:06', '2023-07-14 11:15:27');
INSERT INTO `vip_plan` VALUES (4, '半年卡', 6, 60.00, 300.00, 3, '2025-08-07 16:50:06', '2023-07-14 11:15:41');
INSERT INTO `vip_plan` VALUES (5, '两年卡', 24, 200.00, 400.00, 4, '2025-08-07 16:50:06', '2023-07-14 11:15:55');

-- ----------------------------
-- Table structure for vip_rights
-- ----------------------------
DROP TABLE IF EXISTS `vip_rights`;
CREATE TABLE `vip_rights`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `img` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL COMMENT '图标',
  `name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '名称',
  `sort` int(0) NULL DEFAULT NULL COMMENT '排序',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '会员特权' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_rights
-- ----------------------------
INSERT INTO `vip_rights` VALUES (1, 'https://tu.mianyazuju.com/2026/07/08/f92ded1a-e042-46d9-b8ac-093120daa069.png', '无广告体验', 4, '2025-09-03 20:43:59', '2026-07-08 15:36:42');
INSERT INTO `vip_rights` VALUES (3, 'https://tu.mianyazuju.com/2026/07/08/63c59076-f190-4ab8-a0be-c59141f6151d.png', '智能上色免费', 3, '2025-12-18 10:36:00', '2026-07-08 15:36:21');
INSERT INTO `vip_rights` VALUES (4, 'https://tu.mianyazuju.com/2026/07/08/5513879b-34f6-43d2-b872-17d132485432.png', '高清无损导出', 2, '2025-12-18 10:36:19', '2026-07-08 15:36:01');
INSERT INTO `vip_rights` VALUES (5, 'https://tu.mianyazuju.com/2026/07/08/6d1cce81-112b-4d5a-8009-b60a5c67060e.png', '无限基础修复', 1, '2025-12-18 10:36:44', '2026-07-08 15:35:40');

-- ----------------------------
-- Table structure for withdraw_record
-- ----------------------------
DROP TABLE IF EXISTS `withdraw_record`;
CREATE TABLE `withdraw_record`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(0) NOT NULL COMMENT '用户id',
  `amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '金额',
  `actual_amount` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际到账金额',
  `service_fee` decimal(10, 2) NULL DEFAULT NULL COMMENT '手续费',
  `status` int(0) NULL DEFAULT NULL COMMENT '状态 1发起提现 2提现成功 3拒绝提现',
  `reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '拒绝理由',
  `account_type` int(0) NULL DEFAULT NULL COMMENT '提现账户 1微信 2支付宝',
  `withdraw_time` datetime(0) NULL DEFAULT NULL COMMENT '转账时间',
  `create_time` datetime(0) NOT NULL COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现记录' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdraw_record
-- ----------------------------

-- ----------------------------
-- Table structure for withdrawal_account
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_account`;
CREATE TABLE `withdrawal_account`  (
  `id` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(0) NOT NULL COMMENT '用户ID',
  `account_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL DEFAULT NULL COMMENT '账户名称',
  `account_number` text CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL COMMENT '账户账号',
  `type` tinyint(0) NOT NULL COMMENT '账户类型: 1 微信 2 支付宝',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_bin COMMENT = '提现账号' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdrawal_account
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
