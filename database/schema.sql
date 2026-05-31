-- ============================================================
-- 汽车改色膜小程序 数据库脚本
-- Database: car_film_db
-- ============================================================

-- MySQL 5.7 兼容
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ALLOW_INVALID_DATES';

CREATE DATABASE IF NOT EXISTS car_film_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE car_film_db;

-- ============================================================
-- 1. 微信用户表
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  openid        VARCHAR(128)    NOT NULL UNIQUE COMMENT '微信openid',
  session_key   VARCHAR(128)    DEFAULT NULL COMMENT '微信session_key(加密存储)',
  nickname      VARCHAR(64)     DEFAULT '' COMMENT '用户昵称',
  avatar_url    VARCHAR(512)    DEFAULT '' COMMENT '头像URL',
  phone         VARCHAR(20)     DEFAULT '' COMMENT '手机号',
  is_admin      TINYINT(1)      DEFAULT 0 COMMENT '是否管理员 0否1是',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_openid (openid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信用户表';

-- ============================================================
-- 2. 颜色分类表
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(32)     NOT NULL COMMENT '分类名称(哑光/亮光/金属/渐变/电镀/碳纤维/透明保护)',
  icon          VARCHAR(256)    DEFAULT '' COMMENT '分类图标URL',
  sort_order    INT             DEFAULT 0 COMMENT '排序权重',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='颜色分类表';

-- ============================================================
-- 3. 改色膜产品表
-- ============================================================
CREATE TABLE IF NOT EXISTS films (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  category_id   INT UNSIGNED    NOT NULL COMMENT '所属分类ID',
  name          VARCHAR(128)    NOT NULL COMMENT '颜色名称',
  brand         VARCHAR(64)     DEFAULT '' COMMENT '品牌',
  color_hex     VARCHAR(8)      DEFAULT '' COMMENT '十六进制颜色值(预览用)',
  image_url     VARCHAR(512)    DEFAULT '' COMMENT '色卡主图',
  detail_images TEXT            COMMENT '详情图JSON数组',
  swatch_url    VARCHAR(512)    DEFAULT '' COMMENT '色卡缩略图',
  description   TEXT            COMMENT '产品描述',
  texture       VARCHAR(32)     DEFAULT '' COMMENT '质感: matte/glossy/metallic/gradient/chrome/carbon',
  price         DECIMAL(10,2)   NOT NULL DEFAULT 0.00 COMMENT '零售价(元/米)',
  stock         INT             DEFAULT 0 COMMENT '库存(米)',
  unit          VARCHAR(16)     DEFAULT NULL COMMENT '计价单位',
  is_hot        TINYINT(1)      DEFAULT 0 COMMENT '是否热门',
  is_new        TINYINT(1)      DEFAULT 0 COMMENT '是否新品',
  status        TINYINT(1)      DEFAULT 1 COMMENT '0下架 1在售',
  sort_order    INT             DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_category (category_id),
  INDEX idx_status (status),
  INDEX idx_texture (texture),
  INDEX idx_brand (brand),
  INDEX idx_hot (is_hot),
  CONSTRAINT fk_films_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='改色膜产品表';

-- ============================================================
-- 4. 车型库表
-- ============================================================
CREATE TABLE IF NOT EXISTS car_models (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  brand         VARCHAR(32)     NOT NULL COMMENT '品牌',
  series        VARCHAR(64)     NOT NULL COMMENT '车系',
  model_name    VARCHAR(128)    NOT NULL COMMENT '完整型号',
  body_type     VARCHAR(16)     DEFAULT '' COMMENT '车身类型: sedan/suv/mpv/coupe/hatchback',
  outline_image VARCHAR(512)    DEFAULT '' COMMENT '车型轮廓图(用于换色预览)',
  sort_order    INT             DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_brand (brand)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车型库表';

-- ============================================================
-- 5. 门店表
-- ============================================================
CREATE TABLE IF NOT EXISTS stores (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(128)    NOT NULL COMMENT '门店名称',
  address       VARCHAR(256)    NOT NULL COMMENT '详细地址',
  phone         VARCHAR(32)     DEFAULT '' COMMENT '联系电话',
  business_hours VARCHAR(128)   DEFAULT '' COMMENT '营业时间',
  latitude      DECIMAL(10,7)   NOT NULL COMMENT '纬度',
  longitude     DECIMAL(10,7)   NOT NULL COMMENT '经度',
  cover_image   VARCHAR(512)    DEFAULT '' COMMENT '门店封面图',
  images        TEXT            COMMENT '门店图片JSON数组',
  description   TEXT            COMMENT '门店介绍',
  city          VARCHAR(32)     DEFAULT '' COMMENT '城市',
  district      VARCHAR(32)     DEFAULT '' COMMENT '区域',
  status        TINYINT(1)      DEFAULT 1 COMMENT '0休息 1营业',
  sort_order    INT             DEFAULT 0,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_city (city),
  INDEX idx_location (latitude, longitude)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- ============================================================
-- 6. 案例表
-- ============================================================
CREATE TABLE IF NOT EXISTS cases (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  title         VARCHAR(256)    NOT NULL COMMENT '案例标题',
  car_brand     VARCHAR(32)     DEFAULT '' COMMENT '车辆品牌',
  car_model     VARCHAR(128)    DEFAULT '' COMMENT '车型',
  film_id       INT UNSIGNED    DEFAULT NULL COMMENT '使用的改色膜ID',
  store_id      INT UNSIGNED    DEFAULT NULL COMMENT '施工门店ID',
  before_images TEXT            COMMENT '施工前照片JSON数组',
  after_images  TEXT            NOT NULL COMMENT '施工后照片JSON数组',
  cover_image   VARCHAR(512)    DEFAULT '' COMMENT '封面图',
  description   TEXT            COMMENT '案例描述',
  cost          DECIMAL(10,2)   DEFAULT NULL COMMENT '花费',
  duration_days INT             DEFAULT NULL COMMENT '施工天数',
  tags          VARCHAR(256)    DEFAULT '' COMMENT '标签',
  is_featured   TINYINT(1)      DEFAULT 0 COMMENT '是否精选',
  view_count    INT             DEFAULT 0 COMMENT '浏览量',
  status        TINYINT(1)      DEFAULT 1 COMMENT '0隐藏 1显示',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_film (film_id),
  INDEX idx_store (store_id),
  INDEX idx_featured (is_featured),
  INDEX idx_brand (car_brand),
  CONSTRAINT fk_cases_film FOREIGN KEY (film_id) REFERENCES films(id) ON DELETE SET NULL,
  CONSTRAINT fk_cases_store FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='案例表';

-- ============================================================
-- 7. 订单表
-- ============================================================
CREATE TABLE IF NOT EXISTS orders (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  order_no      VARCHAR(32)     NOT NULL UNIQUE COMMENT '订单编号',
  user_id       INT UNSIGNED    NOT NULL COMMENT '用户ID',
  store_id      INT UNSIGNED    DEFAULT NULL COMMENT '施工门店ID',
  car_brand     VARCHAR(32)     DEFAULT '' COMMENT '车辆品牌',
  car_model     VARCHAR(128)    DEFAULT '' COMMENT '车型',
  car_plate     VARCHAR(16)     DEFAULT '' COMMENT '车牌号',
  car_year      VARCHAR(8)      DEFAULT '' COMMENT '车辆年份',
  contact_name  VARCHAR(32)     NOT NULL COMMENT '联系人',
  contact_phone VARCHAR(20)     NOT NULL COMMENT '联系电话',
  total_amount  DECIMAL(10,2)   NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
  paid_amount   DECIMAL(10,2)   DEFAULT 0.00 COMMENT '已付金额',
  status        VARCHAR(16)     NOT NULL DEFAULT 'pending' COMMENT 'pending/confirmed/processing/completed/cancelled',
  remark        TEXT            COMMENT '备注',
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (user_id),
  INDEX idx_order_no (order_no),
  INDEX idx_store (store_id),
  INDEX idx_status (status),
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT fk_orders_store FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 8. 订单明细表
-- ============================================================
CREATE TABLE IF NOT EXISTS order_items (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  order_id      INT UNSIGNED    NOT NULL COMMENT '订单ID',
  film_id       INT UNSIGNED    NOT NULL COMMENT '改色膜ID',
  quantity      DECIMAL(8,2)    NOT NULL DEFAULT 1.00 COMMENT '数量(米)',
  unit_price    DECIMAL(10,2)   NOT NULL COMMENT '单价',
  subtotal      DECIMAL(10,2)   NOT NULL COMMENT '小计',
  CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_items_film FOREIGN KEY (film_id) REFERENCES films(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ============================================================
-- 9. 预约表
-- ============================================================
CREATE TABLE IF NOT EXISTS appointments (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  user_id       INT UNSIGNED    NOT NULL,
  store_id      INT UNSIGNED    NOT NULL,
  film_id       INT UNSIGNED    DEFAULT NULL COMMENT '意向改色膜ID',
  car_brand     VARCHAR(32)     DEFAULT '',
  car_model     VARCHAR(128)    DEFAULT '',
  car_plate     VARCHAR(16)     DEFAULT '',
  contact_name  VARCHAR(32)     NOT NULL,
  contact_phone VARCHAR(20)     NOT NULL,
  appoint_date  DATE            NOT NULL COMMENT '预约日期',
  appoint_time  VARCHAR(16)     DEFAULT '' COMMENT '预约时间段',
  status        VARCHAR(16)     NOT NULL DEFAULT 'pending' COMMENT 'pending/confirmed/completed/cancelled',
  remark        TEXT,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user (user_id),
  INDEX idx_store_date (store_id, appoint_date),
  INDEX idx_status (status),
  CONSTRAINT fk_appts_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT fk_appts_store FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE RESTRICT,
  CONSTRAINT fk_appts_film FOREIGN KEY (film_id) REFERENCES films(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ============================================================
-- 10. 首页轮播图表
-- ============================================================
CREATE TABLE IF NOT EXISTS banners (
  id            INT UNSIGNED    AUTO_INCREMENT PRIMARY KEY,
  image_url     VARCHAR(512)    NOT NULL,
  link_type     VARCHAR(16)     DEFAULT '' COMMENT '跳转类型: film/case/store/none',
  link_id       INT UNSIGNED    DEFAULT NULL COMMENT '跳转目标ID',
  title         VARCHAR(128)    DEFAULT '',
  sort_order    INT             DEFAULT 0,
  status        TINYINT(1)      DEFAULT 1,
  created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='首页轮播图表';

-- ============================================================
-- 种子数据: 颜色分类
-- ============================================================
INSERT INTO categories (name, icon, sort_order) VALUES
('哑光系列', '/static/icons/matte.png', 1),
('亮光系列', '/static/icons/glossy.png', 2),
('金属系列', '/static/icons/metallic.png', 3),
('渐变色', '/static/icons/gradient.png', 4),
('电镀系列', '/static/icons/chrome.png', 5),
('碳纤维', '/static/icons/carbon.png', 6),
('透明保护', '/static/icons/ppf.png', 7);

-- ============================================================
-- 种子数据: 改色膜产品 (20款)
-- ============================================================
INSERT INTO films (category_id, name, brand, color_hex, texture, price, stock, is_hot, is_new, description) VALUES
-- 哑光系列
(1, '哑光黑', '3M', '#1a1a1a', 'matte', 180.00, 100, 1, 0, '低调奢华的哑光质感，不易留指纹'),
(1, '哑光军绿', 'Avery', '#4a5d3e', 'matte', 220.00, 80, 0, 1, '硬派越野风格首选'),
(1, '哑光灰', 'Hexis', '#808080', 'matte', 200.00, 90, 1, 0, '经典百搭哑光灰色'),
-- 亮光系列
(2, '亮光白', '3M', '#ffffff', 'glossy', 150.00, 120, 1, 0, '纯净亮白，经典之选'),
(2, '亮光黑', 'Avery', '#000000', 'glossy', 160.00, 100, 1, 0, '高光亮黑，镜面效果'),
(2, '亮光红', 'Hexis', '#cc0000', 'glossy', 190.00, 70, 0, 1, '激情亮红，回头率爆表'),
-- 金属系列
(3, '电光金属钛灰', '3M', '#808080', 'metallic', 280.00, 60, 1, 0, '电光金属质感，商务运动兼备'),
(3, '金属银', 'Avery', '#c0c0c0', 'metallic', 260.00, 50, 1, 0, '金属银光泽，科技感十足'),
(3, '金属蓝', 'Hexis', '#1e3a8a', 'metallic', 290.00, 40, 0, 0, '深邃金属蓝，低调不失个性'),
(3, '金属玫瑰金', '3M', '#b76e79', 'metallic', 320.00, 30, 0, 1, '玫瑰金金属质感，时尚新宠'),
-- 渐变色
(4, '蓝紫渐变', 'Avery', '#4a0e6b', 'gradient', 380.00, 30, 1, 0, '梦幻蓝紫渐变，阳光下变幻'),
(4, '绿金渐变', 'Hexis', '#2d6a1e', 'gradient', 400.00, 20, 0, 1, '奢华绿金渐变，独一无二'),
-- 电镀系列
(5, '电镀银', '3M', '#e0e0e0', 'chrome', 450.00, 25, 1, 0, '镜面电镀银，极致耀眼'),
(5, '电镀金', 'Avery', '#ffd700', 'chrome', 500.00, 15, 0, 0, '电镀金色，尊贵奢华'),
-- 碳纤维
(6, '碳纤维黑', '3M', '#1a1a1a', 'carbon', 350.00, 40, 1, 0, '碳纤维纹理，性能既视感'),
(6, '碳纤维灰', 'Hexis', '#4a4a4a', 'carbon', 360.00, 35, 0, 0, '灰色碳纤维，低调有质感'),
-- 透明保护
(7, '隐形车衣(亮)', 'XPEL', '#00ffff', 'glossy', 680.00, 50, 1, 0, 'TPU材质，自动修复划痕，高亮透明'),
(7, '隐形车衣(哑)', 'XPEL', '#00ffff', 'matte', 720.00, 40, 0, 1, '哑光隐形车衣，保护同时呈现哑光质感'),
-- 更多配色
(1, '哑光深蓝', 'CYS', '#1e2a4a', 'matte', 210.00, 55, 0, 0, '深蓝哑光，沉稳大气'),
(3, '金属钨钢灰', 'CYS', '#3a3a3a', 'metallic', 300.00, 45, 1, 0, '钨钢质感，硬朗风格');

-- ============================================================
-- 种子数据: 车型库
-- ============================================================
INSERT INTO car_models (brand, series, model_name, body_type) VALUES
('宝马', '3系', '325Li M运动', 'sedan'),
('宝马', '5系', '530Li 尊享', 'sedan'),
('宝马', 'X3', 'xDrive30i', 'suv'),
('奔驰', 'C级', 'C 260 L', 'sedan'),
('奔驰', 'E级', 'E 300 L', 'sedan'),
('奔驰', 'GLC', 'GLC 300 L', 'suv'),
('奥迪', 'A4L', '45 TFSI', 'sedan'),
('奥迪', 'A6L', '55 TFSI', 'sedan'),
('奥迪', 'Q5L', '45 TFSI', 'suv'),
('特斯拉', 'Model 3', '后轮驱动版', 'sedan'),
('特斯拉', 'Model Y', '长续航版', 'suv'),
('保时捷', '911', 'Carrera', 'coupe'),
('保时捷', 'Panamera', '行政加长版', 'sedan'),
('丰田', '凯美瑞', '2.5G 豪华版', 'sedan'),
('本田', '思域', '240TURBO', 'hatchback'),
('比亚迪', '汉', 'EV 创世版', 'sedan');

-- ============================================================
-- 种子数据: 门店
-- ============================================================
INSERT INTO stores (name, address, phone, business_hours, latitude, longitude, city, district, description) VALUES
('朝阳旗舰店', '北京市朝阳区建国路88号', '010-88886666', '09:00-18:00', 39.9087, 116.4717, '北京', '朝阳区', '品牌旗舰店，拥有10年改色经验，1000+案例'),
('海淀体验店', '北京市海淀区中关村大街15号', '010-66668888', '09:00-18:30', 39.9842, 116.3074, '北京', '海淀区', '科技园核心区，主打高端改色膜'),
('浦东旗舰店', '上海市浦东新区陆家嘴环路100号', '021-58889999', '09:00-19:00', 31.2357, 121.5063, '上海', '浦东新区', '上海旗舰店，进口膜专营'),
('天河体验店', '广州市天河区天河路385号', '020-38886666', '09:30-18:30', 23.1291, 113.3264, '广州', '天河区', '华南区最大改色体验中心'),
('南山科技店', '深圳市南山区科技园南路16号', '0755-86668888', '09:00-18:00', 22.5431, 113.9492, '深圳', '南山区', '专注新能源车改色贴膜');

-- ============================================================
-- 种子数据: 案例
-- ============================================================
INSERT INTO cases (title, car_brand, car_model, film_id, store_id, cover_image, description, cost, duration_days, tags, is_featured) VALUES
('宝马3系 电光金属钛灰', '宝马', '325Li', 7, 1, '/static/cases/case1_cover.jpg', '车主追求商务运动风，选择电光金属钛灰，整车质感大幅提升', 8800.00, 2, '宝马,金属,商务', 1),
('奔驰C级 哑光军绿', '奔驰', 'C 260 L', 2, 2, '/static/cases/case2_cover.jpg', '女车主也爱硬派风，哑光军绿让C级焕发越野气质', 9600.00, 3, '奔驰,哑光,个性', 1),
('特斯拉Model 3 电镀银', '特斯拉', 'Model 3', 13, 5, '/static/cases/case3_cover.jpg', '电镀银配Model 3，未来科技感爆棚', 12000.00, 2, '特斯拉,电镀,科技', 1),
('奥迪A4L 金属玫瑰金', '奥迪', 'A4L', 10, 3, '/static/cases/case4_cover.jpg', '金属玫瑰金配上A4L的优雅线条，时尚与经典的碰撞', 10500.00, 3, '奥迪,金属,时尚', 0),
('保时捷911 碳纤维黑', '保时捷', '911 Carrera', 15, 3, '/static/cases/case5_cover.jpg', '碳纤维纹理加持911，性能猛兽既视感', 15000.00, 4, '保时捷,碳纤维,性能', 1);

-- ============================================================
-- 种子数据: 首页轮播
-- ============================================================
INSERT INTO banners (image_url, link_type, link_id, title, sort_order) VALUES
('/static/banners/banner1.jpg', 'film', 7, '电光金属钛灰 新品上市', 1),
('/static/banners/banner2.jpg', 'case', 1, '宝马3系改色案例', 2),
('/static/banners/banner3.jpg', 'film', 13, '电镀系列限时优惠', 3);

-- 恢复SQL模式
SET SQL_MODE=@OLD_SQL_MODE;
