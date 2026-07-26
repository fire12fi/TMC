-- TCM Online Store database initialization script
-- MySQL 8.x recommended. Demo account password is: 123456

CREATE DATABASE IF NOT EXISTS medicine DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE medicine;

DROP TABLE IF EXISTS product_comment;
DROP TABLE IF EXISTS refund;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS collect;
DROP TABLE IF EXISTS consult;
DROP TABLE IF EXISTS medicine_qualification;
DROP TABLE IF EXISTS carousel;
DROP TABLE IF EXISTS chinese_medicine;
DROP TABLE IF EXISTS type;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  name VARCHAR(64),
  phone VARCHAR(32),
  email VARCHAR(128),
  address VARCHAR(255),
  avatar VARCHAR(500),
  sex VARCHAR(16),
  age VARCHAR(16),
  infos TEXT,
  role VARCHAR(32) NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE type (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(64) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE chinese_medicine (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  effect VARCHAR(255),
  content TEXT,
  cover VARCHAR(500),
  price DECIMAL(10,2),
  store INT DEFAULT 0,
  origin VARCHAR(128),
  user_id INT,
  create_date VARCHAR(64),
  type_id INT,
  state VARCHAR(32),
  sales INT DEFAULT 0,
  marketing_content TEXT,
  is_collect INT DEFAULT 0,
  is_prescription INT DEFAULT 0,
  INDEX idx_medicine_type_id (type_id),
  INDEX idx_medicine_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE carousel (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128),
  cover VARCHAR(500),
  goods_id INT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE medicine_qualification (
  id INT PRIMARY KEY AUTO_INCREMENT,
  medicine_id INT,
  qual_type VARCHAR(128),
  qual_code VARCHAR(128),
  issue_org VARCHAR(128),
  valid_start VARCHAR(64),
  valid_end VARCHAR(64),
  qual_file_url VARCHAR(500),
  create_date VARCHAR(64),
  user_id INT,
  INDEX idx_qualification_medicine_id (medicine_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE consult (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT,
  user_name VARCHAR(64),
  content TEXT,
  img VARCHAR(500),
  goods_id INT,
  reply TEXT,
  create_time DATETIME,
  update_time DATETIME,
  INDEX idx_consult_user_id (user_id),
  INDEX idx_consult_goods_id (goods_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE collect (
  id INT PRIMARY KEY AUTO_INCREMENT,
  user_id INT NOT NULL,
  goods_id INT NOT NULL,
  time VARCHAR(64),
  UNIQUE KEY uk_collect_user_goods (user_id, goods_id),
  INDEX idx_collect_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE orders (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128),
  order_no VARCHAR(64) NOT NULL UNIQUE,
  goods_id INT,
  price DECIMAL(10,2),
  nums INT,
  user_name VARCHAR(64),
  user_phone VARCHAR(32),
  user_address VARCHAR(255),
  time VARCHAR(64),
  state VARCHAR(32),
  user_id INT,
  pay_state INT DEFAULT 0,
  express_company VARCHAR(128),
  express_no VARCHAR(128),
  INDEX idx_orders_user_id (user_id),
  INDEX idx_orders_goods_id (goods_id),
  INDEX idx_orders_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE refund (
  id INT PRIMARY KEY AUTO_INCREMENT,
  order_id INT,
  user_id INT,
  goods_id INT,
  order_no VARCHAR(64),
  goods_name VARCHAR(128),
  price DECIMAL(10,2),
  nums INT,
  reason VARCHAR(255),
  detail TEXT,
  status VARCHAR(32),
  reject_reason VARCHAR(255),
  create_time VARCHAR(64),
  audit_time VARCHAR(64),
  auditor_id INT,
  INDEX idx_refund_order_id (order_id),
  INDEX idx_refund_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product_comment (
  id BIGINT PRIMARY KEY,
  order_id BIGINT,
  goods_id BIGINT,
  user_id BIGINT,
  content TEXT,
  score INT,
  create_time DATETIME,
  anonymous INT DEFAULT 0,
  INDEX idx_comment_goods_id (goods_id),
  INDEX idx_comment_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO user (id, username, password, name, phone, email, address, role) VALUES
(1, 'admin001', '$2a$10$8f3GzsLaxNs/rtovJxQ6W.KpxRcBuxiV1aJphMx7BMbjnHK6Y3I9y', 'System Admin', '13800000001', 'admin@example.com', 'Beijing', 'ADMIN'),
(2, 'doctor01', '$2a$10$8f3GzsLaxNs/rtovJxQ6W.KpxRcBuxiV1aJphMx7BMbjnHK6Y3I9y', 'Doctor Li', '13800000002', 'doctor@example.com', 'Shanghai', 'DOCTOR'),
(3, 'user001', '$2a$10$8f3GzsLaxNs/rtovJxQ6W.KpxRcBuxiV1aJphMx7BMbjnHK6Y3I9y', 'Demo User', '13800000003', 'user@example.com', 'Guangzhou', 'USER');

INSERT INTO type (id, name) VALUES
(1, '补益类'),
(2, '清热类'),
(3, '理气类'),
(4, '安神类');

INSERT INTO chinese_medicine (id, name, effect, content, cover, price, store, origin, user_id, create_date, type_id, state, sales, marketing_content, is_collect, is_prescription) VALUES
(1, '黄芪', '补气固表', '黄芪常用于补气、增强体质，适合日常调理场景。', '/files/23c6fb554cfe981b4b8760c30679eec.png', 29.90, 120, '甘肃', 1, '2026-07-18', 1, '上架', 35, '精选黄芪，适合煲汤和日常养生。', 0, 0),
(2, '金银花', '清热解毒', '金银花常用于清热解毒，适合夏季茶饮搭配。', '/files/86fe8c60321a4a467fdae7b689da2a6.png', 19.90, 200, '河南', 1, '2026-07-18', 2, '上架', 62, '清香回甘，适合泡水饮用。', 0, 0),
(3, '陈皮', '理气健脾', '陈皮气味芳香，可用于茶饮和日常食疗。', '/files/c403594660f5030f830c81d2477d37b.png', 15.80, 180, '广东', 1, '2026-07-18', 3, '上架', 48, '新会风味，香气自然。', 0, 0),
(4, '酸枣仁', '养心安神', '酸枣仁常用于安神助眠相关调理。', '/files/0cc1703ca25a7c59f9700a2639d6700.png', 39.90, 90, '河北', 1, '2026-07-18', 4, '上架', 24, '适合关注睡眠质量的用户。', 0, 1);

INSERT INTO carousel (id, name, cover, goods_id) VALUES
(1, '黄芪推荐', '/files/23c6fb554cfe981b4b8760c30679eec.png', 1),
(2, '金银花推荐', '/files/86fe8c60321a4a467fdae7b689da2a6.png', 2);

INSERT INTO medicine_qualification (medicine_id, qual_type, qual_code, issue_org, valid_start, valid_end, qual_file_url, create_date, user_id) VALUES
(1, '药材质检报告', 'QUAL-2026-0001', 'Demo Testing Center', '2026-01-01', '2027-01-01', '', '2026-07-18', 1);

INSERT INTO consult (user_id, user_name, content, goods_id, reply, create_time, update_time) VALUES
(3, 'Demo User', '请问黄芪适合日常泡水吗？', 1, '建议根据个人体质适量使用，如有不适请咨询医生。', NOW(), NOW());

INSERT INTO collect (user_id, goods_id, time) VALUES
(3, 1, '2026-07-18 10:00:00');

INSERT INTO orders (name, order_no, goods_id, price, nums, user_name, user_phone, user_address, time, state, user_id, pay_state) VALUES
('黄芪', '202607180001', 1, 29.90, 1, 'Demo User', '13800000003', 'Guangzhou', '2026-07-18 10:10:00', '待发货', 3, 1);

INSERT INTO product_comment (id, order_id, goods_id, user_id, content, score, create_time, anonymous) VALUES
(1000000000000000001, 1, 1, 3, '商品包装完整，页面展示清楚。', 5, NOW(), 0);
