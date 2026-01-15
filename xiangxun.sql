/*
 Navicat Premium Data Transfer

 Source Server         : mysql80
 Source Server Type    : MySQL
 Source Server Version : 80039
 Source Host           : localhost:3306
 Source Schema         : xiangxun

 Target Server Type    : MySQL
 Target Server Version : 80039
 File Encoding         : 65001

 Date: 10/12/2025 14:57:55
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for command
-- ----------------------------
DROP TABLE IF EXISTS `command`;
CREATE TABLE `command`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '鎸囦护ID',
  `device_id` bigint NOT NULL COMMENT '璁惧?ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '鍙戦?鐢ㄦ埛ID',
  `command_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '鎸囦护绫诲瀷锛歴et, power, pump1, pump2, light',
  `command_content` json NOT NULL COMMENT '鎸囦护鍐呭?',
  `status` tinyint NULL DEFAULT 0 COMMENT '鎸囦护鐘舵?锛?-寰呭彂閫侊紝1-宸插彂閫侊紝2-宸叉帴鏀讹紝3-鎵ц?鎴愬姛锛?-鎵ц?澶辫触',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `sent_at` datetime NULL DEFAULT NULL COMMENT '鍙戦?鏃堕棿',
  `executed_at` datetime NULL DEFAULT NULL COMMENT '鎵ц?鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_device_id`(`device_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `command_ibfk_1` FOREIGN KEY (`device_id`) REFERENCES `device` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `command_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鎸囦护琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of command
-- ----------------------------
INSERT INTO `command` VALUES (1, 7, NULL, 'SET_POWER', '{\"power\": true, \"lightColor\": \"#ffffff\", \"pump1Intensity\": 50, \"pump2Intensity\": 50, \"lightBrightness\": 50}', 1, '2025-12-10 01:10:26', '2025-12-10 01:10:26', NULL);
INSERT INTO `command` VALUES (2, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:20:17', '2025-12-10 01:20:18', NULL);
INSERT INTO `command` VALUES (3, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:22:41', '2025-12-10 01:22:41', NULL);
INSERT INTO `command` VALUES (4, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:26:39', '2025-12-10 01:26:39', NULL);
INSERT INTO `command` VALUES (5, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:32:20', '2025-12-10 01:32:20', NULL);
INSERT INTO `command` VALUES (6, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:32:34', '2025-12-10 01:32:34', NULL);
INSERT INTO `command` VALUES (7, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:35:36', '2025-12-10 01:35:36', NULL);
INSERT INTO `command` VALUES (8, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"pump2_intensity\": 0, \"light_brightness\": 60}', 1, '2025-12-10 01:40:25', '2025-12-10 01:40:25', NULL);
INSERT INTO `command` VALUES (9, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:49:09', '2025-12-10 01:49:09', NULL);
INSERT INTO `command` VALUES (10, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:53:16', '2025-12-10 01:53:16', NULL);
INSERT INTO `command` VALUES (11, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 01:56:37', '2025-12-10 01:56:37', NULL);
INSERT INTO `command` VALUES (12, 1, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"lightOn\": true, \"pump1On\": true, \"pump2On\": false, \"lightColor\": \"#FFB347\", \"pump1Intensity\": 60, \"pump2Intensity\": 0, \"lightBrightness\": 80}', 1, '2025-12-10 01:59:59', '2025-12-10 01:59:59', NULL);
INSERT INTO `command` VALUES (13, 1, NULL, 'SET_SCENE_PATTERN', '{}', 1, '2025-12-10 02:02:47', '2025-12-10 02:02:47', NULL);
INSERT INTO `command` VALUES (14, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 02:03:06', '2025-12-10 02:03:06', NULL);
INSERT INTO `command` VALUES (15, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 02:07:56', '2025-12-10 02:07:56', NULL);
INSERT INTO `command` VALUES (16, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 02:09:14', '2025-12-10 02:09:14', NULL);
INSERT INTO `command` VALUES (17, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": true, \"light_color\": \"#FF69B4\", \"pump1_intensity\": 50, \"pump2_intensity\": 30, \"light_brightness\": 50}', 1, '2025-12-10 02:09:20', '2025-12-10 02:09:20', NULL);
INSERT INTO `command` VALUES (18, 7, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 02:34:21', '2025-12-10 02:34:21', NULL);
INSERT INTO `command` VALUES (19, 1, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 10:30:44', '2025-12-10 10:30:44', NULL);
INSERT INTO `command` VALUES (20, 1, NULL, 'setFragrance', '{\"power\": true, \"pump1Intensity\": 50, \"pump2Intensity\": 0}', 1, '2025-12-10 14:49:25', '2025-12-10 14:49:25', NULL);
INSERT INTO `command` VALUES (21, 7, NULL, 'setFragrance', '{\"power\": true, \"pump1Intensity\": 50, \"pump2Intensity\": 0}', 1, '2025-12-10 14:49:25', '2025-12-10 14:49:25', NULL);
INSERT INTO `command` VALUES (22, 1, NULL, 'SET_SCENE_PATTERN', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 1, '2025-12-10 14:49:38', '2025-12-10 14:49:38', NULL);

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '璇勮?ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `parent_id` bigint NULL DEFAULT NULL COMMENT '鐖惰瘎璁篒D',
  `target_id` bigint NOT NULL COMMENT '璇勮?鐩?爣ID',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '璇勮?鐩?爣绫诲瀷锛歶gc, fragrance',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '璇勮?鍐呭?',
  `like_count` int NULL DEFAULT 0 COMMENT '鐐硅禐鏁',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_id` ASC, `target_type` ASC) USING BTREE,
  CONSTRAINT `comment_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '璇勮?琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (1, 1, NULL, 1, 'ugc', '还可以', 0, '2025-12-10 02:28:36', '2025-12-10 02:28:36');

-- ----------------------------
-- Table structure for device
-- ----------------------------
DROP TABLE IF EXISTS `device`;
CREATE TABLE `device`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '璁惧?ID',
  `device_sn` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '璁惧?搴忓垪鍙',
  `device_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '璁惧?鍚嶇О',
  `device_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'standard' COMMENT '璁惧?绫诲瀷',
  `firmware_version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1.0.0' COMMENT '鍥轰欢鐗堟湰',
  `status` tinyint NULL DEFAULT 0 COMMENT '璁惧?鐘舵?锛?-绂荤嚎锛?-鍦ㄧ嚎',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '鍒犻櫎鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `device_sn`(`device_sn` ASC) USING BTREE,
  INDEX `idx_device_sn`(`device_sn` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '璁惧?琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of device
-- ----------------------------
INSERT INTO `device` VALUES (1, 'XJ-20231201-001', 'Living Room Diffuser', 'standard', '1.2.0', 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33', NULL);
INSERT INTO `device` VALUES (2, 'XJ-20231201-002', 'Bedroom Diffuser', 'premium', '1.3.0', 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33', NULL);
INSERT INTO `device` VALUES (3, 'XJ-20231201-003', 'Study Room Diffuser', 'standard', '1.1.5', 0, '2025-12-10 00:19:33', '2025-12-10 00:19:33', NULL);
INSERT INTO `device` VALUES (4, 'XJ-20231201-004', 'Office Diffuser', 'pro', '1.4.0', 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33', NULL);
INSERT INTO `device` VALUES (5, 'XJ-20231201-005', 'Hallway Diffuser', 'mini', '1.0.5', 0, '2025-12-10 00:19:33', '2025-12-10 00:19:33', NULL);
INSERT INTO `device` VALUES (6, 'XX001', NULL, 'standard', '1.0.0', 0, NULL, NULL, NULL);
INSERT INTO `device` VALUES (7, '1', NULL, 'standard', '1.0.0', 0, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for device_status
-- ----------------------------
DROP TABLE IF EXISTS `device_status`;
CREATE TABLE `device_status`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `device_id` bigint NOT NULL COMMENT '璁惧?ID',
  `power` tinyint(1) NULL DEFAULT 0 COMMENT '鐢垫簮鐘舵?锛?-鍏抽棴锛?-寮?惎',
  `pump1_on` tinyint(1) NULL DEFAULT 0 COMMENT '鍠峰ご1鐘舵?锛?-鍏抽棴锛?-寮?惎',
  `pump1_intensity` int NULL DEFAULT 0 COMMENT '鍠峰ご1娴撳害锛?-100',
  `pump2_on` tinyint(1) NULL DEFAULT 0 COMMENT '鍠峰ご2鐘舵?锛?-鍏抽棴锛?-寮?惎',
  `pump2_intensity` int NULL DEFAULT 0 COMMENT '鍠峰ご2娴撳害锛?-100',
  `light_on` tinyint(1) NULL DEFAULT 0 COMMENT '鐏?厜鐘舵?锛?-鍏抽棴锛?-寮?惎',
  `light_color` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '#FFFFFF' COMMENT '鐏?厜棰滆壊',
  `light_brightness` int NULL DEFAULT 100 COMMENT '鐏?厜浜?害锛?-100',
  `last_update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏈?悗鏇存柊鏃堕棿',
  `timer_on` tinyint(1) NULL DEFAULT 0 COMMENT '定时状态：0-关闭，1-开启',
  `timer_minutes` int NULL DEFAULT 0 COMMENT '定时分钟数',
  `mode` int NULL DEFAULT 1 COMMENT '设备模式',
  `version` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '1.0.0' COMMENT '设备版本号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_device_id`(`device_id` ASC) USING BTREE,
  CONSTRAINT `device_status_ibfk_1` FOREIGN KEY (`device_id`) REFERENCES `device` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '璁惧?鐘舵?琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of device_status
-- ----------------------------
INSERT INTO `device_status` VALUES (1, 7, 1, 1, 50, 1, 0, 1, '#ffffff', 50, '2025-12-10 14:49:25', 0, 0, 1, '1.0.0');
INSERT INTO `device_status` VALUES (2, 1, 1, 1, 50, 1, 0, 1, '#FFB347', 80, '2025-12-10 14:49:38', 0, 0, 1, '1.0.0');

-- ----------------------------
-- Table structure for fragrance
-- ----------------------------
DROP TABLE IF EXISTS `fragrance`;
CREATE TABLE `fragrance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '棣欏瀷ID',
  `fragrance_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '棣欏瀷鍚嶇О',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '棣欏瀷鎻忚堪',
  `story` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '棣欏瀷鏁呬簨',
  `ingredients` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '鍘熸枡',
  `efficacy` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '鍔熸晥',
  `background_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鑳屾櫙鍥',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '棣欏瀷涓撳睘鍥剧墖閾炬帴',
  `usage_count` int NULL DEFAULT 0 COMMENT '浣跨敤娆℃暟',
  `avg_rating` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '骞冲潎璇勫垎',
  `ugc_count` int NULL DEFAULT 0 COMMENT 'UGC鏁伴噺',
  `hot_score` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '鐑?害鍊',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鍒嗙被',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `fragrance_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '香型专属图片链接',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  INDEX `idx_hot_score`(`hot_score` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '棣欏瀷琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fragrance
-- ----------------------------
INSERT INTO `fragrance` VALUES (1, 'Cedar Serenity', 'Fresh woody scent, bringing tranquility and focus', 'From the Himalayan cedar, through thousands of years of precipitation, exuding a deep and peaceful atmosphere', 'Cedar essential oil, sandalwood, cypress', 'Relieve stress, improve concentration', NULL, NULL, 508, 2.10, 127, 329.44, NULL, '2025-12-10 00:19:33', '2025-12-10 02:24:36', NULL);
INSERT INTO `fragrance` VALUES (2, 'Jasmine Blossom', 'Rich floral scent, bringing pleasure and relaxation', 'Jasmine picked in the early morning, blooming in the sun, releasing intoxicating aroma', 'Jasmine essential oil, ylang-ylang, lemon', 'Soothe emotions, improve sleep', NULL, NULL, 81, 3.50, 50, 143.80, NULL, '2025-12-10 00:19:33', '2025-12-10 02:24:36', NULL);
INSERT INTO `fragrance` VALUES (3, 'Lemon Fresh', 'Citrus scent, refreshing', 'Lemon from Sicily, with plenty of sunshine, fresh and pleasant aroma', 'Lemon essential oil, mint, orange', 'Refresh mind, improve air quality', NULL, NULL, 772, 2.29, 34, 416.12, NULL, '2025-12-10 00:19:33', '2025-12-10 02:24:36', NULL);
INSERT INTO `fragrance` VALUES (4, 'Lavender Dream', 'Light floral scent, helping to relax', 'Lavender from Provence, France, swaying in the breeze, exuding a peaceful aroma', 'Lavender essential oil, chamomile, geranium', 'Relieve anxiety, promote sleep', NULL, NULL, 567, 2.97, 182, 364.39, NULL, '2025-12-10 00:19:33', '2025-12-10 02:24:36', NULL);
INSERT INTO `fragrance` VALUES (5, 'Ocean Breeze', 'Fresh ocean scent, bringing a refreshing feeling', 'Sea breeze from the Atlantic, with salty sea water and faint seaweed smell', 'Sea salt essential oil, mint, citrus', 'Fresh air, refresh mind', NULL, NULL, 593, 2.69, 73, 352.88, NULL, '2025-12-10 00:19:33', '2025-12-10 02:24:36', NULL);

-- ----------------------------
-- Table structure for fragrance_evaluation
-- ----------------------------
DROP TABLE IF EXISTS `fragrance_evaluation`;
CREATE TABLE `fragrance_evaluation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '璇勪环ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `fragrance_id` bigint NOT NULL COMMENT '棣欏瀷ID',
  `rating` int NOT NULL COMMENT '璇勫垎锛?-5',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '璇勮?鍐呭?',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_fragrance`(`user_id` ASC, `fragrance_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_fragrance_id`(`fragrance_id` ASC) USING BTREE,
  CONSTRAINT `fragrance_evaluation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fragrance_evaluation_ibfk_2` FOREIGN KEY (`fragrance_id`) REFERENCES `fragrance` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '棣欏瀷璇勪环琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of fragrance_evaluation
-- ----------------------------

-- ----------------------------
-- Table structure for like
-- ----------------------------
DROP TABLE IF EXISTS `like`;
CREATE TABLE `like`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '鐐硅禐ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `target_id` bigint NOT NULL COMMENT '鐐硅禐鐩?爣ID',
  `target_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '鐐硅禐鐩?爣绫诲瀷锛歶gc, comment, fragrance',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_target`(`user_id` ASC, `target_id` ASC, `target_type` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_target`(`target_id` ASC, `target_type` ASC) USING BTREE,
  CONSTRAINT `like_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鐐硅禐琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of like
-- ----------------------------

-- ----------------------------
-- Table structure for scene_pattern
-- ----------------------------
DROP TABLE IF EXISTS `scene_pattern`;
CREATE TABLE `scene_pattern`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '鍦烘櫙ID',
  `pattern_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '妯″紡鍚嶇О',
  `pattern_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '妯″紡绫诲瀷锛歰fficial-瀹樻柟鍦烘櫙锛宻mart-鏅鸿兘鎺ㄨ崘',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '妯″紡鎻忚堪',
  `background_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鑳屾櫙鍥',
  `parameters` json NOT NULL COMMENT '妯″紡鍙傛暟',
  `usage_count` int NULL DEFAULT 0 COMMENT '浣跨敤娆℃暟',
  `avg_rating` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '骞冲潎璇勫垎',
  `is_active` tinyint NULL DEFAULT 1 COMMENT '鏄?惁婵?椿',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_pattern_type`(`pattern_type` ASC) USING BTREE,
  INDEX `idx_usage_count`(`usage_count` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鍦烘櫙妯″紡琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of scene_pattern
-- ----------------------------
INSERT INTO `scene_pattern` VALUES (1, 'Morning Wake', 'official', 'Gently wake up, start a beautiful day', '/images/scenes/morning.jpg', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFD700\", \"pump1_intensity\": 40, \"light_brightness\": 60}', 18, 0.00, 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33');
INSERT INTO `scene_pattern` VALUES (2, 'Focus Work', 'official', 'Enhance focus, improve work efficiency', '/images/scenes/work.jpg', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#4682B4\", \"pump1_intensity\": 60, \"light_brightness\": 70}', 0, 0.00, 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33');
INSERT INTO `scene_pattern` VALUES (3, 'Romantic Dinner', 'official', 'Create a romantic atmosphere, enjoy the world of two', '/images/scenes/romantic.jpg', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": true, \"light_color\": \"#FF69B4\", \"pump1_intensity\": 50, \"pump2_intensity\": 30, \"light_brightness\": 50}', 1, 0.00, 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33');
INSERT INTO `scene_pattern` VALUES (4, 'Peaceful Sleep', 'official', 'Soothe the body and mind, help sleep', '/images/scenes/sleep.jpg', '{\"power\": true, \"light_on\": false, \"pump1_on\": true, \"pump2_on\": false, \"light_color\": \"#FFFFFF\", \"pump1_intensity\": 30, \"light_brightness\": 0}', 0, 0.00, 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33');
INSERT INTO `scene_pattern` VALUES (5, 'Party Time', 'official', 'Lively atmosphere, ignite passion', '/images/scenes/party.jpg', '{\"power\": true, \"light_on\": true, \"pump1_on\": true, \"pump2_on\": true, \"light_color\": \"#FF4500\", \"pump1_intensity\": 80, \"pump2_intensity\": 60, \"light_brightness\": 90}', 0, 0.00, 1, '2025-12-10 00:19:33', '2025-12-10 00:19:33');

-- ----------------------------
-- Table structure for ugc
-- ----------------------------
DROP TABLE IF EXISTS `ugc`;
CREATE TABLE `ugc`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'UGC ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鏍囬?',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '鍐呭?',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鍒嗙被',
  `images` json NULL COMMENT '鍥剧墖鍒楄〃',
  `fragrance_id` bigint NULL DEFAULT NULL COMMENT '鍏宠仈棣欏瀷ID',
  `scene_id` bigint NULL DEFAULT NULL COMMENT '鍏宠仈鍦烘櫙ID',
  `like_count` int NULL DEFAULT 0 COMMENT '鐐硅禐鏁',
  `comment_count` int NULL DEFAULT 0 COMMENT '璇勮?鏁',
  `share_count` int NULL DEFAULT 0 COMMENT '鍒嗕韩鏁',
  `privacy` tinyint NULL DEFAULT 0 COMMENT '闅愮?璁剧疆锛?-鍏?紑锛?-浠呰嚜宸卞彲瑙',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_fragrance_id`(`fragrance_id` ASC) USING BTREE,
  INDEX `idx_scene_id`(`scene_id` ASC) USING BTREE,
  INDEX `idx_category`(`category` ASC) USING BTREE,
  CONSTRAINT `ugc_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `ugc_ibfk_2` FOREIGN KEY (`fragrance_id`) REFERENCES `fragrance` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `ugc_ibfk_3` FOREIGN KEY (`scene_id`) REFERENCES `scene_pattern` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鐢ㄦ埛鐢熸垚鍐呭?琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ugc
-- ----------------------------
INSERT INTO `ugc` VALUES (1, 1, '我的香薰体验', '不错', '香薰评测', '[\"http://tmp/iKgRdYIc75ucaf493b14927d7109f15bdff6f6f599da.jpg\"]', 1, NULL, 1, 0, 0, 1, '2025-12-10 00:41:25', '2025-12-10 02:28:26');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '鐢ㄦ埛ID',
  `openid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '寰?俊openid',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鐢ㄦ埛鏄电О',
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鐢ㄦ埛澶村儚',
  `gender` tinyint NULL DEFAULT 0 COMMENT '鎬у埆锛?-鏈?煡锛?-鐢凤紝2-濂',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '鎵嬫満鍙',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  `deleted_at` datetime NULL DEFAULT NULL COMMENT '鍒犻櫎鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `openid`(`openid` ASC) USING BTREE,
  INDEX `idx_openid`(`openid` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鐢ㄦ埛琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'test_openid', '????', 'https://example.com/avatar.jpg', 1, NULL, '2025-12-10 00:53:25', '2025-12-10 00:53:25', NULL);
INSERT INTO `user` VALUES (2, 'test_openid_default', '微信用户', 'https://via.placeholder.com/100', 0, NULL, '2025-12-10 00:53:25', '2025-12-10 00:53:25', NULL);

-- ----------------------------
-- Table structure for user_behavior_log
-- ----------------------------
DROP TABLE IF EXISTS `user_behavior_log`;
CREATE TABLE `user_behavior_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `device_id` bigint NOT NULL COMMENT '设备ID',
  `behavior_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '行为类型：power_on, power_off, set_pump1, set_pump2, set_light, use_pattern',
  `behavior_content` json NOT NULL COMMENT '行为内容',
  `behavior_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '行为时间',
  `hour` tinyint NULL DEFAULT NULL COMMENT '小时：0-23',
  `weekday` tinyint NULL DEFAULT NULL COMMENT '星期几：0-6',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_device_id`(`device_id` ASC) USING BTREE,
  INDEX `idx_behavior_time`(`behavior_time` ASC) USING BTREE,
  INDEX `idx_hour_weekday`(`hour` ASC, `weekday` ASC) USING BTREE,
  CONSTRAINT `user_behavior_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_behavior_log_ibfk_2` FOREIGN KEY (`device_id`) REFERENCES `device` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户行为日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_behavior_log
-- ----------------------------

-- ----------------------------
-- Table structure for user_device
-- ----------------------------
DROP TABLE IF EXISTS `user_device`;
CREATE TABLE `user_device`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `device_id` bigint NOT NULL COMMENT '璁惧?ID',
  `is_primary` tinyint NULL DEFAULT 0 COMMENT '鏄?惁涓轰富璁惧?锛?-鍚︼紝1-鏄',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '缁戝畾鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_device`(`user_id` ASC, `device_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_device_id`(`device_id` ASC) USING BTREE,
  CONSTRAINT `user_device_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_device_ibfk_2` FOREIGN KEY (`device_id`) REFERENCES `device` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鐢ㄦ埛璁惧?缁戝畾琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_device
-- ----------------------------
INSERT INTO `user_device` VALUES (1, 1, 6, 0, '2025-12-10 00:21:19', '2025-12-10 00:21:19');
INSERT INTO `user_device` VALUES (2, 2, 7, 0, '2025-12-10 00:40:14', '2025-12-10 00:40:14');
INSERT INTO `user_device` VALUES (3, 2, 1, 0, '2025-12-10 10:30:32', '2025-12-10 10:30:32');

-- ----------------------------
-- Table structure for user_pattern
-- ----------------------------
DROP TABLE IF EXISTS `user_pattern`;
CREATE TABLE `user_pattern`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '妯″紡ID',
  `user_id` bigint NOT NULL COMMENT '鐢ㄦ埛ID',
  `pattern_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '妯″紡鍚嶇О',
  `parameters` json NOT NULL COMMENT '妯″紡鍙傛暟',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `user_pattern_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '鐢ㄦ埛鑷?畾涔夋ā寮忚〃' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_pattern
-- ----------------------------

SET FOREIGN_KEY_CHECKS = 1;
