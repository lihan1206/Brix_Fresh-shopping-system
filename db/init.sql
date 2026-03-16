-- 生鲜购物系统数据库初始化脚本
-- 强制使用 utf8mb4 编码
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

CREATE DATABASE IF NOT EXISTS fresh_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fresh_mall;

-- =====================
-- 用户表
-- =====================
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT 'MD5+盐值加密密码',
  `salt` varchar(32) NOT NULL COMMENT '盐值',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系方式',
  `email` varchar(100) DEFAULT NULL,
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
  `login_fail_count` int NOT NULL DEFAULT 0 COMMENT '当日登录失败次数',
  `last_fail_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =====================
-- 商家表
-- =====================
CREATE TABLE IF NOT EXISTS `merchant` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `salt` varchar(32) NOT NULL,
  `shop_name` varchar(100) NOT NULL COMMENT '店铺名称',
  `shop_desc` varchar(500) DEFAULT NULL COMMENT '店铺简介',
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `avatar` varchar(255) DEFAULT NULL,
  `license` varchar(255) DEFAULT NULL COMMENT '营业执照',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1正常 0冻结 2待审核',
  `login_fail_count` int NOT NULL DEFAULT 0,
  `last_fail_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- =====================
-- 管理员表
-- =====================
CREATE TABLE IF NOT EXISTS `admin` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `salt` varchar(32) NOT NULL,
  `nickname` varchar(50) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `avatar` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- =====================
-- 商品分类表
-- =====================
CREATE TABLE IF NOT EXISTS `category` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `icon` varchar(255) DEFAULT NULL COMMENT '分类图标',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- =====================
-- 商品表
-- =====================
CREATE TABLE IF NOT EXISTS `product` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL COMMENT '所属商家',
  `category_id` bigint NOT NULL COMMENT '分类',
  `name` varchar(100) NOT NULL COMMENT '商品名称',
  `description` text DEFAULT NULL COMMENT '商品描述',
  `image` varchar(255) DEFAULT NULL COMMENT '主图',
  `price` decimal(10,2) NOT NULL COMMENT '价格',
  `stock` int NOT NULL DEFAULT 0 COMMENT '库存',
  `origin` varchar(100) DEFAULT NULL COMMENT '产地',
  `shelf_life` int DEFAULT NULL COMMENT '保质期(天)',
  `freshness` tinyint DEFAULT 1 COMMENT '1新鲜 2次新鲜',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1上架 0下架 2待审核',
  `sales` int NOT NULL DEFAULT 0 COMMENT '销量',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_merchant` (`merchant_id`),
  KEY `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- =====================
-- 收货地址表
-- =====================
CREATE TABLE IF NOT EXISTS `address` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `receiver` varchar(50) NOT NULL COMMENT '收货人',
  `phone` varchar(20) NOT NULL,
  `province` varchar(50) NOT NULL,
  `city` varchar(50) NOT NULL,
  `district` varchar(50) NOT NULL,
  `detail` varchar(200) NOT NULL COMMENT '详细地址',
  `is_default` tinyint NOT NULL DEFAULT 0 COMMENT '1默认',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- =====================
