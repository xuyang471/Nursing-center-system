/*
Navicat MySQL Data Transfer

Source Server         : homework
Source Server Version : 80035
Source Host           : localhost:3306
Source Database       : hospital

Target Server Type    : MYSQL
Target Server Version : 80035
File Encoding         : 65001

Date: 2025-07-08 20:21:13
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for `bedinformation`
-- ----------------------------
DROP TABLE IF EXISTS `bedinformation`;
CREATE TABLE `bedinformation` (
  `bed_id` int NOT NULL AUTO_INCREMENT COMMENT '床位ID（主键）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0:空闲 1:外出 2：有人）',
  `floor` varchar(10) NOT NULL COMMENT '楼层',
  `room` varchar(20) NOT NULL COMMENT '房间号',
  `number` varchar(10) NOT NULL COMMENT '床位号（唯一）',
  PRIMARY KEY (`bed_id`),
  UNIQUE KEY `number` (`number`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储床位具体信息';

-- ----------------------------
-- Records of bedinformation
-- ----------------------------
INSERT INTO `bedinformation` VALUES ('1', '2', '1楼', '101', '101-1');
INSERT INTO `bedinformation` VALUES ('2', '2', '1楼', '101', '101-2');
INSERT INTO `bedinformation` VALUES ('3', '0', '1楼', '102', '102-1');
INSERT INTO `bedinformation` VALUES ('4', '2', '2楼', '201', '201-1');
INSERT INTO `bedinformation` VALUES ('5', '1', '2楼', '201', '201-2');
INSERT INTO `bedinformation` VALUES ('6', '2', '1楼', '103', '103-1');
INSERT INTO `bedinformation` VALUES ('7', '2', '1楼', '103', '103-2');
INSERT INTO `bedinformation` VALUES ('8', '0', '1楼', '104', '104-1');
INSERT INTO `bedinformation` VALUES ('9', '1', '2楼', '202', '202-1');
INSERT INTO `bedinformation` VALUES ('10', '1', '2楼', '202', '202-2');
INSERT INTO `bedinformation` VALUES ('11', '0', '3楼', '301', '301-1');
INSERT INTO `bedinformation` VALUES ('12', '0', '3楼', '301', '301-2');
INSERT INTO `bedinformation` VALUES ('13', '0', '3楼', '302', '302-1');
INSERT INTO `bedinformation` VALUES ('14', '0', '3楼', '302', '302-2');
INSERT INTO `bedinformation` VALUES ('15', '0', '4楼', '401', '401-1');
INSERT INTO `bedinformation` VALUES ('16', '0', '4楼', '401', '401-2');
INSERT INTO `bedinformation` VALUES ('17', '2', '4楼', '402', '402-1');
INSERT INTO `bedinformation` VALUES ('18', '0', '4楼', '402', '402-2');
INSERT INTO `bedinformation` VALUES ('19', '0', '5楼', '501', '501-1');
INSERT INTO `bedinformation` VALUES ('20', '0', '5楼', '501', '501-2');
INSERT INTO `bedinformation` VALUES ('21', '0', '5楼', '502', '502-1');
INSERT INTO `bedinformation` VALUES ('22', '0', '5楼', '502', '502-2');
INSERT INTO `bedinformation` VALUES ('23', '1', '1楼', '101', '101-3');
INSERT INTO `bedinformation` VALUES ('24', '1', '1楼', '101', '101-4');
INSERT INTO `bedinformation` VALUES ('25', '1', '1楼', '105', '105-1');
INSERT INTO `bedinformation` VALUES ('26', '1', '1楼', '101', '101-5');

-- ----------------------------
-- Table structure for `beduse`
-- ----------------------------
DROP TABLE IF EXISTS `beduse`;
CREATE TABLE `beduse` (
  `use_id` int NOT NULL AUTO_INCREMENT COMMENT '使用记录ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `begin_time` datetime NOT NULL COMMENT '开始使用时间',
  `end_time` date DEFAULT NULL COMMENT '缁撴潫浣跨敤鏃堕棿',
  `bed_id` int NOT NULL COMMENT '关联床位ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0:历史 1:当前）',
  PRIMARY KEY (`use_id`),
  KEY `customer_id` (`customer_id`),
  KEY `bed_id` (`bed_id`),
  CONSTRAINT `beduse_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `beduse_ibfk_2` FOREIGN KEY (`bed_id`) REFERENCES `bedinformation` (`bed_id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储床位使用记录';

-- ----------------------------
-- Records of beduse
-- ----------------------------
INSERT INTO `beduse` VALUES ('1', '1', '2025-06-18 20:50:26', null, '1', '1');
INSERT INTO `beduse` VALUES ('2', '2', '2025-06-18 20:50:26', null, '2', '1');
INSERT INTO `beduse` VALUES ('3', '3', '2025-06-18 20:50:26', null, '3', '0');
INSERT INTO `beduse` VALUES ('4', '4', '2025-06-18 20:50:26', null, '14', '1');
INSERT INTO `beduse` VALUES ('5', '5', '2025-06-18 20:50:26', null, '5', '1');
INSERT INTO `beduse` VALUES ('6', '6', '2025-06-18 20:50:26', null, '6', '1');
INSERT INTO `beduse` VALUES ('7', '7', '2025-06-18 20:50:26', null, '7', '1');
INSERT INTO `beduse` VALUES ('8', '8', '2025-06-18 20:50:26', null, '8', '1');
INSERT INTO `beduse` VALUES ('9', '20', '2025-06-24 23:36:03', '2025-06-28', '8', '1');
INSERT INTO `beduse` VALUES ('10', '22', '2025-06-24 23:47:30', '2025-06-30', '11', '1');
INSERT INTO `beduse` VALUES ('12', '29', '2025-06-25 11:23:02', '2025-06-13', '11', '0');
INSERT INTO `beduse` VALUES ('13', '23', '2025-06-28 20:17:10', '2025-06-30', '9', '1');
INSERT INTO `beduse` VALUES ('14', '30', '2025-06-29 13:20:48', '2026-06-29', '4', '1');
INSERT INTO `beduse` VALUES ('15', '32', '2025-06-29 13:22:18', '2026-06-29', '17', '0');
INSERT INTO `beduse` VALUES ('16', '33', '2025-06-29 13:27:29', '2025-06-20', '9', '1');
INSERT INTO `beduse` VALUES ('17', '3', '2025-06-29 13:35:39', '2025-06-29', '12', '0');
INSERT INTO `beduse` VALUES ('18', '3', '2025-06-29 14:39:52', '2025-06-29', '19', '1');
INSERT INTO `beduse` VALUES ('19', '34', '2025-06-30 13:47:32', '2026-06-30', '17', '0');
INSERT INTO `beduse` VALUES ('20', '34', '2025-06-30 14:03:19', '2025-06-30', '16', '1');

-- ----------------------------
-- Table structure for `checkoutrecord`
-- ----------------------------
DROP TABLE IF EXISTS `checkoutrecord`;
CREATE TABLE `checkoutrecord` (
  `checkout_id` int NOT NULL AUTO_INCREMENT COMMENT '退住ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `checkout_type` tinyint NOT NULL COMMENT '退住类型（0:正常退住 1:死亡退住）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0:已提交 1:审核通过 2:审核不通过）',
  `check_time` datetime DEFAULT NULL COMMENT '审核时间',
  `user_id` int DEFAULT NULL COMMENT '操作人员ID',
  `checkout_reason` varchar(200) DEFAULT NULL COMMENT '退住原因',
  `checkout_time` datetime NOT NULL COMMENT '退住时间',
  `check_reason` varchar(200) DEFAULT NULL COMMENT '审核备注',
  PRIMARY KEY (`checkout_id`),
  KEY `customer_id` (`customer_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `checkoutrecord_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `checkoutrecord_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储客户退住记录';

-- ----------------------------
-- Records of checkoutrecord
-- ----------------------------
INSERT INTO `checkoutrecord` VALUES ('1', '2', '1', '1', '2025-06-25 19:16:53', '2', 'eeeee', '2025-06-20 11:19:54', '撒旦发生');
INSERT INTO `checkoutrecord` VALUES ('3', '2', '1', '2', '2025-06-29 12:17:37', '4', '问且', '2025-06-24 14:33:18', '就是不通过');
INSERT INTO `checkoutrecord` VALUES ('4', '2', '0', '1', '2025-06-25 19:14:52', '2', '稍等', '2025-06-24 14:40:59', '发生');
INSERT INTO `checkoutrecord` VALUES ('5', '32', '0', '1', '2025-06-30 12:07:46', '2', '不想呆了', '2025-06-29 15:33:47', '哈哈');
INSERT INTO `checkoutrecord` VALUES ('6', '18', '0', '1', '2025-07-04 13:17:15', '2', '分', '2025-07-10 00:00:00', '好');
INSERT INTO `checkoutrecord` VALUES ('7', '15', '0', '1', '2025-07-04 13:19:34', '2', '大三', '2025-07-05 00:00:00', '的撒');
INSERT INTO `checkoutrecord` VALUES ('8', '2', '0', '1', '2025-07-07 15:28:41', null, 'haha', '2015-07-06 20:04:02', '五');
INSERT INTO `checkoutrecord` VALUES ('9', '11', '0', '1', '2025-07-07 16:25:21', '2', '我觉得这个养老中心不好，不想住了，想离开', '2025-07-07 15:29:12', '退住理由合理，时间正常');
INSERT INTO `checkoutrecord` VALUES ('10', '11', '0', '1', '2025-07-08 15:05:27', '2', '不喜欢这个地方，不想住了', '2025-07-09 00:00:00', '退住理由不充分且存在胡乱编写嫌疑');

-- ----------------------------
-- Table structure for `customer`
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer` (
  `customer_id` int NOT NULL AUTO_INCREMENT COMMENT '客户ID（主键）',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `age` int DEFAULT NULL COMMENT '年龄',
  `gender` char(1) DEFAULT NULL COMMENT '性别（M:男 F:女）',
  `id_num` varchar(20) NOT NULL COMMENT '身份证号（唯一）',
  `blood_type` varchar(5) DEFAULT NULL COMMENT '血型',
  `family` varchar(100) DEFAULT NULL COMMENT '家属信息',
  `tel` varchar(20) NOT NULL COMMENT '联系电话',
  `building` varchar(20) DEFAULT NULL COMMENT '楼栋号',
  `bed_id` int DEFAULT NULL COMMENT '当前床位ID',
  `check_in_time` datetime NOT NULL COMMENT '入住时间',
  `deadline` date DEFAULT NULL COMMENT '预定离开日期',
  `level_id` int DEFAULT NULL COMMENT '护理等级ID',
  `user_id` int DEFAULT NULL COMMENT '护工ID',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0:退住 1:在住）',
  `type` tinyint NOT NULL,
  `image` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT '123456',
  PRIMARY KEY (`customer_id`),
  UNIQUE KEY `id_num` (`id_num`),
  KEY `bed_id` (`bed_id`),
  KEY `level_id` (`level_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `customer_ibfk_1` FOREIGN KEY (`bed_id`) REFERENCES `bedinformation` (`bed_id`),
  CONSTRAINT `customer_ibfk_2` FOREIGN KEY (`level_id`) REFERENCES `nursinglevel` (`level_id`),
  CONSTRAINT `customer_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储客户信息';

-- ----------------------------
-- Records of customer
-- ----------------------------
INSERT INTO `customer` VALUES ('-1457397758', '王博妍', '22', 'F', '130582200302251225', 'A', '赛事是', '17633088861', '606', '1', '2025-06-19 16:13:11', null, null, '2', '2', '0', null, '123456');
INSERT INTO `customer` VALUES ('1', '赵六', '65', 'M', '110101195001011234', 'A型', '赵小六', '13800138003', '606', '3', '2025-06-18 20:49:21', '2026-06-18', null, '1', '2', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('2', '钱七', '70', 'F', '110101194502022345', 'B型', '钱小七', '13800138004', '606', '2', '2025-06-18 20:49:21', '2026-06-18', '2', null, '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('3', '孙八', '85', 'M', '110101194003033456', 'AB型', '孙小八', '13800138005', null, '19', '2025-06-18 20:49:21', '2026-06-18', '3', '3', '2', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('4', 'Chris Brown', '73', 'M', '110101195204041234', 'O型', 'Brown Jr.', '13800138009', null, '6', '2025-06-18 20:49:21', '2026-12-18', '1', '1', '2', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('5', 'Sarah Davis', '72', 'F', '110101194805052345', 'AB型', 'Davis Sr.', '13800138010', '606', '7', '2025-06-18 20:49:21', '2026-12-18', '2', '3', '2', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('6', 'Michael Wilson', '76', 'M', '110101194206063456', 'B型', 'Wilson Jr.', '13800138011', '606', '8', '2025-06-18 20:49:21', '2026-12-18', '3', null, '4', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('7', 'Jessica Taylor', '85', 'F', '110101194007074567', 'A型', 'Taylor Sr.', '13800138012', null, '9', '2025-06-18 20:49:21', '2026-12-18', '1', '4', '2', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('8', 'Andrew Lee', '85', 'M', '110101193508085678', 'AB型', 'Lee Jr.', '13800138013', '606', '10', '2025-06-18 20:49:21', '2026-12-18', '2', '5', '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('9', 'haha', '23', 'M', '130582200202251225', 'A型', 'aa', '13522743009', '606', null, '2025-05-01 17:01:02', '2025-06-04', null, '2', '4', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('10', '哈哈哈哈', '22', 'M', '130582200304251225', 'A型', '所示', '13514754181', '606', null, '2025-04-01 17:22:51', '2025-06-05', '4', '2', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('11', '你好', '22', 'F', '130582200302251265', 'A型', 'hi哦吼', '17622584532', '606', null, '2025-03-01 22:50:27', '2025-07-25', null, null, '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('13', '你好', '22', 'F', '130582200302251266', 'A型', 'hi哦吼', '17622584532', null, null, '2025-01-01 22:56:38', '2025-07-25', null, '3', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('15', '你好', '22', 'F', '130582200302251267', 'A型', 'hi哦吼', '17622584532', '606', null, '2025-02-01 22:58:55', '2025-07-25', null, null, '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('16', '你好', '22', 'F', '130582200302251278', 'A型', 'hi哦吼', '17622584532', '606', null, '2025-06-24 23:00:44', '2025-07-25', '2', null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('17', '你好', '22', 'F', '130582200302251279', 'A型', 'hi哦吼', '17622584532', '606', null, '2025-06-24 23:01:12', '2025-07-25', null, null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('18', '你好', '22', 'F', '130582200302251280', 'A型', 'hi哦吼', '17622584532', '606', null, '2025-06-24 23:11:11', '2025-07-25', null, null, '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('19', '萨阿丹是', '22', 'F', '130582200301274225', 'B型', '聚焦', '13538543561', '606', null, '2025-06-24 23:21:13', '2025-06-26', null, '2', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('20', '哈哈', '22', 'F', '130582200302251495', 'A型', '认为热望v ', '17633088854', '606', null, '2025-06-24 23:36:03', '2025-06-28', null, null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('21', '初始时', '22', 'M', '130582200302254532', 'A型', '实打实', '13538543562', '606', '3', '2025-06-24 23:44:07', '2025-06-26', null, null, '0', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('22', '对的', '22', 'M', '130582200345681225', 'B型', '的撒', '13538543562', '606', '11', '2025-06-24 23:47:30', '2025-06-27', null, null, '0', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('23', '哈哈', '14', 'M', '130582201102251225', 'B型', '哈哈', '17633088851', '606', '13', '2025-06-25 11:13:07', '2025-06-30', null, null, '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('24', '哈哈烦烦烦', '22', 'M', '130582200302251785', 'A型', '大大', '17633088875', '606', '20', '2025-06-25 11:18:27', '2025-06-12', null, '2', '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('26', '哈哈烦烦烦', '22', 'M', '130582200312251785', 'A型', '大大', '17633088875', '606', '20', '2025-06-25 11:19:29', '2025-06-12', null, null, '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('27', '大撒达', '12', 'M', '130582201307211248', 'AB型', '笪笪', '17633087543', '606', '11', '2025-06-25 11:21:15', '2025-06-13', null, null, '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('29', '大撒达', '12', 'M', '130582201307214248', 'AB型', '笪笪', '17633087543', '606', '11', '2025-06-25 11:23:02', '2025-06-13', null, null, '0', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('30', '李兆琦', '65', 'F', '130582196002254718', 'B型', '汪苏泷', '17633082463', '606', '4', '2025-06-29 13:20:48', '2026-06-29', null, null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('32', '李兆琦', '65', 'F', '130582196002254720', 'B型', '汪苏泷', '17633082463', '606', '17', '2025-06-29 13:22:18', '2026-06-29', '3', null, '3', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('33', '动释放', '22', 'F', '130582200312225210', 'A型', '大撒达', '17633088821', '606', '9', '2025-06-29 13:27:29', '2025-06-20', null, null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('34', 'hi哦大厚', '22', 'F', '130582200302132645', 'A型', '哈哈', '17633087654', '606', '16', '2025-06-30 13:47:32', '2026-06-30', '1', null, '2', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');
INSERT INTO `customer` VALUES ('35', '张三', '76', 'M', '11010119491231002X', 'A型', '李谷歌', '13800138000', '606', '19', '2024-07-01 00:00:00', '2025-07-01', '2', null, '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '123456');

-- ----------------------------
-- Table structure for `customermealcalendar`
-- ----------------------------
DROP TABLE IF EXISTS `customermealcalendar`;
CREATE TABLE `customermealcalendar` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `info` varchar(200) DEFAULT NULL COMMENT '特殊需求',
  `time` date DEFAULT NULL COMMENT '瀹為檯鐢ㄩ鏃堕棿',
  `calendar_id` int NOT NULL COMMENT '关联餐食日历ID',
  PRIMARY KEY (`id`),
  KEY `customer_id` (`customer_id`),
  KEY `calendar_id` (`calendar_id`),
  CONSTRAINT `customermealcalendar_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `customermealcalendar_ibfk_2` FOREIGN KEY (`calendar_id`) REFERENCES `mealcalendar` (`calendar_id`)
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户餐食日历关联表';

-- ----------------------------
-- Records of customermealcalendar
-- ----------------------------
INSERT INTO `customermealcalendar` VALUES ('39', '27', '哈哈', null, '11');
INSERT INTO `customermealcalendar` VALUES ('40', '27', '噶发', null, '11');
INSERT INTO `customermealcalendar` VALUES ('41', '27', '根深蒂固', null, '13');
INSERT INTO `customermealcalendar` VALUES ('42', '-1457397758', '哈哈', '2025-07-06', '13');
INSERT INTO `customermealcalendar` VALUES ('43', '-1457397758', '撒旦', '2025-07-06', '23');
INSERT INTO `customermealcalendar` VALUES ('44', '-1457397758', 'xa ', '2025-07-05', '11');
INSERT INTO `customermealcalendar` VALUES ('45', '-1457397758', 'ASDADS A', '2025-07-05', '11');
INSERT INTO `customermealcalendar` VALUES ('47', '27', 'sss', '2025-06-26', '16');
INSERT INTO `customermealcalendar` VALUES ('48', '32', '多来两根', '2025-06-30', '23');
INSERT INTO `customermealcalendar` VALUES ('49', '32', '咸一点', '2025-06-30', '24');
INSERT INTO `customermealcalendar` VALUES ('50', '34', '谷歌', '2025-06-30', '23');
INSERT INTO `customermealcalendar` VALUES ('51', '34', '哦i哦i', '2025-07-02', '27');
INSERT INTO `customermealcalendar` VALUES ('52', '2', 'hahahha', '2025-07-06', '34');
INSERT INTO `customermealcalendar` VALUES ('53', '2', '????水煮蛋', '2025-07-06', '34');
INSERT INTO `customermealcalendar` VALUES ('54', '2', '噶', '2025-07-06', '34');
INSERT INTO `customermealcalendar` VALUES ('55', '2', '的撒', '2025-07-06', '39');

-- ----------------------------
-- Table structure for `customerproject`
-- ----------------------------
DROP TABLE IF EXISTS `customerproject`;
CREATE TABLE `customerproject` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `project_id` int NOT NULL COMMENT '关联项目ID',
  `status` tinyint DEFAULT '1' COMMENT '状态（0:到期 1:正常）',
  `remaining` int NOT NULL COMMENT '剩余次数',
  `buy_time` datetime NOT NULL COMMENT '购买时间',
  `deadline` date DEFAULT NULL COMMENT '到期时间',
  `level_id` int DEFAULT NULL COMMENT '关联护理等级ID',
  PRIMARY KEY (`id`),
  KEY `customer_id` (`customer_id`),
  KEY `project_id` (`project_id`),
  KEY `level_id` (`level_id`),
  CONSTRAINT `customerproject_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `customerproject_ibfk_2` FOREIGN KEY (`project_id`) REFERENCES `nursingproject` (`project_id`),
  CONSTRAINT `customerproject_ibfk_3` FOREIGN KEY (`level_id`) REFERENCES `nursinglevel` (`level_id`)
) ENGINE=InnoDB AUTO_INCREMENT=133 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储客户关联的护理项目';

-- ----------------------------
-- Records of customerproject
-- ----------------------------
INSERT INTO `customerproject` VALUES ('24', '2', '1', '1', '1', '2025-06-23 11:15:09', '2025-09-23', '2');
INSERT INTO `customerproject` VALUES ('25', '2', '2', '1', '0', '2025-06-23 11:15:09', '2025-09-23', '2');
INSERT INTO `customerproject` VALUES ('26', '2', '4', '1', '1', '2025-06-23 11:15:09', '2025-09-23', '2');
INSERT INTO `customerproject` VALUES ('27', '2', '5', '1', '1', '2025-06-23 11:15:09', '2025-09-23', '2');
INSERT INTO `customerproject` VALUES ('28', '2', '6', '1', '1', '2025-06-23 11:15:09', '2025-09-23', '2');
INSERT INTO `customerproject` VALUES ('89', '3', '1', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('90', '3', '2', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('91', '3', '4', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('92', '3', '5', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('93', '3', '6', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('94', '3', '7', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('95', '3', '8', '1', '1', '2025-06-23 11:39:23', '2025-09-23', '3');
INSERT INTO `customerproject` VALUES ('96', '10', '1', '1', '2', '2025-06-23 11:39:27', '2025-09-23', '4');
INSERT INTO `customerproject` VALUES ('97', '10', '2', '1', '121', '2025-06-23 11:39:27', '2025-09-23', '4');
INSERT INTO `customerproject` VALUES ('98', '10', '4', '1', '0', '2025-06-23 11:39:27', '2025-09-23', '4');
INSERT INTO `customerproject` VALUES ('99', '10', '5', '1', '1', '2025-06-23 11:39:27', '2025-09-23', '4');
INSERT INTO `customerproject` VALUES ('105', '16', '2', '1', '60', '2025-06-28 20:52:45', '2025-09-28', '2');
INSERT INTO `customerproject` VALUES ('106', '16', '4', '1', '60', '2025-06-28 20:52:45', '2025-09-28', '2');
INSERT INTO `customerproject` VALUES ('107', '16', '5', '1', '90', '2025-06-28 20:52:45', '2025-09-28', '2');
INSERT INTO `customerproject` VALUES ('108', '16', '6', '1', '60', '2025-06-28 20:52:45', '2025-09-28', '2');
INSERT INTO `customerproject` VALUES ('109', '32', '2', '1', '59', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('110', '32', '4', '1', '60', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('111', '32', '5', '1', '90', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('112', '32', '6', '1', '60', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('113', '32', '7', '1', '60', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('114', '32', '8', '1', '30', '2025-06-29 13:42:04', '2025-09-29', '3');
INSERT INTO `customerproject` VALUES ('124', '34', '2', '1', '2', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('125', '34', '4', '1', '2', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('126', '34', '6', '1', '2', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('127', '34', '7', '1', '2', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('128', '34', '8', '1', '1', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('129', '34', '16', '1', '11', '2025-07-01 17:27:04', '2025-10-01', '1');
INSERT INTO `customerproject` VALUES ('130', '35', '2', '1', '2', '2025-07-02 00:02:43', '2025-10-02', '2');
INSERT INTO `customerproject` VALUES ('131', '35', '4', '1', '2', '2025-07-02 00:02:43', '2025-10-02', '2');
INSERT INTO `customerproject` VALUES ('132', '35', '6', '1', '2', '2025-07-02 00:02:43', '2025-10-02', '2');

-- ----------------------------
-- Table structure for `levelproject`
-- ----------------------------
DROP TABLE IF EXISTS `levelproject`;
CREATE TABLE `levelproject` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '鍏宠仈ID锛堜富閿級',
  `level_id` int NOT NULL COMMENT '关联护理等级ID',
  `project_id` int NOT NULL COMMENT '关联护理项目ID',
  PRIMARY KEY (`id`),
  KEY `level_id` (`level_id`),
  KEY `project_id` (`project_id`),
  CONSTRAINT `levelproject_ibfk_1` FOREIGN KEY (`level_id`) REFERENCES `nursinglevel` (`level_id`),
  CONSTRAINT `levelproject_ibfk_2` FOREIGN KEY (`project_id`) REFERENCES `nursingproject` (`project_id`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储护理级别与项目的对应关系';

-- ----------------------------
-- Records of levelproject
-- ----------------------------
INSERT INTO `levelproject` VALUES ('1', '1', '1');
INSERT INTO `levelproject` VALUES ('3', '2', '1');
INSERT INTO `levelproject` VALUES ('4', '2', '2');
INSERT INTO `levelproject` VALUES ('5', '2', '3');
INSERT INTO `levelproject` VALUES ('6', '3', '1');
INSERT INTO `levelproject` VALUES ('7', '3', '2');
INSERT INTO `levelproject` VALUES ('8', '3', '3');
INSERT INTO `levelproject` VALUES ('9', '1', '4');
INSERT INTO `levelproject` VALUES ('11', '2', '4');
INSERT INTO `levelproject` VALUES ('12', '2', '5');
INSERT INTO `levelproject` VALUES ('13', '2', '6');
INSERT INTO `levelproject` VALUES ('14', '3', '4');
INSERT INTO `levelproject` VALUES ('15', '3', '5');
INSERT INTO `levelproject` VALUES ('16', '3', '6');
INSERT INTO `levelproject` VALUES ('17', '3', '7');
INSERT INTO `levelproject` VALUES ('18', '3', '8');
INSERT INTO `levelproject` VALUES ('19', '4', '1');
INSERT INTO `levelproject` VALUES ('20', '4', '2');
INSERT INTO `levelproject` VALUES ('21', '4', '3');
INSERT INTO `levelproject` VALUES ('22', '4', '4');
INSERT INTO `levelproject` VALUES ('23', '4', '5');
INSERT INTO `levelproject` VALUES ('24', '5', '1');
INSERT INTO `levelproject` VALUES ('25', '5', '2');
INSERT INTO `levelproject` VALUES ('26', '5', '3');
INSERT INTO `levelproject` VALUES ('27', '5', '4');
INSERT INTO `levelproject` VALUES ('28', '5', '5');
INSERT INTO `levelproject` VALUES ('29', '5', '6');
INSERT INTO `levelproject` VALUES ('30', '5', '7');
INSERT INTO `levelproject` VALUES ('31', '5', '8');
INSERT INTO `levelproject` VALUES ('32', '1', '3');
INSERT INTO `levelproject` VALUES ('33', '1', '2');
INSERT INTO `levelproject` VALUES ('34', '10', '1');
INSERT INTO `levelproject` VALUES ('35', '5', '9');
INSERT INTO `levelproject` VALUES ('36', '5', '11');
INSERT INTO `levelproject` VALUES ('37', '10', '2');
INSERT INTO `levelproject` VALUES ('38', '10', '4');
INSERT INTO `levelproject` VALUES ('39', '11', '2');
INSERT INTO `levelproject` VALUES ('40', '11', '5');
INSERT INTO `levelproject` VALUES ('41', '11', '7');
INSERT INTO `levelproject` VALUES ('42', '1', '6');
INSERT INTO `levelproject` VALUES ('43', '1', '6');
INSERT INTO `levelproject` VALUES ('44', '1', '7');
INSERT INTO `levelproject` VALUES ('45', '1', '8');
INSERT INTO `levelproject` VALUES ('46', '1', '16');
INSERT INTO `levelproject` VALUES ('48', '1', '15');
INSERT INTO `levelproject` VALUES ('49', '2', '7');

-- ----------------------------
-- Table structure for `meal`
-- ----------------------------
DROP TABLE IF EXISTS `meal`;
CREATE TABLE `meal` (
  `meal_id` int NOT NULL AUTO_INCREMENT COMMENT '餐食ID（主键）',
  `meal_name` varchar(50) NOT NULL COMMENT '餐食名称',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `price` decimal(10,2) DEFAULT NULL,
  `status` int unsigned DEFAULT '1',
  PRIMARY KEY (`meal_id`)
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储提供的标准餐食';

-- ----------------------------
-- Records of meal
-- ----------------------------
INSERT INTO `meal` VALUES ('16', '油条', 'D:/code/Home/upload/2ca84c63-7f4e-4dec-9c1d-5c54c3b818ac_ac7ecf1e5fcebc9c777f99dd507638677825.jpeg', '0.50', '0');
INSERT INTO `meal` VALUES ('18', '水煮蛋', 'D:/code/Home/upload/dd036174-2c2d-45f7-b424-3cd2c2f0e430_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.50', '0');
INSERT INTO `meal` VALUES ('19', '豆浆', 'D:/code/Home/upload/5e17c859-ae81-41dd-8a12-9953dfedbed9_豆浆.webp', '2.00', '0');
INSERT INTO `meal` VALUES ('20', '包子', 'D:/code/Home/upload/2253c4d1-d3a9-44ef-b20b-7846ca628496_baozi.webp', '1.00', '0');
INSERT INTO `meal` VALUES ('21', '粥', 'D:/code/Home/upload/671a4a22-9d9f-4869-ae34-d631c3c54ba4_xiaomizhou.webp', '2.00', '0');
INSERT INTO `meal` VALUES ('22', '咸菜', 'D:/code/Home/upload/65ceb6b1-b93c-48ae-84bb-8f24d6bc2d39_xiancai.webp', '1.00', '0');
INSERT INTO `meal` VALUES ('24', '咸菜', 'D:/code/Home/upload/1e469733-54bd-4063-8693-5d4a56361c6f_xiancai.webp', '1.00', '0');
INSERT INTO `meal` VALUES ('25', 'gaga', 'D:/code/Home/upload/96641eb6-3c95-4cf5-aeab-54ed5864a014_xiancai.webp', '1.00', '0');
INSERT INTO `meal` VALUES ('26', '哈哈', 'D:/code/Home/upload/f90a2fab-3d1b-4d34-ad16-763ffe91fd9f_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.40', '0');
INSERT INTO `meal` VALUES ('27', '成绩单', 'D:/nuesoft/nursing/back/upload3c6ca5cc-db5b-43a6-9cc3-2f34a0ced9f3_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.30', '0');
INSERT INTO `meal` VALUES ('28', '哈哈哈哈', 'D:/nuesoft/nursing/back/upload21158f4c-2d97-4699-b4e4-82663c474082_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.30', '0');
INSERT INTO `meal` VALUES ('29', '大撒大撒', '440a3ea5-8559-40db-9296-4159169d2338_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.20', '0');
INSERT INTO `meal` VALUES ('30', '大撒达', 'ee4fcb8d-82e8-4651-8af4-be7d29881757_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.20', '0');
INSERT INTO `meal` VALUES ('31', '大撒达', 'eeea294e-8613-4c61-a432-a9e70311a507_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.10', '0');
INSERT INTO `meal` VALUES ('32', '哈哈哈', 'd9c2f141-2e0c-4252-8ce3-dcb2e10bb09f_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg', '0.10', '0');
INSERT INTO `meal` VALUES ('33', '吊袜带', 'e46400e7-6995-4096-a7de-096756694f58_ac7ecf1e5fcebc9c777f99dd507638677825.jpeg', '0.10', '0');
INSERT INTO `meal` VALUES ('34', 'ni', 'f85911d2-311d-4431-ba28-249b78fd56a7_ac7ecf1e5fcebc9c777f99dd507638677825.jpeg', '100.00', '0');
INSERT INTO `meal` VALUES ('35', '炒土豆片', '1013a73c-481b-4c14-9f2a-09da4eb0a2bf_1d99c9404b8c7134b8ec19b628c67ef4.jpeg', '2.00', '1');
INSERT INTO `meal` VALUES ('36', '小米粥', '4801ebcc-901f-44e9-a038-062dfdf556f1_ab248e9254f190296130a0fd9f54c693.jpeg', '0.60', '1');
INSERT INTO `meal` VALUES ('37', '包子', 'cbf58fc0-3b7c-4aa3-b073-1b5d6be42324_0d89137c4f6c25f295d478c934a86240.png', '0.70', '1');
INSERT INTO `meal` VALUES ('38', '豆腐脑', 'f4dfd344-fb84-4e60-b38a-453c7102ac72_1372a67e0dcde02296392e2f39ab9709.jpeg', '2.00', '1');
INSERT INTO `meal` VALUES ('39', '油条', '294bc799-e46f-4f14-b61b-9d402405eece_8870045314649cc2280c242d3f9d35db.jpeg', '1.00', '1');
INSERT INTO `meal` VALUES ('40', '鸡蛋', 'd15f7d7d-e564-4997-a909-49cd8efe2567_474d755d66c4fefb0c1a47138d5091d9.jpeg', '0.50', '1');
INSERT INTO `meal` VALUES ('41', '米饭', '16834d3f-4aa0-4e3e-bc5e-91228b08af30_35eb76b851be8273483780552a4f365c.jpg', '2.00', '1');
INSERT INTO `meal` VALUES ('42', '馒头', 'b64c5b36-7f06-4d0f-ae6a-2596f9c25f29_c6708f7a9115494c57156b4d307a6898.jpeg', '0.50', '1');
INSERT INTO `meal` VALUES ('43', '清蒸鲈鱼', '08c305c8-ad0c-44bb-a5a7-03c835cdbb8c_2c82bc8454918a0a36369f6fcce0548b.jpg', '20.00', '1');
INSERT INTO `meal` VALUES ('44', '五花肉', '1bba63a1-ea52-4b44-a485-99a8287d225f_52721a6a66d235c6c28a18d45ab97382.jpg', '6.00', '1');
INSERT INTO `meal` VALUES ('45', '炒菌菇', '62e7ee0c-1def-410d-8396-a295000766a6_10383176c28677db88a51ff434d08d73.jpeg', '4.00', '1');
INSERT INTO `meal` VALUES ('46', '清炒菜心', '9f61c9d1-3fa3-4c25-a185-9262b42c1ddd_4ed03c973bc2ece8911b2dca9e80faa2.jpg', '1.00', '1');
INSERT INTO `meal` VALUES ('47', '小炒黄牛肉', '40c020d8-1264-4ef2-b587-f5f8d369dfec_5c2be0ab53324e3d9d7d6bf6f3ceb7e2.png', '4.00', '1');
INSERT INTO `meal` VALUES ('48', '油闷大虾', 'dc99a599-1999-455e-8dc6-9ecfe6b09ba5_c77ec32acdcbf1f5a2cda294a4f2ea2f.jpeg', '6.00', '1');

-- ----------------------------
-- Table structure for `mealcalendar`
-- ----------------------------
DROP TABLE IF EXISTS `mealcalendar`;
CREATE TABLE `mealcalendar` (
  `calendar_id` int NOT NULL AUTO_INCREMENT COMMENT '日历ID（主键）',
  `meal_id` int NOT NULL COMMENT '关联餐食ID',
  `date` date NOT NULL COMMENT '日期',
  `type` varchar(20) NOT NULL COMMENT '餐食类型（早/午/晚）',
  PRIMARY KEY (`calendar_id`),
  KEY `meal_id` (`meal_id`),
  CONSTRAINT `mealcalendar_ibfk_1` FOREIGN KEY (`meal_id`) REFERENCES `meal` (`meal_id`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储膳食计划';

-- ----------------------------
-- Records of mealcalendar
-- ----------------------------
INSERT INTO `mealcalendar` VALUES ('11', '16', '2025-06-26', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('12', '18', '2025-06-26', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('13', '20', '2025-06-26', 'lunch');
INSERT INTO `mealcalendar` VALUES ('15', '21', '2025-06-26', 'dinner');
INSERT INTO `mealcalendar` VALUES ('16', '16', '2025-06-26', 'dinner');
INSERT INTO `mealcalendar` VALUES ('17', '21', '2025-06-26', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('18', '19', '2025-06-26', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('19', '20', '2025-06-26', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('21', '16', '2025-06-25', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('22', '20', '2025-06-25', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('23', '16', '2025-06-30', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('24', '25', '2025-06-30', 'lunch');
INSERT INTO `mealcalendar` VALUES ('25', '18', '2025-06-30', 'dinner');
INSERT INTO `mealcalendar` VALUES ('26', '26', '2025-07-02', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('27', '18', '2025-07-02', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('28', '18', '2025-07-01', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('29', '18', '2025-07-01', 'lunch');
INSERT INTO `mealcalendar` VALUES ('30', '18', '2025-07-01', 'dinner');
INSERT INTO `mealcalendar` VALUES ('31', '33', '2025-07-02', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('32', '33', '2025-07-02', 'lunch');
INSERT INTO `mealcalendar` VALUES ('33', '33', '2025-07-02', 'dinner');
INSERT INTO `mealcalendar` VALUES ('34', '18', '2025-07-03', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('35', '34', '2025-07-03', 'lunch');
INSERT INTO `mealcalendar` VALUES ('36', '34', '2025-07-03', 'dinner');
INSERT INTO `mealcalendar` VALUES ('37', '33', '2025-07-03', 'dinner');
INSERT INTO `mealcalendar` VALUES ('38', '20', '2025-07-03', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('39', '34', '2025-07-06', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('40', '34', '2025-07-06', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('41', '34', '2025-07-06', 'lunch');
INSERT INTO `mealcalendar` VALUES ('42', '34', '2025-07-06', 'lunch');
INSERT INTO `mealcalendar` VALUES ('43', '36', '2025-07-09', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('44', '37', '2025-07-09', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('45', '38', '2025-07-09', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('46', '39', '2025-07-09', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('47', '40', '2025-07-09', 'breakfast');
INSERT INTO `mealcalendar` VALUES ('48', '35', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('49', '41', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('50', '42', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('51', '43', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('52', '45', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('53', '46', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('54', '47', '2025-07-09', 'lunch');
INSERT INTO `mealcalendar` VALUES ('55', '41', '2025-07-09', 'dinner');
INSERT INTO `mealcalendar` VALUES ('56', '42', '2025-07-09', 'dinner');
INSERT INTO `mealcalendar` VALUES ('57', '43', '2025-07-09', 'dinner');
INSERT INTO `mealcalendar` VALUES ('58', '45', '2025-07-09', 'dinner');
INSERT INTO `mealcalendar` VALUES ('59', '46', '2025-07-09', 'dinner');

-- ----------------------------
-- Table structure for `message`
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `send` int NOT NULL COMMENT '发送方ID',
  `receive` int NOT NULL COMMENT '接收方ID',
  `content` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '状态: 0-未读, 1-已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_receive_status` (`receive`,`status`),
  KEY `idx_send_receive` (`send`,`receive`),
  KEY `idx_create_time` (`create_time` DESC)
) ENGINE=InnoDB AUTO_INCREMENT=61 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息中心表';

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES ('1', '1', '4', '您的外出申请已通过审批', '1', '2025-06-28 23:01:38');
INSERT INTO `message` VALUES ('2', '4', '4', '您的外出申请已通过审批', '1', '2025-06-28 23:11:50');
INSERT INTO `message` VALUES ('3', '4', '4', '您的外出申请已通过审批', '1', '2025-06-28 23:18:44');
INSERT INTO `message` VALUES ('4', '4', '4', '您的外出申请已通过审批', '1', '2025-06-28 23:19:40');
INSERT INTO `message` VALUES ('5', '1', '4', '您的外出申请已通过审批', '1', '2025-06-28 23:51:14');
INSERT INTO `message` VALUES ('6', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 00:07:49');
INSERT INTO `message` VALUES ('7', '4', '4', '您的外出申请已通过审批', '1', '2025-06-29 00:10:47');
INSERT INTO `message` VALUES ('8', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 00:56:24');
INSERT INTO `message` VALUES ('9', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:07:49');
INSERT INTO `message` VALUES ('10', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:12:03');
INSERT INTO `message` VALUES ('11', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:15:44');
INSERT INTO `message` VALUES ('12', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:22:39');
INSERT INTO `message` VALUES ('13', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:24:23');
INSERT INTO `message` VALUES ('14', '1', '4', '您的外出申请已通过审批', '1', '2025-06-29 01:24:48');
INSERT INTO `message` VALUES ('15', '1', '4', 'Chris Brown的外出申请未通过审批，请查看具体原因', '1', '2025-06-29 12:09:42');
INSERT INTO `message` VALUES ('16', '1', '4', '钱七的退住审核未通过，请查看详细审核原因', '1', '2025-06-29 12:17:37');
INSERT INTO `message` VALUES ('17', '1', '4', '李兆琦的外出申请未通过审批，请查看具体原因', '1', '2025-06-29 13:49:31');
INSERT INTO `message` VALUES ('18', '2', '1', '李兆琦 提出外出申请，请及时查看', '1', '2025-06-29 14:17:51');
INSERT INTO `message` VALUES ('19', '1', '2', '李兆琦的外出申请已通过审批', '1', '2025-06-29 14:30:27');
INSERT INTO `message` VALUES ('20', '2', '1', '李兆琦 提出外出申请，请及时查看', '1', '2025-06-29 15:15:37');
INSERT INTO `message` VALUES ('21', '2', '1', '李兆琦 提出外出申请，请及时查看', '1', '2025-06-29 15:20:29');
INSERT INTO `message` VALUES ('22', '2', '1', '李兆琦 提出外出申请，请及时查看', '1', '2025-06-29 15:24:30');
INSERT INTO `message` VALUES ('23', '2', '1', '李兆琦 提交了退住申请，请及时查看', '1', '2025-06-29 15:33:48');
INSERT INTO `message` VALUES ('24', '1', '2', '已新增分配客户18，请及时查看', '1', '2025-06-29 15:53:08');
INSERT INTO `message` VALUES ('25', '1', '2', '已新增分配客户,请及时查看', '1', '2025-06-29 15:53:56');
INSERT INTO `message` VALUES ('26', '1', '2', '李兆琦的退住审核已通过', '1', '2025-06-30 12:07:46');
INSERT INTO `message` VALUES ('27', '1', '2', '已新增分配客户,请及时查看', '1', '2025-06-30 13:56:24');
INSERT INTO `message` VALUES ('28', '2', '1', 'hi哦大厚 提出外出申请，请及时查看', '1', '2025-06-30 14:02:02');
INSERT INTO `message` VALUES ('29', '1', '2', 'hi哦大厚的外出申请已通过审批', '1', '2025-06-30 14:02:23');
INSERT INTO `message` VALUES ('30', '1', '2', '钱七的外出申请已通过审批', '1', '2025-07-01 01:08:58');
INSERT INTO `message` VALUES ('31', '1', '2', 'Sarah Davis的外出申请已通过审批', '1', '2025-07-01 01:11:27');
INSERT INTO `message` VALUES ('32', '2', '2', '钱七的外出申请已通过审批', '1', '2025-07-01 11:59:00');
INSERT INTO `message` VALUES ('33', '1', '2', '已新增分配客户,请及时查看', '1', '2025-07-02 00:00:05');
INSERT INTO `message` VALUES ('34', '1', '3', '已新增分配客户,请及时查看', '0', '2025-07-03 00:31:28');
INSERT INTO `message` VALUES ('35', '1', '3', '已新增分配客户,请及时查看', '0', '2025-07-04 12:16:05');
INSERT INTO `message` VALUES ('36', '2', '1', '你好 提交了退住申请，请及时查看', '1', '2025-07-04 13:11:47');
INSERT INTO `message` VALUES ('37', '1', '2', '你好的退住审核已通过', '1', '2025-07-04 13:17:16');
INSERT INTO `message` VALUES ('38', '2', '1', '你好 提交了退住申请，请及时查看', '0', '2025-07-04 13:19:20');
INSERT INTO `message` VALUES ('39', '1', '2', '你好的退住审核已通过', '1', '2025-07-04 13:19:34');
INSERT INTO `message` VALUES ('40', '1', '2', '你好的外出申请已通过审批', '1', '2025-07-04 14:32:05');
INSERT INTO `message` VALUES ('41', '1', '2', '你好的外出申请已通过审批', '1', '2025-07-04 14:32:08');
INSERT INTO `message` VALUES ('42', '1', '4', 'Chris Brown的外出申请已通过审批', '0', '2025-07-04 14:32:10');
INSERT INTO `message` VALUES ('43', '1', '3', '孙八的外出申请已被拒绝审批，理由：外出时间过长; ', '0', '2025-07-07 15:16:46');
INSERT INTO `message` VALUES ('44', '1', '2', '你好的外出申请已通过审批，理由：家人陪同，外出时间合理，理由正常', '1', '2025-07-07 15:19:24');
INSERT INTO `message` VALUES ('45', '1', '4', '李兆琦的外出申请已通过审批，理由：外出时间过长; ', '0', '2025-07-07 15:23:14');
INSERT INTO `message` VALUES ('46', '1', '2', '你好的外出申请已通过审批，理由：退住理由合理，时间正常', '1', '2025-07-07 16:25:21');
INSERT INTO `message` VALUES ('47', '1', '1', '赵六的外出申请已通过审批，理由：计划外出时间与实际外出时间一致，外出原因合理（医院复诊），联系信息完整，具备可信度。', '1', '2025-07-07 23:47:04');
INSERT INTO `message` VALUES ('48', '1', '3', '孙八的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:38');
INSERT INTO `message` VALUES ('49', '1', '4', 'Chris Brown的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:39');
INSERT INTO `message` VALUES ('50', '1', '5', 'Sarah Davis的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:40');
INSERT INTO `message` VALUES ('51', '1', '1', '赵六的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:42');
INSERT INTO `message` VALUES ('52', '1', '4', 'Chris Brown的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:43');
INSERT INTO `message` VALUES ('53', '1', '3', '孙八的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '0', '2025-07-07 23:57:44');
INSERT INTO `message` VALUES ('54', '1', '2', 'Sarah Davis的外出申请已被拒绝审批，理由：外出时长为负值，直接判为不允许。', '1', '2025-07-07 23:57:45');
INSERT INTO `message` VALUES ('55', '1', '2', '你好的外出申请已被拒绝审批，理由：外出理由不清晰且疑似乱码，无法判断外出合理性；虽然陪同人员有值，但内容为无效信息（大撒达）；计划回院时间与外出时间间隔过长（超过20天），未提供合理解释；外出理由不符合正常逻辑。', '1', '2025-07-08 00:04:23');
INSERT INTO `message` VALUES ('56', '1', '2', '你好的外出申请已通过审批，理由：外出时间早于计划回院时间，符合逻辑；外出理由为回老家探亲，并说明了请假时间较长的原因，理由合理且表达清晰；有陪同人员信息，联系电话已预留，所有信息完整且符合外出审批要求。', '1', '2025-07-08 00:06:26');
INSERT INTO `message` VALUES ('57', '1', '2', '你好的退住申请已通过审批，理由：退住理由不充分，存在随意性', '1', '2025-07-08 14:38:01');
INSERT INTO `message` VALUES ('58', '1', '2', '你好的退住申请已通过审批，理由：退住理由不充分，缺乏合理依据', '1', '2025-07-08 15:00:55');
INSERT INTO `message` VALUES ('59', '1', '2', '你好的退住申请已通过审批，理由：退住理由不充分且存在胡乱编写嫌疑', '1', '2025-07-08 15:05:27');
INSERT INTO `message` VALUES ('60', '1', '2', '已新增分配客户,请及时查看', '1', '2025-07-08 15:05:49');

-- ----------------------------
-- Table structure for `nursinglevel`
-- ----------------------------
DROP TABLE IF EXISTS `nursinglevel`;
CREATE TABLE `nursinglevel` (
  `level_id` int NOT NULL AUTO_INCREMENT COMMENT '等级ID（主键）',
  `level_name` varchar(50) NOT NULL COMMENT '等级名称',
  `status` tinyint DEFAULT '1' COMMENT '状态（0:停用 1:启用）',
  PRIMARY KEY (`level_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储护理级别信息';

-- ----------------------------
-- Records of nursinglevel
-- ----------------------------
INSERT INTO `nursinglevel` VALUES ('1', '护理0级（能力完好)', '1');
INSERT INTO `nursinglevel` VALUES ('2', '护理1级 （轻度失能）', '1');
INSERT INTO `nursinglevel` VALUES ('3', '护理2级 （中度失能）', '1');
INSERT INTO `nursinglevel` VALUES ('4', '护理3级（重度失能）', '1');
INSERT INTO `nursinglevel` VALUES ('5', '护理4级（极重度失能）', '1');
INSERT INTO `nursinglevel` VALUES ('6', '护理5级', '1');
INSERT INTO `nursinglevel` VALUES ('7', '萨达', '0');
INSERT INTO `nursinglevel` VALUES ('8', '挖的', '0');
INSERT INTO `nursinglevel` VALUES ('9', '是的', '0');
INSERT INTO `nursinglevel` VALUES ('10', '护理5级（瘫痪）', '1');
INSERT INTO `nursinglevel` VALUES ('11', '护理6级', '0');
INSERT INTO `nursinglevel` VALUES ('12', '护理8级', '1');
INSERT INTO `nursinglevel` VALUES ('13', '哈哈', '1');
INSERT INTO `nursinglevel` VALUES ('14', '后i后i', '1');
INSERT INTO `nursinglevel` VALUES ('15', 'v课件课件', '1');

-- ----------------------------
-- Table structure for `nursingproject`
-- ----------------------------
DROP TABLE IF EXISTS `nursingproject`;
CREATE TABLE `nursingproject` (
  `project_id` int NOT NULL AUTO_INCREMENT COMMENT '项目ID（主键）',
  `project_name` varchar(100) NOT NULL COMMENT '项目名称',
  `status` tinyint NOT NULL COMMENT '状态（0:停用 1:启用）',
  `project_info` varchar(1000) DEFAULT NULL COMMENT '项目描述',
  `money` decimal(10,2) NOT NULL COMMENT '单价',
  `cycle` int DEFAULT NULL COMMENT '閸涖劍婀￠敍鍫濄亯閺佸府绱?',
  `num` int DEFAULT NULL COMMENT '频次',
  `number` varchar(20) NOT NULL COMMENT '项目编号',
  `del` int DEFAULT NULL,
  PRIMARY KEY (`project_id`),
  UNIQUE KEY `number` (`number`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储护理项目';

-- ----------------------------
-- Records of nursingproject
-- ----------------------------
INSERT INTO `nursingproject` VALUES ('1', '日常护理', '0', '基础的日常护理服务', '50.00', '1', '1', 'PJ001', '0');
INSERT INTO `nursingproject` VALUES ('2', '康复训练', '1', '专业的康复训练服务', '100.00', '1', '2', 'PJ002', '0');
INSERT INTO `nursingproject` VALUES ('3', '心理辅导', '1', '心理咨询服务', '80.00', '30', '1', 'PJ003', '1');
INSERT INTO `nursingproject` VALUES ('4', 'Specialty Nursing', '1', 'Specialty nursing care services', '120.00', '1', '2', 'PJ004', '0');
INSERT INTO `nursingproject` VALUES ('5', 'Rehabilitation Therapy', '0', 'Professional rehabilitation therapy services', '150.00', '30', '3', 'PJ005', '0');
INSERT INTO `nursingproject` VALUES ('6', 'Physical Therapy', '1', 'Physical therapy services', '100.00', '1', '2', 'PJ006', '0');
INSERT INTO `nursingproject` VALUES ('7', 'Occupational Therapy', '1', 'Occupational therapy services', '100.00', '30', '2', 'PJ007', '0');
INSERT INTO `nursingproject` VALUES ('8', 'Speech Therapy', '1', 'Speech therapy services', '100.00', '30', '1', 'PJ008', '0');
INSERT INTO `nursingproject` VALUES ('9', '哈哈哈', '0', '111', '1.00', '1', '1', '111', '0');
INSERT INTO `nursingproject` VALUES ('11', '哈哈哈', '0', '111', '1.00', '1', '1', '1111', '0');
INSERT INTO `nursingproject` VALUES ('12', '1111', '1', '1111', '11.00', '11', '11', '11111', '0');
INSERT INTO `nursingproject` VALUES ('14', '1111', '1', '1111', '11.00', '11', '11', '1111111', '0');
INSERT INTO `nursingproject` VALUES ('15', '11', '1', 'dsadas', '1.00', '1', '1', 'dwd', '0');
INSERT INTO `nursingproject` VALUES ('16', '日常', '1', '撒十大', '11.00', '11', '11', 'pj0111', '0');

-- ----------------------------
-- Table structure for `nursingrecord`
-- ----------------------------
DROP TABLE IF EXISTS `nursingrecord`;
CREATE TABLE `nursingrecord` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '记录ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `project_id` int NOT NULL COMMENT '关联项目ID',
  `time` datetime NOT NULL COMMENT '服务时间',
  `number` int DEFAULT '1' COMMENT '服务次数',
  `user_id` int NOT NULL COMMENT '护工ID',
  `status` tinyint DEFAULT '1' COMMENT '状态（0:正常 1:移除）',
  `info` text COMMENT '服务备注',
  PRIMARY KEY (`id`),
  KEY `customer_id` (`customer_id`),
  KEY `project_id` (`project_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `nursingrecord_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `nursingrecord_ibfk_2` FOREIGN KEY (`project_id`) REFERENCES `nursingproject` (`project_id`),
  CONSTRAINT `nursingrecord_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储护理记录';

-- ----------------------------
-- Records of nursingrecord
-- ----------------------------
INSERT INTO `nursingrecord` VALUES ('1', '1', '1', '2025-06-23 15:41:24', null, '2', null, '无');
INSERT INTO `nursingrecord` VALUES ('2', '1', '1', '2025-06-23 15:59:45', null, '2', null, '我问问');
INSERT INTO `nursingrecord` VALUES ('3', '2', '1', '2025-06-24 10:00:09', '1', '2', '1', '火狐');
INSERT INTO `nursingrecord` VALUES ('4', '2', '2', '2025-06-24 23:33:08', '1', '2', '1', '好');
INSERT INTO `nursingrecord` VALUES ('5', '32', '2', '2025-06-29 14:06:28', '1', '2', '1', '做了做康复，捏了捏腿');
INSERT INTO `nursingrecord` VALUES ('6', '34', '2', '2025-06-30 14:00:55', '1', '2', '1', '哈哈');
INSERT INTO `nursingrecord` VALUES ('7', '34', '5', '2025-06-30 14:00:55', '1', '2', '1', '哈哈');
INSERT INTO `nursingrecord` VALUES ('8', '10', '4', '2025-07-04 11:43:28', '1', '2', '1', '会断货的');

-- ----------------------------
-- Table structure for `outrecord`
-- ----------------------------
DROP TABLE IF EXISTS `outrecord`;
CREATE TABLE `outrecord` (
  `out_id` int NOT NULL AUTO_INCREMENT COMMENT '外出ID（主键）',
  `customer_id` int NOT NULL COMMENT '关联客户ID',
  `status` tinyint DEFAULT '0' COMMENT '状态（0:已提交 1:审核通过 2:审核不通过）',
  `check_time` datetime DEFAULT NULL COMMENT '审核时间',
  `user_id` int DEFAULT NULL COMMENT '护工ID',
  `out_reason` varchar(200) DEFAULT NULL COMMENT '外出事由',
  `out_time` datetime NOT NULL COMMENT '外出时间',
  `in_time` datetime DEFAULT NULL COMMENT '实际返回时间',
  `people` varchar(50) DEFAULT NULL COMMENT '陪同人姓名',
  `relationship` varchar(20) DEFAULT NULL COMMENT '陪同人关系',
  `plan_time` datetime(6) DEFAULT NULL COMMENT '閻犱讲鈧啿鐏婇弶鈺傛煥濞叉牠寮崼鏇燂紵',
  `tel` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `check_reason` varchar(200) DEFAULT NULL COMMENT '审核备注',
  PRIMARY KEY (`out_id`),
  KEY `customer_id` (`customer_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `outrecord_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
  CONSTRAINT `outrecord_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=49 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储客户外出记录';

-- ----------------------------
-- Records of outrecord
-- ----------------------------
INSERT INTO `outrecord` VALUES ('17', '30', '1', '2025-07-07 15:23:14', '4', '医院复诊', '2025-06-18 20:54:17', null, '赵小六', '儿子', '2025-06-18 18:00:00.000000', '13800138003', '外出时间过长; ');
INSERT INTO `outrecord` VALUES ('19', '3', '2', '2025-07-07 23:57:38', '3', 'Medical Appointment', '2025-06-18 20:54:17', null, 'Brown Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138009', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('20', '4', '2', '2025-07-07 23:57:39', '4', 'Family Visit', '2025-06-18 20:54:17', null, 'Davis Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138010', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('21', '5', '2', '2025-07-07 23:57:40', '5', 'Shopping', '2025-06-18 20:54:17', null, 'Wilson Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138011', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('22', '6', '0', null, '6', 'Sightseeing', '2025-06-18 20:54:17', null, 'Taylor Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138012', 'a大苏打撒旦');
INSERT INTO `outrecord` VALUES ('23', '1', '2', '2025-07-07 23:57:42', '1', '医院复诊', '2025-06-18 20:55:26', null, '赵小六', '儿子', '2025-06-18 18:00:00.000000', '13800138003', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('25', '3', '2', '2025-07-07 23:57:44', '3', 'Medical Appointment', '2025-06-18 20:55:26', '2025-06-19 23:19:54', 'Brown Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138009', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('26', '4', '2', '2025-07-07 23:57:43', '4', 'Family Visit', '2025-06-18 20:55:26', null, 'Davis Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138010', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('27', '5', '2', '2025-07-07 23:57:45', '2', 'Shopping', '2025-06-18 20:55:26', '2025-06-24 12:01:58', 'Wilson Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138011', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('28', '6', '0', '2025-06-18 20:55:26', '6', 'Sightseeing', '2025-06-18 20:55:26', null, 'Taylor Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138012', 'Weather Issues');
INSERT INTO `outrecord` VALUES ('29', '1', '1', '2025-07-07 23:47:04', '1', '医院复诊', '2025-06-18 20:55:46', null, '赵小六', '儿子', '2025-06-18 18:00:00.000000', '13800138003', '计划外出时间与实际外出时间一致，外出原因合理（医院复诊），联系信息完整，具备可信度。');
INSERT INTO `outrecord` VALUES ('30', '2', '1', '2025-07-01 11:59:00', '2', '家属探望', '2025-06-18 20:55:46', '2025-06-24 23:32:05', '钱小七', '女儿', '2025-06-18 18:00:00.000000', '13800138004', 'sc ');
INSERT INTO `outrecord` VALUES ('31', '3', '2', '2025-07-07 15:16:46', '3', 'Medical Appointment', '2025-06-18 20:55:46', null, 'Brown Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138009', '外出时间过长; ');
INSERT INTO `outrecord` VALUES ('32', '4', '1', '2025-07-04 14:32:10', '4', 'Family Visit', '2025-06-18 20:55:46', null, 'Davis Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138010', 'hh');
INSERT INTO `outrecord` VALUES ('33', '5', '1', '2025-07-01 01:11:27', '2', 'Shopping', '2025-06-18 20:55:46', null, 'Wilson Jr.', 'Son', '2025-06-18 18:00:00.000000', '13800138011', '哈哈');
INSERT INTO `outrecord` VALUES ('34', '6', '0', '2025-06-18 20:55:46', '6', 'Sightseeing', '2025-06-18 20:55:46', null, 'Taylor Sr.', 'Daughter', '2025-06-18 18:00:00.000000', '13800138012', 'Weather Issues');
INSERT INTO `outrecord` VALUES ('35', '2', '1', '2025-07-01 01:08:58', '2', '水稻是', '2025-06-24 15:05:19', null, '得到', '0', null, '17633088861', null);
INSERT INTO `outrecord` VALUES ('37', '32', '1', '2025-06-29 14:30:27', '2', '发送发', '2025-06-29 14:17:39', '2025-06-29 15:24:44', '大撒达', '2', null, '17633088961', '嘎嘎');
INSERT INTO `outrecord` VALUES ('41', '34', '1', '2025-06-30 14:02:23', '2', '哈佛i哈桑', '2025-06-30 14:01:51', null, '撒', '0', '2025-06-30 14:01:53.000000', '17633088861', '还是');
INSERT INTO `outrecord` VALUES ('42', '11', '1', '2025-07-04 14:32:08', '2', '大', '2025-07-04 14:15:32', '2025-07-23 00:00:00', '多对多', '1', '2025-07-04 14:15:34.000000', '17633088861', 'hh');
INSERT INTO `outrecord` VALUES ('43', '11', '1', '2025-07-04 14:32:05', '2', '大撒达', '2025-07-04 14:26:53', '2025-07-04 14:32:30', '等等', '0', '2025-07-04 14:26:54.000000', '17633088861', 'hh');
INSERT INTO `outrecord` VALUES ('44', '2', '2', '2025-07-07 23:57:45', null, 'fds', '2015-07-06 18:09:11', null, '', '', '2015-07-06 18:09:13.000000', '', '外出时长为负值，直接判为不允许。');
INSERT INTO `outrecord` VALUES ('45', '2', '2', '2025-07-07 15:05:56', null, 'gds', '2015-07-06 18:16:05', null, 'fds', 'fd', '2015-07-06 18:16:06.000000', '17644765543', 'AI智能审批拒绝');
INSERT INTO `outrecord` VALUES ('46', '11', '1', '2025-07-07 15:19:24', '2', '出门探亲', '2025-07-07 15:18:31', null, '王博妍', '1', '2025-07-08 12:00:00.000000', '17633088861', '家人陪同，外出时间合理，理由正常');
INSERT INTO `outrecord` VALUES ('47', '11', '2', '2025-07-08 00:04:23', '2', '大撒大撒大撒达', '2025-07-07 23:57:10', null, '大撒达', '0', '2025-08-01 00:00:00.000000', '17633088861', '外出理由不清晰且疑似乱码，无法判断外出合理性；虽然陪同人员有值，但内容为无效信息（大撒达）；计划回院时间与外出时间间隔过长（超过20天），未提供合理解释；外出理由不符合正常逻辑。');
INSERT INTO `outrecord` VALUES ('48', '11', '1', '2025-07-08 00:06:26', '2', '我想回去老家探亲，比较遥远，我希望时间可以长一些，所以我请了10天的假，谢谢体谅', '2025-07-08 00:05:49', null, '王博妍', '0', '2025-08-08 00:00:00.000000', '17633088861', '外出时间早于计划回院时间，符合逻辑；外出理由为回老家探亲，并说明了请假时间较长的原因，理由合理且表达清晰；有陪同人员信息，联系电话已预留，所有信息完整且符合外出审批要求。');

-- ----------------------------
-- Table structure for `schedule`
-- ----------------------------
DROP TABLE IF EXISTS `schedule`;
CREATE TABLE `schedule` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `content` varchar(255) NOT NULL,
  `time` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of schedule
-- ----------------------------
INSERT INTO `schedule` VALUES ('1', '2', '客户会议', '2025-06-29 09:00:00');
INSERT INTO `schedule` VALUES ('2', '2', '项目评审', '2025-06-24 14:30:00');
INSERT INTO `schedule` VALUES ('3', '2', '团队建设活动', '2025-06-25 13:00:00');
INSERT INTO `schedule` VALUES ('4', '2', '午餐', '2025-06-26 12:00:00');
INSERT INTO `schedule` VALUES ('5', '2', '新客户拜访', '2025-06-27 15:45:00');
INSERT INTO `schedule` VALUES ('6', '2', '去死', '2025-06-23 00:00:00');
INSERT INTO `schedule` VALUES ('7', '2', '哈哈', '2025-06-23 00:00:00');
INSERT INTO `schedule` VALUES ('8', '2', '哈哈', '2025-06-23 09:00:00');
INSERT INTO `schedule` VALUES ('10', '2', 'sc ', '2025-06-30 09:00:00');
INSERT INTO `schedule` VALUES ('11', '2', '后i和', '2025-06-30 09:00:00');
INSERT INTO `schedule` VALUES ('12', '2', '哈哈哈哈-日常护理-09:00', '2025-07-08 09:00:00');
INSERT INTO `schedule` VALUES ('13', '2', '哈哈哈哈-康复训练-10:00', '2025-07-08 10:00:00');
INSERT INTO `schedule` VALUES ('14', '2', '哈哈哈哈-康复训练-15:00', '2025-07-08 15:00:00');
INSERT INTO `schedule` VALUES ('15', '2', '哈哈哈哈-Specialty Nursing-11:00', '2025-07-08 11:00:00');
INSERT INTO `schedule` VALUES ('16', '2', '哈哈哈哈-Rehabilitation Therapy-14:00', '2025-07-08 14:00:00');

-- ----------------------------
-- Table structure for `user`
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户ID（主键）',
  `account` varchar(50) NOT NULL COMMENT '登录账号（唯一）',
  `password` varchar(100) NOT NULL COMMENT '密码（加密存储）',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `tel` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(50) DEFAULT NULL COMMENT '邮箱',
  `type` tinyint NOT NULL COMMENT '用户类型（0:管理员 1:护工）',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0:禁用 1:启用）',
  `image` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `account` (`account`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='存储管理员和护工信息';

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES ('1', 'admin', '123456', '张三', '13800138000', 'admin@example.com', '0', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('2', 'nurse1', '123456', '李四', '13800138001', 'nurse1@example.com', '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('3', 'nurse2', 'password123', '王五', '13800138002', 'nurse2@example.com', '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('4', 'admin2', '456789', 'John Doe', '13800138006', 'admin2@example.com', '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('5', 'nurse3', 'password123', 'Jane Smith', '13800138007', 'nurse3@example.com', '1', '1', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('6', 'nurse4', 'password123', 'Mike Johnson', '13800138008', 'nurse4@example.com', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('7', '17633088861', '17633088861', '111', '17633088861', '22@qq.com', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
INSERT INTO `user` VALUES ('8', 'nursing2', 'password', '护工2', '17633088861', '2816621504@qq.com', '1', '0', '/upload/899d8b95-3bc7-4cf8-accc-d85ad8c8a037_2e49cc0c5fa86d96dea2bb2e0091487e.jpeg');
