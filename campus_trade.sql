/*
 Navicat Premium Data Transfer

 Source Server         : 1
 Source Server Type    : MySQL
 Source Server Version : 80011
 Source Host           : localhost:3306
 Source Schema         : campus_trade

 Target Server Type    : MySQL
 Target Server Version : 80011
 File Encoding         : 65001

 Date: 10/01/2026 16:23:31
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物品分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '教材书籍', 1, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (2, '电子产品', 2, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (3, '生活用品', 3, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (4, '服饰鞋包', 4, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (5, '运动器材', 5, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (6, '美妆护肤', 6, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (7, '票券卡类', 7, 1, '2026-01-05 22:30:32');
INSERT INTO `category` VALUES (8, '其他', 99, 1, '2026-01-05 22:30:32');

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `session_id` bigint(20) NOT NULL COMMENT '会话ID',
  `sender_id` bigint(20) NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收者ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `msg_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '消息类型：1文本 2图片',
  `is_read` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否已读：0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id` ASC) USING BTREE,
  INDEX `idx_sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `idx_receiver_id`(`receiver_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (1, 1, 3, 4, '你好，请问高数书还在吗？', 1, 1, '2026-01-04 14:00:00');
INSERT INTO `chat_message` VALUES (2, 1, 4, 3, '在的，九成新，有少量笔记', 1, 1, '2026-01-04 14:05:00');
INSERT INTO `chat_message` VALUES (3, 1, 3, 4, '可以便宜点吗？30块行不行？', 1, 1, '2026-01-04 14:10:00');
INSERT INTO `chat_message` VALUES (4, 1, 4, 3, '最低35，真的很新了', 1, 1, '2026-01-04 14:15:00');
INSERT INTO `chat_message` VALUES (5, 1, 3, 4, '好的，那我们下午3点在教学楼见', 1, 1, '2026-01-04 14:30:00');
INSERT INTO `chat_message` VALUES (6, 2, 6, 5, '鞋子还在吗？', 1, 1, '2026-01-05 09:30:00');
INSERT INTO `chat_message` VALUES (7, 2, 5, 6, '在的，42码，穿过几次', 1, 1, '2026-01-05 09:35:00');
INSERT INTO `chat_message` VALUES (8, 2, 6, 5, '好的，我要了', 1, 1, '2026-01-05 09:40:00');
INSERT INTO `chat_message` VALUES (9, 3, 3, 7, '教授，书还有吗？', 1, 1, '2026-01-06 09:00:00');
INSERT INTO `chat_message` VALUES (10, 3, 7, 3, '有的，全新未拆封', 1, 1, '2026-01-06 09:05:00');
INSERT INTO `chat_message` VALUES (11, 3, 3, 7, '太好了，我下单了', 1, 1, '2026-01-06 09:10:00');
INSERT INTO `chat_message` VALUES (12, 4, 4, 9, '键盘手感怎么样？', 1, 1, '2026-01-05 13:30:00');
INSERT INTO `chat_message` VALUES (13, 4, 9, 4, '红轴的，打字很舒服', 1, 1, '2026-01-05 13:35:00');
INSERT INTO `chat_message` VALUES (14, 4, 4, 9, '好的，我考虑一下', 1, 0, '2026-01-05 13:40:00');
INSERT INTO `chat_message` VALUES (15, 5, 10, 4, '台灯还在吗？想买', 1, 1, '2026-01-06 08:30:00');
INSERT INTO `chat_message` VALUES (16, 5, 4, 10, '在的，功能都正常', 1, 1, '2026-01-06 08:35:00');
INSERT INTO `chat_message` VALUES (17, 6, 8, 6, '羽毛球拍能便宜点吗？', 1, 1, '2026-01-06 10:30:00');
INSERT INTO `chat_message` VALUES (18, 6, 6, 8, '最低100，送球一筒', 1, 1, '2026-01-06 10:35:00');
INSERT INTO `chat_message` VALUES (19, 6, 8, 6, '好的，我下单了', 1, 0, '2026-01-06 10:40:00');
INSERT INTO `chat_message` VALUES (20, 7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 1, '2026-01-07 18:10:20');
INSERT INTO `chat_message` VALUES (21, 7, 2, 5, '/files/bussiness/chat_image/eac9a996416d451f8f354b88e26cbba3_201284432725791.jpeg', 2, 1, '2026-01-07 18:10:38');
INSERT INTO `chat_message` VALUES (22, 7, 2, 5, '[物品咨询] 考研资料大礼包 ¥200.00', 1, 1, '2026-01-07 18:30:50');
INSERT INTO `chat_message` VALUES (23, 7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 1, '2026-01-07 18:32:31');
INSERT INTO `chat_message` VALUES (24, 7, 2, 5, '傻逼', 1, 1, '2026-01-07 18:32:37');
INSERT INTO `chat_message` VALUES (25, 7, 2, 5, '11', 1, 1, '2026-01-07 18:36:35');
INSERT INTO `chat_message` VALUES (26, 7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 1, '2026-01-08 10:52:18');
INSERT INTO `chat_message` VALUES (27, 7, 5, 2, '666', 1, 1, '2026-01-08 10:53:33');
INSERT INTO `chat_message` VALUES (28, 7, 5, 2, '/files/bussiness/chat_image/ec87c5c4f8e540b79778375be159d596_235094898843958.jpeg', 2, 1, '2026-01-08 10:53:44');
INSERT INTO `chat_message` VALUES (29, 8, 2, 7, '[物品咨询] 健身房月卡 ¥80.00', 1, 0, '2026-01-08 12:12:05');
INSERT INTO `chat_message` VALUES (30, 9, 5, 7, '[物品咨询] 健身房月卡 ¥80.00', 1, 0, '2026-01-08 12:22:01');
INSERT INTO `chat_message` VALUES (31, 9, 5, 7, '你好', 1, 0, '2026-01-08 12:22:05');
INSERT INTO `chat_message` VALUES (32, 9, 5, 7, '/files/bussiness/chat_image/b50ba065b96c4290b05b4737b5257212_240402853881000.jpg', 2, 0, '2026-01-08 12:22:12');
INSERT INTO `chat_message` VALUES (33, 7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 0, '2026-01-10 15:14:05');
INSERT INTO `chat_message` VALUES (34, 7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 0, '2026-01-10 15:17:02');
INSERT INTO `chat_message` VALUES (35, 10, 4, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', 1, 1, '2026-01-10 15:57:27');
INSERT INTO `chat_message` VALUES (36, 10, 4, 5, '你好', 1, 1, '2026-01-10 15:57:37');
INSERT INTO `chat_message` VALUES (37, 10, 5, 4, '你好', 1, 0, '2026-01-10 15:58:21');

-- ----------------------------
-- Table structure for chat_session
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user1_id` bigint(20) NOT NULL COMMENT '用户1 ID',
  `user2_id` bigint(20) NOT NULL COMMENT '用户2 ID',
  `last_message` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '最后一条消息',
  `last_time` datetime NULL DEFAULT NULL COMMENT '最后消息时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user1_id`(`user1_id` ASC) USING BTREE,
  INDEX `idx_user2_id`(`user2_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '聊天会话表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of chat_session
-- ----------------------------
INSERT INTO `chat_session` VALUES (1, 3, 4, '好的，那我们下午3点在教学楼见', '2026-01-04 14:30:00', '2026-01-04 14:00:00');
INSERT INTO `chat_session` VALUES (2, 6, 5, '鞋子还在吗？', '2026-01-05 09:30:00', '2026-01-05 09:30:00');
INSERT INTO `chat_session` VALUES (3, 3, 7, '教授，书还有吗？', '2026-01-06 09:00:00', '2026-01-06 09:00:00');
INSERT INTO `chat_session` VALUES (4, 4, 9, '键盘手感怎么样？', '2026-01-05 13:30:00', '2026-01-05 13:30:00');
INSERT INTO `chat_session` VALUES (5, 10, 4, '台灯还在吗？想买', '2026-01-06 08:30:00', '2026-01-06 08:30:00');
INSERT INTO `chat_session` VALUES (6, 8, 6, '羽毛球拍能便宜点吗？', '2026-01-06 10:30:00', '2026-01-06 10:30:00');
INSERT INTO `chat_session` VALUES (7, 2, 5, '[物品咨询] iPad Air 4 64G ¥2800.00', '2026-01-10 15:17:02', '2026-01-07 18:10:20');
INSERT INTO `chat_session` VALUES (8, 2, 7, '[物品咨询] 健身房月卡 ¥80.00', '2026-01-08 12:12:05', '2026-01-08 12:12:05');
INSERT INTO `chat_session` VALUES (9, 5, 7, '[图片]', '2026-01-08 12:22:12', '2026-01-08 12:22:01');
INSERT INTO `chat_session` VALUES (10, 4, 5, '你好', '2026-01-10 15:58:21', '2026-01-10 15:57:27');

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `type` tinyint(4) NOT NULL DEFAULT 5 COMMENT '类型：1配送问题 2支付问题 3认证问题 4举报 5其他',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '反馈内容',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '截图URL列表(JSON数组)',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1处理中 2已处理',
  `reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '管理员回复',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户反馈表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of feedback
-- ----------------------------
INSERT INTO `feedback` VALUES (1, 3, 1, '反反复复方法反反复复111', NULL, 2, '6', '2026-01-06 12:12:13', '2026-01-06 11:57:43');
INSERT INTO `feedback` VALUES (2, 3, 1, '33333333333', '[\"/files/bussiness/feedback_image/efee575ef1854af5a9f2018e617c7f75_147478557930583.jpeg\"]', 0, NULL, NULL, '2026-01-06 12:09:23');
INSERT INTO `feedback` VALUES (3, 4, 2, '支付的时候一直显示失败，但是钱已经扣了', NULL, 2, '您好，经核实您的支付已成功，订单状态已更新，请刷新查看。', '2026-01-05 10:00:00', '2026-01-04 16:00:00');
INSERT INTO `feedback` VALUES (4, 5, 1, '配送员迟到了半小时，态度还不好', NULL, 1, NULL, NULL, '2026-01-05 13:00:00');
INSERT INTO `feedback` VALUES (5, 6, 3, '认证一直不通过，学生证照片很清晰啊', NULL, 2, '您好，请重新上传正面清晰的学生证照片，确保信息完整可见。', '2026-01-05 15:00:00', '2026-01-05 11:00:00');
INSERT INTO `feedback` VALUES (6, 8, 4, '有人在平台上卖假货，物品ID是xxx', NULL, 0, NULL, NULL, '2026-01-06 09:00:00');
INSERT INTO `feedback` VALUES (7, 9, 5, '建议增加物品收藏功能', NULL, 2, '感谢您的建议，我们会在后续版本中考虑添加此功能。', '2026-01-06 16:00:00', '2026-01-06 10:00:00');
INSERT INTO `feedback` VALUES (8, 10, 1, '约定的自提时间卖家没来', NULL, 2, '人才', '2026-01-08 10:30:50', '2026-01-07 09:00:00');

-- ----------------------------
-- Table structure for goods
-- ----------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '主键ID(UUID)',
  `user_id` bigint(20) NOT NULL COMMENT '发布者ID',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '描述',
  `price` decimal(10, 2) NOT NULL COMMENT '自提价格',
  `college` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '所属学院',
  `pickup_address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '自提地点',
  `support_delivery` tinyint(4) NOT NULL DEFAULT 0 COMMENT '支持配送：0否 1是',
  `audit_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '审核状态：0待审核 1通过 2拒绝',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0下架 1上架 2已售出',
  `is_top` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否置顶：0否 1是',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_audit_status`(`audit_status` ASC) USING BTREE,
  INDEX `idx_college`(`college` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物品表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of goods
-- ----------------------------
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-111111111111', 4, 1, '高等数学同济版上下册', '九成新，有少量笔记，适合考研复习', 35.00, '软件学院', '3号教学楼门口', 1, 1, 2, 0, 25, '2026-01-03 14:00:00', '2026-01-04 16:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-222222222222', 5, 2, 'iPad Air 4 64G', '2022年购入，无划痕，配件齐全', 2800.00, '电子信息学院', '体育馆入口', 1, 1, 1, 1, 181, '2026-01-04 10:30:00', '2026-01-04 10:30:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-333333333333', 4, 3, '台灯+插排套装', '宿舍用品，毕业清仓', 25.00, '软件学院', '3号食堂门口', 0, 1, 2, 0, 20, '2026-01-04 11:00:00', '2026-01-04 11:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-444444444444', 7, 1, '计算机网络教材', '谢希仁第七版，全新未拆封', 45.00, '计算机学院', '教师公寓A栋', 1, 1, 2, 0, 32, '2026-01-04 14:00:00', '2026-01-06 14:30:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-555555555555', 5, 4, 'Nike运动鞋42码', '穿过几次，九成新', 180.00, '电子信息学院', '体育馆入口', 1, 1, 2, 0, 45, '2026-01-05 09:00:00', '2026-01-05 12:30:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-666666666666', 6, 5, '羽毛球拍两支', '尤尼克斯入门款，送球一筒', 120.00, '机械学院', '5号教学楼大厅', 0, 1, 1, 0, 35, '2026-01-05 10:00:00', '2026-01-05 10:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-777777777777', 9, 2, '机械键盘Cherry红轴', '用了半年，手感很好', 350.00, '数学学院', '男生宿舍8号楼', 1, 1, 1, 0, 69, '2026-01-05 14:00:00', '2026-01-05 14:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-888888888888', 4, 6, '护肤品套装', '全新未开封，送人的不需要', 150.00, '软件学院', '3号食堂门口', 1, 1, 2, 0, 26, '2026-01-06 09:00:00', '2026-01-06 09:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-999999999999', 7, 7, '健身房月卡', '还剩20天，低价转让', 80.00, '计算机学院', '教师公寓A栋', 0, 1, 2, 0, 45, '2026-01-06 10:00:00', '2026-01-06 10:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-aaaaaaaaaaaa', 5, 8, '考研资料大礼包', '学校送的考研资料大礼包', 200.00, '电子信息学院', '图书馆门口', 1, 1, 1, 0, 93, '2026-01-06 11:00:00', '2026-01-06 11:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-bbbbbbbbbbbb', 9, 2, '小米手环7', '全新未拆封', 150.00, '数学学院', '男生宿舍8号楼', 1, 1, 1, 0, 5, '2026-01-07 08:00:00', '2026-01-07 08:00:00');
INSERT INTO `goods` VALUES ('a1b2c3d4-e5f6-7890-abcd-cccccccccccc', 6, 3, '电热水壶', '用了一学期，功能正常', 30.00, '机械学院', '5号教学楼大厅', 0, 2, 0, 0, 3, '2026-01-07 09:00:00', '2026-01-07 09:00:00');
INSERT INTO `goods` VALUES ('f247930a-f338-401a-98b5-1d5252efeb19', 2, 1, '考研数学660', '考研数学660，刚买的，不考了', 20.00, '计算机', '1号教学楼楼下', 1, 1, 2, 0, 8, '2026-01-06 09:55:36', '2026-01-06 09:55:36');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '状态：0下架 1发布',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '公告表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '校园二手交易平台使用须知', '欢迎使用校园二手交易平台！请在交易前完成校园认证，交易时注意核实物品信息，选择安全的交易地点。如遇问题请及时联系管理员。', 1, '2026-01-05 22:30:32', '2026-01-05 22:30:32');
INSERT INTO `notice` VALUES (2, '防诈骗提醒', '请勿在平台外进行交易，不要轻信低价诱惑，不要提前转账。所有交易请通过平台完成，确保资金安全。', 1, '2026-01-05 22:30:32', '2026-01-05 22:30:32');
INSERT INTO `notice` VALUES (4, '寒假期间交易须知', '寒假期间（1月15日-2月25日），平台正常运营，但配送服务暂停，请选择自提方式交易。如有问题请联系管理员。', 1, '2026-01-06 10:00:00', '2026-01-06 10:00:00');
INSERT INTO `notice` VALUES (5, '新功能上线：敏感词过滤', '为营造良好的交易环境，平台已上线敏感词过滤功能，发布物品、发送消息时请注意用语规范。', 1, '2026-01-07 09:00:00', '2026-01-07 09:00:00');
INSERT INTO `notice` VALUES (6, '系统维护通知', '平台将于1月10日凌晨2:00-4:00进行系统维护，届时将暂停服务，请提前安排好您的交易。', 0, '2026-01-07 10:00:00', '2026-01-07 10:00:00');

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单编号',
  `buyer_id` bigint(20) NOT NULL COMMENT '买家ID',
  `seller_id` bigint(20) NOT NULL COMMENT '卖家ID',
  `goods_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品ID',
  `goods_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品标题',
  `goods_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '物品图片',
  `goods_price` decimal(10, 2) NOT NULL COMMENT '物品价格',
  `delivery_type` tinyint(4) NOT NULL DEFAULT 1 COMMENT '配送方式：1自提 2配送',
  `delivery_fee` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '跑腿费',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '总金额',
  `pay_type` tinyint(4) NULL DEFAULT NULL COMMENT '支付方式：1微信 2支付宝',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '收货/自提地址',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `delivery_time` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '约定时间',
  `status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '状态：0待支付 1待收货 2已完成 3已取消 4售后中',
  `pay_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `receive_time` datetime NULL DEFAULT NULL COMMENT '收货时间',
  `cancel_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '取消原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_buyer_id`(`buyer_id` ASC) USING BTREE,
  INDEX `idx_seller_id`(`seller_id` ASC) USING BTREE,
  INDEX `idx_goods_id`(`goods_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (1, '20260106112756075BAC', 3, 2, 'f247930a-f338-401a-98b5-1d5252efeb19', '考研数学660', '/files/bussiness/goods_image/e6c40488562c4fdfb3499015a2e47824_139438016726041.jpg', 20.00, 2, 5.00, 25.00, 1, '1号教学楼楼下', 'jx', '13123456789', '', 1, '2026-01-06 11:38:32', NULL, NULL, '2026-01-06 11:27:57', '2026-01-06 11:38:32');
INSERT INTO `order` VALUES (2, '20260104150000001ABC', 3, 4, 'a1b2c3d4-e5f6-7890-abcd-111111111111', '高等数学同济版上下册', NULL, 35.00, 1, 0.00, 35.00, 1, '3号教学楼门口', '李明', '13800000002', '下午3点', 2, '2026-01-04 15:05:00', '2026-01-04 16:00:00', NULL, '2026-01-04 15:00:00', '2026-01-04 16:00:00');
INSERT INTO `order` VALUES (3, '20260105100000002DEF', 6, 5, 'a1b2c3d4-e5f6-7890-abcd-555555555555', 'Nike运动鞋42码', NULL, 180.00, 2, 5.00, 185.00, 1, '5号教学楼大厅', '刘洋', '13800000005', '中午12点', 2, '2026-01-05 10:10:00', '2026-01-05 12:30:00', NULL, '2026-01-05 10:00:00', '2026-01-05 12:30:00');
INSERT INTO `order` VALUES (4, '20260105140000003GHI', 4, 9, 'a1b2c3d4-e5f6-7890-abcd-777777777777', '机械键盘Cherry红轴', NULL, 350.00, 1, 0.00, 350.00, 1, '男生宿舍8号楼', '王芳', '13800000003', '晚上7点', 1, '2026-01-05 14:10:00', NULL, NULL, '2026-01-05 14:00:00', '2026-01-05 14:10:00');
INSERT INTO `order` VALUES (5, '20260106090000004JKL', 10, 4, 'a1b2c3d4-e5f6-7890-abcd-333333333333', '台灯+插排套装', NULL, 25.00, 1, 0.00, 25.00, NULL, '3号食堂门口', '周杰', '13800000009', '上午10点', 3, NULL, NULL, '订单超时未支付，系统自动取消', '2026-01-06 09:00:00', '2026-01-07 22:10:00');
INSERT INTO `order` VALUES (6, '20260106100000005MNO', 3, 7, 'a1b2c3d4-e5f6-7890-abcd-444444444444', '计算机网络教材', NULL, 45.00, 2, 5.00, 50.00, 1, '2号宿舍楼下', '李明', '13800000002', '下午2点', 2, '2026-01-06 10:10:00', '2026-01-06 14:30:00', NULL, '2026-01-06 10:00:00', '2026-01-06 14:30:00');
INSERT INTO `order` VALUES (7, '20260106110000006PQR', 8, 6, 'a1b2c3d4-e5f6-7890-abcd-666666666666', '羽毛球拍两支', NULL, 120.00, 1, 0.00, 120.00, 1, '5号教学楼大厅', '赵静', '13800000007', '下午4点', 3, NULL, NULL, '买错了，不需要了', '2026-01-06 11:00:00', '2026-01-06 11:30:00');
INSERT INTO `order` VALUES (8, '20260107080000007STU', 5, 9, 'a1b2c3d4-e5f6-7890-abcd-777777777777', '机械键盘Cherry红轴', NULL, 350.00, 2, 5.00, 355.00, 1, '体育馆入口', '张伟', '13800000004', '中午12点', 1, '2026-01-07 08:10:00', NULL, NULL, '2026-01-07 08:00:00', '2026-01-07 08:10:00');
INSERT INTO `order` VALUES (9, '20260108105357CF4ACE', 5, 4, 'a1b2c3d4-e5f6-7890-abcd-333333333333', '台灯+插排套装', NULL, 25.00, 1, 0.00, 25.00, 2, '3号食堂门口', '张伟', '13800000004', '', 2, '2026-01-08 10:54:01', '2026-01-08 10:54:55', NULL, '2026-01-08 10:53:57', '2026-01-08 10:54:55');
INSERT INTO `order` VALUES (10, '20260108122153F1294E', 5, 7, 'a1b2c3d4-e5f6-7890-abcd-999999999999', '健身房月卡', NULL, 80.00, 1, 0.00, 80.00, 1, '体育馆入口', '张伟', '13800000004', '', 1, '2026-01-08 12:21:56', NULL, NULL, '2026-01-08 12:21:53', '2026-01-08 12:21:56');
INSERT INTO `order` VALUES (11, '20260110154958346005', 2, 4, 'a1b2c3d4-e5f6-7890-abcd-888888888888', '护肤品套装', '/files/bussiness/goods_image/8b093b35750443aa952b8b079a120ff1_288357087769125.jpg', 150.00, 2, 5.00, 155.00, 1, '3号食堂门口', 'jx', '13123456789', '', 1, '2026-01-10 15:50:16', NULL, NULL, '2026-01-10 15:49:59', '2026-01-10 15:50:16');

-- ----------------------------
-- Table structure for order_review
-- ----------------------------
DROP TABLE IF EXISTS `order_review`;
CREATE TABLE `order_review`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint(20) NOT NULL COMMENT '订单ID',
  `buyer_id` bigint(20) NOT NULL COMMENT '买家ID',
  `seller_id` bigint(20) NOT NULL COMMENT '卖家ID',
  `integrity_score` tinyint(4) NOT NULL DEFAULT 5 COMMENT '诚信评分(1-5)',
  `description_score` tinyint(4) NOT NULL DEFAULT 5 COMMENT '描述相符(1-5)',
  `delivery_score` tinyint(4) NOT NULL DEFAULT 5 COMMENT '配送服务(1-5)',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_seller_id`(`seller_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单评价表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of order_review
-- ----------------------------
INSERT INTO `order_review` VALUES (1, 2, 3, 4, 5, 5, 5, '书很新，卖家很热情，下次还来！', '2026-01-04 17:00:00');
INSERT INTO `order_review` VALUES (2, 3, 6, 5, 5, 4, 5, '鞋子不错，就是有点小瑕疵，整体满意', '2026-01-05 13:00:00');
INSERT INTO `order_review` VALUES (3, 6, 3, 7, 5, 5, 5, '教授人很好，书也是全新的，强烈推荐！', '2026-01-06 15:00:00');
INSERT INTO `order_review` VALUES (4, 9, 5, 4, 5, 5, 5, '还行', '2026-01-08 10:55:02');

-- ----------------------------
-- Table structure for sensitive_word
-- ----------------------------
DROP TABLE IF EXISTS `sensitive_word`;
CREATE TABLE `sensitive_word`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `word` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '敏感词',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_word`(`word` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '敏感词表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sensitive_word
-- ----------------------------
INSERT INTO `sensitive_word` VALUES (1, '赌博', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (2, '代写', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (3, '作弊', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (4, '枪支', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (5, '毒品', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (6, '色情', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (7, '诈骗', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (8, '传销', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (10, '假货', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (11, '仿品', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (12, '高仿', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (13, '代考', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (14, '答案', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (15, '挂科', '2026-01-07 09:00:00');
INSERT INTO `sensitive_word` VALUES (16, '傻逼', '2026-01-07 18:36:01');

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置键',
  `config_value` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配置值',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'delivery_fee', '5', '校园跑腿费金额(元)', '2026-01-05 22:30:32');
INSERT INTO `sys_config` VALUES (2, 'pay_limit', '5000', '单笔支付上限(元)', '2026-01-05 22:30:32');
INSERT INTO `sys_config` VALUES (3, 'admin_phone', '400-123-4567', '管理员值班电话', '2026-01-05 22:30:32');
INSERT INTO `sys_config` VALUES (4, 'order_timeout', '30', '订单支付超时时间(分钟)', '2026-01-07 09:00:00');
INSERT INTO `sys_config` VALUES (5, 'max_goods_per_user', '50', '每个用户最多发布物品数', '2026-01-07 09:00:00');

-- ----------------------------
-- Table structure for sys_file_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_file_info`;
CREATE TABLE `sys_file_info`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件访问路径',
  `file_size` bigint(20) NOT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '文件类型(IMG/PDF/TXT/AUDIO/VIDEO)',
  `business_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务类型',
  `business_id` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '业务对象ID',
  `business_field` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '业务字段名',
  `is_temp` tinyint(1) NULL DEFAULT 0 COMMENT '是否临时文件(0:否 1:是)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_business`(`business_type` ASC, `business_id` ASC) USING BTREE,
  INDEX `idx_business_field`(`business_type` ASC, `business_id` ASC, `business_field` ASC) USING BTREE,
  INDEX `idx_is_temp`(`is_temp` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_file_path`(`file_path` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 26 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '文件信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_file_info
-- ----------------------------
INSERT INTO `sys_file_info` VALUES (1, '32ac83bf830af69e34d3e8393f52cbe8.jpeg', '/files/bussiness/user_avatar/e1d5dbf45d2a4c959c4ee75ca367e4f8_139156144990458.jpeg', 99328, 'IMG', 'USER_AVATAR', '2', 'avatar', 0, '2026-01-06 09:50:40');
INSERT INTO `sys_file_info` VALUES (2, '0df172f1d3cb645c9f47f144611b5341.jpg', '/files/bussiness/goods_image/e6c40488562c4fdfb3499015a2e47824_139438016726041.jpg', 226917, 'IMG', 'GOODS_IMAGE', 'f247930a-f338-401a-98b5-1d5252efeb19', 'images', 0, '2026-01-06 09:55:22');
INSERT INTO `sys_file_info` VALUES (5, '1767670832939.jpeg', '/files/bussiness/feedback_image/6e02e14775ab44f582cb368bf7fd380f_145749510533000.jpeg', 171441, 'IMG', 'FEEDBACK_IMAGE', '1767670832933', 'images', 0, '2026-01-06 11:40:33');
INSERT INTO `sys_file_info` VALUES (6, '1767670924682.jpeg', '/files/bussiness/feedback_image/c78fc0871c0f4f8d8298bc9ff4f9dbdf_145841251088125.jpeg', 171441, 'IMG', 'FEEDBACK_IMAGE', '1767670924679', 'images', 0, '2026-01-06 11:42:05');
INSERT INTO `sys_file_info` VALUES (7, '1767671517422.jpeg', '/files/bussiness/feedback_image/f54e68deb17c484f8ccdfcc2e20dd322_146433945954375.jpeg', 125757, 'IMG', 'FEEDBACK_IMAGE', '1767671517418', 'images', 0, '2026-01-06 11:51:57');
INSERT INTO `sys_file_info` VALUES (8, '1767671862234.jpeg', '/files/bussiness/feedback_image/f4e2d6c69cfa445aa372acc27f50e91c_146778753445333.jpeg', 171441, 'IMG', 'FEEDBACK_IMAGE', '1767671862228', 'images', 0, '2026-01-06 11:57:42');
INSERT INTO `sys_file_info` VALUES (9, '1767672562001.jpeg', '/files/bussiness/feedback_image/efee575ef1854af5a9f2018e617c7f75_147478557930583.jpeg', 171441, 'IMG', 'FEEDBACK_IMAGE', '1767672561998', 'images', 0, '2026-01-06 12:09:22');
INSERT INTO `sys_file_info` VALUES (10, '1767780638120.jpeg', '/files/bussiness/chat_image/eac9a996416d451f8f354b88e26cbba3_201284432725791.jpeg', 171655, 'IMG', 'CHAT_IMAGE', '7', 'image', 0, '2026-01-07 18:10:38');
INSERT INTO `sys_file_info` VALUES (11, '1767840823926.jpeg', '/files/bussiness/chat_image/ec87c5c4f8e540b79778375be159d596_235094898843958.jpeg', 125757, 'IMG', 'CHAT_IMAGE', '7', 'image', 0, '2026-01-08 10:53:44');
INSERT INTO `sys_file_info` VALUES (12, '32ac83bf830af69e34d3e8393f52cbe8.jpeg', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 99328, 'IMG', 'USER_AVATAR', '5', 'avatar', 0, '2026-01-08 11:40:42');
INSERT INTO `sys_file_info` VALUES (13, 'orE643PeJS6zbb44b86953b48fd26e9ace7359e19a10.jpg', '/files/bussiness/chat_image/b50ba065b96c4290b05b4737b5257212_240402853881000.jpg', 165522, 'IMG', 'CHAT_IMAGE', '9', 'image', 0, '2026-01-08 12:22:12');
INSERT INTO `sys_file_info` VALUES (15, 'feb445a3d9bb1d80c5f825e04967a9ee.jpg', '/files/bussiness/goods_image/292c6e3925ff4688a2217c24042a317f_288174933027458.jpg', 803807, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-aaaaaaaaaaaa', 'images', 0, '2026-01-09 14:36:05');
INSERT INTO `sys_file_info` VALUES (16, '68ca000c61c2dd5550010bf02a662dd2.jpg', '/files/bussiness/goods_image/3315eb2786d84fe8a88cb6864632c520_288243186440875.jpg', 3219330, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-555555555555', 'images', 0, '2026-01-09 14:37:13');
INSERT INTO `sys_file_info` VALUES (17, '0ec555b466bc6017ac365c57e36a13d9.jpeg', '/files/bussiness/goods_image/2601b06805e44c18a41865c171f48c31_288277519950875.jpeg', 82030, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-222222222222', 'images', 0, '2026-01-09 14:37:47');
INSERT INTO `sys_file_info` VALUES (18, '80ff2229e55c63354f95cac9a37a169e.jpeg', '/files/bussiness/goods_image/9eb7ab157cf04d10b68ffd6eea9a9a7d_288291160031916.jpeg', 63631, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-222222222222', 'images', 0, '2026-01-09 14:38:01');
INSERT INTO `sys_file_info` VALUES (19, 'cd88ded0c3088861599a8f38cd6731ba.jpg', '/files/bussiness/goods_image/8b093b35750443aa952b8b079a120ff1_288357087769125.jpg', 2491159, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-888888888888', 'images', 0, '2026-01-09 14:39:07');
INSERT INTO `sys_file_info` VALUES (20, 'deb49bdd3f2b86856279a5f80168c3d6.jpeg', '/files/bussiness/goods_image/2556251b7e104751b16a8c5a0ba79ade_288385355512375.jpeg', 70948, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-333333333333', 'images', 0, '2026-01-09 14:39:35');
INSERT INTO `sys_file_info` VALUES (21, 'd558b31920de244e06aac83b3902a50e.jpg', '/files/bussiness/goods_image/df4d364503494c759c4a19546ac51336_288415840811875.jpg', 194781, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-111111111111', 'images', 0, '2026-01-09 14:40:06');
INSERT INTO `sys_file_info` VALUES (22, '80f4f6e002b3ef4c0c810b771234635a.jpeg', '/files/bussiness/goods_image/2f6989fd76db4a87a815f36c0ee6e645_288641490150375.jpeg', 31647, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-bbbbbbbbbbbb', 'images', 0, '2026-01-09 14:43:51');
INSERT INTO `sys_file_info` VALUES (23, '4ef84c9a3be42e828624d444a77d3cc3.jpeg', '/files/bussiness/goods_image/2cbea96653464924986182cfba59d216_288679605777250.jpeg', 273863, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-777777777777', 'images', 0, '2026-01-09 14:44:29');
INSERT INTO `sys_file_info` VALUES (24, 'b0860fc5bbc82ace2a368bc4bf3ea82d.jpg', '/files/bussiness/goods_image/8808ba69cdf3495a98d52698d500fd5a_288737648194500.jpg', 415010, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-cccccccccccc', 'images', 0, '2026-01-09 14:45:27');
INSERT INTO `sys_file_info` VALUES (25, 'e678f0aef52ac3a9cc86849769359799.jpeg', '/files/bussiness/goods_image/a8625fe7eaa143c5a5342666bcc0e2d5_288807152832041.jpeg', 80163, 'IMG', 'GOODS_IMAGE', 'a1b2c3d4-e5f6-7890-abcd-666666666666', 'images', 0, '2026-01-09 14:46:37');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(加密存储)',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户头像路径',
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'USER' COMMENT '用户类型(USER/ADMIN)',
  `status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '1' COMMENT '状态(1:正常,0:禁用)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `uk_email`(`email` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'admin@campus.edu', '13800000000', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'ADMIN', '1', '2026-01-05 22:30:32', '2026-01-10 15:49:16');
INSERT INTO `user` VALUES (2, 'test', '$2a$10$iul6jocLsH.A4gN1QUpgDexDq6KO89syHjUkRD3NbA1L6CTVrNRMO', 'test@campus.edu', '13800000001', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-05 22:30:32', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (3, 'student2', '$2a$10$Oq7Y.2cHd4ps5p2AX14z3.4XTFoPUNoxleUJVeQcHO.L83zSlPUuK', '123@qq.com', '13800000002', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-06 11:27:13', '2026-01-10 15:51:06');
INSERT INTO `user` VALUES (4, 'student3', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student3@campus.edu', '13800000003', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-03 10:00:00', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (5, 'student4', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student4@campus.edu', '13800000004', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-03 11:00:00', '2026-01-08 11:40:43');
INSERT INTO `user` VALUES (6, 'student5', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student5@campus.edu', '13800000005', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-04 09:00:00', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (7, 'teacher1', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'teacher1@campus.edu', '13800000006', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-04 10:00:00', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (8, 'student6', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student6@campus.edu', '13800000007', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-05 08:00:00', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (9, 'student7', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student7@campus.edu', '13800000008', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-05 09:00:00', '2026-01-10 15:49:17');
INSERT INTO `user` VALUES (10, 'student8', '$2a$10$Cc6gX7Jel5UtKreBdrY8SeRiqwqEuccdySNafjQRMtz30KE92sPaS', 'student8@campus.edu', '13800000009', '/files/bussiness/user_avatar/ce1614086a874b9e9a5eaf6db8e2127d_237913397192916.jpeg', 'USER', '1', '2026-01-06 08:00:00', '2026-01-10 15:49:17');

-- ----------------------------
-- Table structure for user_address
-- ----------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '联系电话',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '详细地址',
  `is_default` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否默认：0否 1是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收货地址表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_address
-- ----------------------------
INSERT INTO `user_address` VALUES (1, 2, 'jx', '13123456789', '1号教学楼楼下', 1, '2026-01-05 10:00:00');
INSERT INTO `user_address` VALUES (2, 2, 'jx', '13123456789', '图书馆门口', 0, '2026-01-05 10:05:00');
INSERT INTO `user_address` VALUES (3, 3, '李明', '13800000002', '2号宿舍楼下', 1, '2026-01-03 11:00:00');
INSERT INTO `user_address` VALUES (4, 4, '王芳', '13800000003', '3号食堂门口', 1, '2026-01-03 12:00:00');
INSERT INTO `user_address` VALUES (5, 5, '张伟', '13800000004', '体育馆入口', 1, '2026-01-04 10:00:00');
INSERT INTO `user_address` VALUES (6, 6, '刘洋', '13800000005', '5号教学楼大厅', 1, '2026-01-04 11:00:00');
INSERT INTO `user_address` VALUES (7, 7, '陈教授', '13800000006', '教师公寓A栋', 1, '2026-01-04 12:00:00');
INSERT INTO `user_address` VALUES (8, 8, '赵静', '13800000007', '女生宿舍6号楼', 1, '2026-01-05 10:00:00');
INSERT INTO `user_address` VALUES (9, 9, '孙磊', '13800000008', '男生宿舍8号楼', 1, '2026-01-05 11:00:00');
INSERT INTO `user_address` VALUES (10, 10, '周杰', '13800000009', '研究生公寓2号楼', 1, '2026-01-06 09:00:00');

-- ----------------------------
-- Table structure for user_auth
-- ----------------------------
DROP TABLE IF EXISTS `user_auth`;
CREATE TABLE `user_auth`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `student_no` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学号/工号',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `college` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学院',
  `grade` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '年级',
  `identity_type` tinyint(4) NULL DEFAULT 1 COMMENT '身份类型：1学生 2教职工',
  `auth_status` tinyint(4) NOT NULL DEFAULT 0 COMMENT '认证状态：0未认证 1待审核 2已认证 3认证失败',
  `reject_reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '拒绝原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_student_no`(`student_no` ASC) USING BTREE,
  INDEX `idx_auth_status`(`auth_status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户认证信息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_auth
-- ----------------------------
INSERT INTO `user_auth` VALUES (1, 2, '200104050101', 'jx', '计算机', '2021级', 1, 2, NULL, '2026-01-06 09:40:06', '2026-01-06 09:54:16');
INSERT INTO `user_auth` VALUES (2, 3, '200104050102', '李明', '计算机学院', '2021级', 1, 2, NULL, '2026-01-03 10:30:00', '2026-01-03 11:00:00');
INSERT INTO `user_auth` VALUES (3, 4, '200104050103', '王芳', '软件学院', '2022级', 1, 2, NULL, '2026-01-03 11:30:00', '2026-01-03 12:00:00');
INSERT INTO `user_auth` VALUES (4, 5, '200104050104', '张伟', '电子信息学院', '2020级', 1, 2, NULL, '2026-01-04 09:30:00', '2026-01-04 10:00:00');
INSERT INTO `user_auth` VALUES (5, 6, '200104050105', '刘洋', '机械学院', '2023级', 1, 2, NULL, '2026-01-04 10:30:00', '2026-01-08 10:19:29');
INSERT INTO `user_auth` VALUES (6, 7, 'T20210001', '陈教授', '计算机学院', NULL, 2, 2, NULL, '2026-01-04 11:00:00', '2026-01-04 11:30:00');
INSERT INTO `user_auth` VALUES (7, 8, '200104050106', '赵静', '外国语学院', '2022级', 1, 3, '学生证照片不清晰', '2026-01-05 09:00:00', '2026-01-05 10:00:00');
INSERT INTO `user_auth` VALUES (8, 9, '123456', '1232', '计算机', '2023级', 1, 2, NULL, '2026-01-05 10:00:00', '2026-01-09 14:41:00');

-- ----------------------------
-- Table structure for wallet
-- ----------------------------
DROP TABLE IF EXISTS `wallet`;
CREATE TABLE `wallet`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '余额',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '模拟钱包表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wallet
-- ----------------------------
INSERT INTO `wallet` VALUES (1, 2, 845.00, '2026-01-10 15:50:16');
INSERT INTO `wallet` VALUES (2, 3, 465.00, '2026-01-04 15:05:00');
INSERT INTO `wallet` VALUES (3, 4, 175.00, '2026-01-08 10:54:55');
INSERT INTO `wallet` VALUES (4, 5, 1075.00, '2026-01-08 12:22:38');
INSERT INTO `wallet` VALUES (5, 6, 15.00, '2026-01-05 10:10:00');
INSERT INTO `wallet` VALUES (6, 7, 1500.00, '2026-01-04 12:00:00');
INSERT INTO `wallet` VALUES (7, 8, 300.00, '2026-01-05 10:00:00');
INSERT INTO `wallet` VALUES (8, 9, 600.00, '2026-01-05 11:00:00');
INSERT INTO `wallet` VALUES (9, 10, 450.00, '2026-01-06 09:00:00');
INSERT INTO `wallet` VALUES (10, 1, 0.00, '2026-01-07 21:37:27');

-- ----------------------------
-- Table structure for wallet_record
-- ----------------------------
DROP TABLE IF EXISTS `wallet_record`;
CREATE TABLE `wallet_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `order_id` bigint(20) NULL DEFAULT NULL COMMENT '关联订单ID',
  `type` tinyint(4) NOT NULL COMMENT '类型：1收入 2支出',
  `amount` decimal(10, 2) NOT NULL COMMENT '金额',
  `remark` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '钱包流水表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wallet_record
-- ----------------------------
INSERT INTO `wallet_record` VALUES (1, 2, NULL, 1, 1000.00, '模拟充值', '2026-01-06 09:53:29');
INSERT INTO `wallet_record` VALUES (2, 3, NULL, 1, 1000.00, '模拟充值', '2026-01-06 11:38:20');
INSERT INTO `wallet_record` VALUES (3, 3, 1, 2, 25.00, '购买物品: 考研数学660', '2026-01-06 11:38:32');
INSERT INTO `wallet_record` VALUES (4, 4, NULL, 1, 500.00, '模拟充值', '2026-01-03 12:00:00');
INSERT INTO `wallet_record` VALUES (5, 5, NULL, 1, 1000.00, '模拟充值', '2026-01-04 10:00:00');
INSERT INTO `wallet_record` VALUES (6, 6, NULL, 1, 200.00, '模拟充值', '2026-01-04 11:00:00');
INSERT INTO `wallet_record` VALUES (7, 7, NULL, 1, 1500.00, '模拟充值', '2026-01-04 12:00:00');
INSERT INTO `wallet_record` VALUES (8, 8, NULL, 1, 300.00, '模拟充值', '2026-01-05 10:00:00');
INSERT INTO `wallet_record` VALUES (9, 9, NULL, 1, 600.00, '模拟充值', '2026-01-05 11:00:00');
INSERT INTO `wallet_record` VALUES (10, 10, NULL, 1, 500.00, '模拟充值', '2026-01-06 09:00:00');
INSERT INTO `wallet_record` VALUES (11, 3, 2, 2, 35.00, '购买物品: 高等数学同济版上下册', '2026-01-04 15:05:00');
INSERT INTO `wallet_record` VALUES (12, 4, 2, 1, 35.00, '出售物品: 高等数学同济版上下册', '2026-01-04 16:00:00');
INSERT INTO `wallet_record` VALUES (13, 6, 3, 2, 185.00, '购买物品: Nike运动鞋42码', '2026-01-05 10:10:00');
INSERT INTO `wallet_record` VALUES (14, 5, 3, 1, 180.00, '出售物品: Nike运动鞋42码', '2026-01-05 12:30:00');
INSERT INTO `wallet_record` VALUES (15, 4, 4, 2, 350.00, '购买物品: 机械键盘Cherry红轴', '2026-01-05 14:10:00');
INSERT INTO `wallet_record` VALUES (16, 3, 6, 2, 50.00, '购买物品: 计算机网络教材', '2026-01-06 10:10:00');
INSERT INTO `wallet_record` VALUES (17, 7, 6, 1, 45.00, '出售物品: 计算机网络教材', '2026-01-06 14:30:00');
INSERT INTO `wallet_record` VALUES (18, 5, 8, 2, 355.00, '购买物品: 机械键盘Cherry红轴', '2026-01-07 08:10:00');
INSERT INTO `wallet_record` VALUES (19, 5, 9, 2, 25.00, '购买物品: 台灯+插排套装', '2026-01-08 10:54:01');
INSERT INTO `wallet_record` VALUES (20, 4, 9, 1, 25.00, '出售物品: 台灯+插排套装', '2026-01-08 10:54:55');
INSERT INTO `wallet_record` VALUES (21, 5, 10, 2, 80.00, '购买物品: 健身房月卡', '2026-01-08 12:21:56');
INSERT INTO `wallet_record` VALUES (22, 5, NULL, 1, 200.00, '模拟充值', '2026-01-08 12:22:38');
INSERT INTO `wallet_record` VALUES (23, 2, 11, 2, 155.00, '购买物品: 护肤品套装', '2026-01-10 15:50:16');

SET FOREIGN_KEY_CHECKS = 1;