-- 购物车表
-- =====================
CREATE TABLE IF NOT EXISTS `cart` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `quantity` int NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- =====================
-- 订单表
-- =====================
CREATE TABLE IF NOT EXISTS `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(32) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL,
  `merchant_id` bigint NOT NULL,
  `address_id` bigint NOT NULL,
  `total_amount` decimal(10,2) NOT NULL,
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '0待付款 1待发货 2已发货 3已收货 4已取消',
  `remark` varchar(500) DEFAULT NULL,
  `pay_time` datetime DEFAULT NULL,
  `ship_time` datetime DEFAULT NULL,
  `receive_time` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user` (`user_id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- =====================
-- 订单明细表
-- =====================
CREATE TABLE IF NOT EXISTS `order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(100) NOT NULL,
  `product_image` varchar(255) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `quantity` int NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- =====================
-- 仓库表
-- =====================
CREATE TABLE IF NOT EXISTS `warehouse` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  `product_name` varchar(100) NOT NULL,
  `spec` varchar(100) DEFAULT NULL COMMENT '规格',
  `quantity` int NOT NULL DEFAULT 0 COMMENT '当前库存数量',
  `shelf_life` int DEFAULT NULL COMMENT '保质期(天)',
  `in_date` date NOT NULL COMMENT '入库日期',
  `remark` varchar(255) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库表';

-- =====================
-- 出库记录表
-- =====================
CREATE TABLE IF NOT EXISTS `outbound` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `product_name` varchar(100) NOT NULL,
  `quantity` int NOT NULL COMMENT '出库数量',
  `reason` varchar(255) DEFAULT NULL COMMENT '出库原因',
  `out_date` date NOT NULL COMMENT '出库日期',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_merchant` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='出库记录表';

-- =====================
-- 广告表
-- =====================
CREATE TABLE IF NOT EXISTS `advertisement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL COMMENT '广告标题',
  `image` varchar(255) DEFAULT NULL COMMENT '广告图片',
  `link` varchar(255) DEFAULT NULL COMMENT '跳转链接',
  `content` varchar(500) DEFAULT NULL,
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '1商家广告 2平台广告',
  `merchant_id` bigint DEFAULT NULL COMMENT '商家ID(商家广告时有值)',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
  `expire_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='广告表';

-- =====================
-- 公告表
-- =====================
CREATE TABLE IF NOT EXISTS `announcement` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL,
  `content` text NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1发布 0草稿',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='公告表';

-- =====================
-- 轮播图表
-- =====================
CREATE TABLE IF NOT EXISTS `banner` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) DEFAULT NULL,
  `image` varchar(255) NOT NULL,
  `link` varchar(255) DEFAULT NULL,
  `sort` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1显示 0隐藏',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- =====================
-- 客服会话表
-- =====================
CREATE TABLE IF NOT EXISTS `cs_session` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '发起用户',
  `target_type` tinyint NOT NULL COMMENT '1商家 2管理员',
  `target_id` bigint NOT NULL COMMENT '目标商家或管理员ID',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1进行中 0已关闭',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服会话表';

-- =====================
-- 客服消息表
-- =====================
CREATE TABLE IF NOT EXISTS `cs_message` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `sender_type` tinyint NOT NULL COMMENT '1用户 2商家 3管理员',
  `sender_id` bigint NOT NULL,
  `content` text NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服消息表';

-- =====================
-- 商品评论表
-- =====================
CREATE TABLE IF NOT EXISTS `product_review` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `order_id` bigint NOT NULL,
  `rating` tinyint NOT NULL DEFAULT 5 COMMENT '1-5分',
  `content` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评论表';

-- =====================
-- Seed 数据 (强制 UTF-8)
-- =====================

-- 管理员
INSERT INTO `admin` (`username`, `password`, `salt`, `nickname`, `phone`, `email`) VALUES
('admin', 'eef811a8b4021d7a4c143ab98e81f5ae', 'adminsalt', '超级管理员', '13800000000', 'admin@freshmall.com');

-- 商家
INSERT INTO `merchant` (`username`, `password`, `salt`, `shop_name`, `shop_desc`, `phone`, `email`, `avatar`, `license`, `status`) VALUES
('merchant1', '2c9aefaf9ef604e427d50d6871d53851', 'merchantsalt1', '绿色农场旗舰店', '专注新鲜蔬菜直供，基地直达餐桌', '13811111111', 'merchant1@test.com', '/api/static/avatars/m1.jpg', '/api/static/licenses/lic1.jpg', 1),
('merchant2', 'b3f320eb28281f42df7877773d3aee63', 'merchantsalt2', '海鲜世界', '深海新鲜海鲜，每日直送', '13822222222', 'merchant2@test.com', '/api/static/avatars/m2.jpg', '/api/static/licenses/lic2.jpg', 1),
('merchant3', 'a6d5561560c4c10365664a1420d8b9d3', 'merchantsalt3', '果园精品', '精选时令水果，现摘现发', '13833333333', 'merchant3@test.com', '/api/static/avatars/m3.jpg', '/api/static/licenses/lic3.jpg', 1);

-- 用户
INSERT INTO `user` (`username`, `password`, `salt`, `nickname`, `phone`, `email`, `status`) VALUES
('user1', '334b179c345d32dfb57a67ba60801ddc', 'usersalt1', '张小明', '13900000001', 'user1@test.com', 1),
('user2', '5b204008d6c1f9f07bec8c4c1219b073', 'usersalt2', '李小红', '13900000002', 'user2@test.com', 1),
('testuser', '745908038f66a07816b19c69d0d3b978', 'testsalt', '测试用户', '13900000003', 'test@test.com', 1);

-- 商品分类
INSERT INTO `category` (`name`, `icon`, `sort`) VALUES
('蔬菜', '🥦', 1),
('水果', '🍎', 2),
('肉类', '🥩', 3),
('海鲜', '🦞', 4),
('蛋奶', '🥚', 5),
('粮油', '🌾', 6);

-- 商品
INSERT INTO `product` (`merchant_id`, `category_id`, `name`, `description`, `image`, `price`, `stock`, `origin`, `shelf_life`, `freshness`, `status`, `sales`) VALUES
(1, 1, '有机西红柿', '农场直供有机西红柿，酸甜可口', '/api/static/products/tomato.jpg', 8.80, 500, '山东寿光', 7, 1, 1, 326),
(1, 1, '新鲜菠菜', '当季新鲜菠菜，嫩绿多汁', '/api/static/products/spinach.jpg', 5.50, 300, '河北保定', 5, 1, 1, 218),
(3, 2, '红富士苹果', '山东烟台红富士，皮薄肉脆', '/api/static/products/apple.jpg', 12.80, 300, '山东烟台', 30, 1, 1, 789),
(3, 2, '赣南脐橙', '正宗赣南脐橙，皮薄汁多', '/api/static/products/orange.jpg', 18.80, 200, '江西赣州', 20, 1, 1, 432),
(1, 3, '黑猪五花肉', '农场散养黑猪，纹路清晰', '/api/static/products/pork.jpg', 65.00, 120, '湖南湘西', 3, 1, 1, 189),
(2, 4, '活体大闸蟹', '阳澄湖大闸蟹，鲜活到家', '/api/static/products/crab.jpg', 168.00, 50, '江苏苏州', 2, 1, 1, 67);

-- 收货地址
INSERT INTO `address` (`user_id`, `receiver`, `phone`, `province`, `city`, `district`, `detail`, `is_default`) VALUES
(1, '张小明', '13900000001', '北京市', '北京市', '朝阳区', '建国路88号现代城A座1201', 1),
(2, '李小红', '13900000002', '广东省', '广州市', '天河区', '天河路385号太古汇T1栋2201', 1);

-- 公告
INSERT INTO `announcement` (`title`, `content`, `status`) VALUES
('平台正式上线公告', '尊敬的用户，生鲜优选平台正式上线！', 1),
('平台安全升级通知', '为保障您的账户安全，平台已完成安全系统升级。', 1);

-- 轮播图
INSERT INTO `banner` (`title`, `image`, `link`, `sort`, `status`) VALUES
('新鲜蔬菜直供', '/api/static/banners/banner1.jpg', '/products?category=1', 1, 1),
('精品水果季', '/api/static/banners/banner2.jpg', '/products?category=2', 2, 1),
('海鲜直达餐桌', '/api/static/banners/banner3.jpg', '/products?category=4', 3, 1);

-- 广告
INSERT INTO `advertisement` (`title`, `image`, `content`, `type`, `merchant_id`, `status`) VALUES
('绿色农场 新品蔬菜上市', '/api/static/ads/ad1.jpg', '基地直供，新鲜无添加，限时买二送一', 1, 1, 1),
('利群海鲜 虾类全场特惠', '/api/static/ads/ad2.jpg', '限量供应，手快有手慢无', 1, 2, 1),
('生鲜优选 平台超级活动', '/api/static/ads/ad3.jpg', '全平台百款生鲜商品五折起，满199减50', 2, NULL, 1);
