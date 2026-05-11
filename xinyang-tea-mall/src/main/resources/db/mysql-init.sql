-- 信阳毛尖商城 MySQL 初始化脚本
-- 使用方式：
-- 1. 使用 MySQL 8.x 执行本脚本。
-- 2. 后端启动时设置 DB_URL、DB_USERNAME、DB_PASSWORD，或使用 application.yml 中的默认 DB_URL。
-- 3. 默认管理员账号：admin，密码：admin123。
-- 4. 默认普通用户账号：user，密码：user123。

CREATE DATABASE IF NOT EXISTS xinyang_tea_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE xinyang_tea_db;

-- 为了方便重复初始化，先按外键依赖顺序删除旧表。
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS users;

-- 用户表：password 保存 BCrypt 哈希，不能保存明文密码。
CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(255) NOT NULL COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT 'BCrypt密码哈希',
  phone VARCHAR(255) NULL COMMENT '联系电话',
  address VARCHAR(255) NULL COMMENT '收货地址',
  is_member TINYINT(1) NULL DEFAULT 1 COMMENT '是否会员',
  role VARCHAR(255) NOT NULL DEFAULT 'USER' COMMENT '用户角色：USER普通用户，ADMIN管理员',
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 商品表：库存由后端下单事务扣减。
CREATE TABLE product (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  name VARCHAR(255) NULL COMMENT '商品名称',
  price DECIMAL(38, 2) NULL COMMENT '商品价格',
  stock INT NULL COMMENT '商品库存',
  image VARCHAR(255) NULL COMMENT '商品图片路径',
  description VARCHAR(255) NULL COMMENT '商品描述',
  grade VARCHAR(255) NULL COMMENT '茶叶等级',
  season VARCHAR(255) NULL COMMENT '采摘季节',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 订单表：金额由后端根据商品库价格重新计算。
CREATE TABLE orders (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  user_id BIGINT NULL COMMENT '下单用户ID',
  total_amount DECIMAL(38, 2) NULL COMMENT '订单实付金额',
  status VARCHAR(255) NULL COMMENT '订单状态',
  member_order TINYINT(1) NULL COMMENT '下单时是否会员订单',
  recipient VARCHAR(255) NULL COMMENT '收货人',
  phone VARCHAR(255) NULL COMMENT '收货电话',
  address VARCHAR(255) NULL COMMENT '收货地址',
  created_at DATETIME(6) NULL COMMENT '下单时间',
  PRIMARY KEY (id),
  KEY idx_orders_user_id (user_id),
  CONSTRAINT fk_orders_user_id FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 订单明细表：保存下单时的商品快照，避免商品后续改价影响历史订单。
CREATE TABLE order_items (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单明细ID',
  product_id BIGINT NULL COMMENT '商品ID',
  product_name VARCHAR(255) NULL COMMENT '下单时商品名称',
  quantity INT NULL COMMENT '购买数量',
  unit_price DECIMAL(38, 2) NULL COMMENT '下单时商品单价',
  subtotal DECIMAL(38, 2) NULL COMMENT '明细小计',
  image VARCHAR(255) NULL COMMENT '下单时商品图片',
  order_id BIGINT NULL COMMENT '所属订单ID',
  PRIMARY KEY (id),
  KEY idx_order_items_order_id (order_id),
  KEY idx_order_items_product_id (product_id),
  CONSTRAINT fk_order_items_order_id FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product_id FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- 初始化账号：密码均为 BCrypt 哈希。
INSERT INTO users (id, username, password, phone, address, is_member, role) VALUES
(1, 'admin', '$2a$10$T85EnKbcvjvbHfdSFg2JYO0VlUKh99tjaPRpx155RtsXcq3Qj9vge', '13800000000', '河南省信阳市商城后台', 1, 'ADMIN'),
(2, 'user', '$2a$10$yb3mH9ST2AsbVyGPEfFRl.9K2N.u0aewFv4K/CBnl45Q4s77C9JrW', '13800138000', '河南省信阳市浉河区浉河港镇', 1, 'USER');

-- 初始化商品：图片路径对应后端 uploads 目录中的样例图片。
INSERT INTO product (id, name, price, stock, image, description, grade, season) VALUES
(1, '明前特级信阳毛尖', 880.00, 50, '/images/1e85c4d0-d298-4605-8544-7924f0b8cef1.jpg', '清明节前采摘，芽头肥壮，香气高长，口感鲜爽回甘。', '特级', '明前'),
(2, '雨前一级信阳毛尖', 380.00, 100, '/images/560f6815-81a0-4790-8ba9-b0e6e5497708.jpg', '谷雨前采摘，一芽一叶，耐泡度高，性价比高。', '一级', '雨前'),
(3, '高山珍品信阳毛尖', 1280.00, 30, '/images/65e12728-a2ea-4013-8795-d510c19a66b1.jpg', '高山云雾茶区出品，条索紧细，汤色嫩绿明亮。', '珍品', '明前'),
(4, '经典二级信阳毛尖', 180.00, 200, '/images/880510d3-45da-463d-85d1-3e3c84e322b3.jpg', '传统工艺制作，口感醇厚，适合日常办公饮用。', '二级', '春尾'),
(5, '信阳毛尖礼盒尊享装', 1580.00, 20, '/images/99abcbb1-e50d-4b8d-9aca-706fe9b366a4.jpg', '精选明前嫩芽，礼盒包装，适合节日送礼。', '珍品', '明前'),
(6, '雨前浓香家庭装', 298.00, 120, '/images/b57ced2a-15af-4c56-b480-0ab6fa4cb76d.jpg', '雨前茶拼配家庭装，滋味浓厚，耐泡实惠。', '一级', '雨前');

-- 校准自增值，避免后续新增数据与初始化ID冲突。
ALTER TABLE users AUTO_INCREMENT = 100;
ALTER TABLE product AUTO_INCREMENT = 100;
ALTER TABLE orders AUTO_INCREMENT = 100;
ALTER TABLE order_items AUTO_INCREMENT = 100;
