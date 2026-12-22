-- ============================================================
-- 校园二手书信息管理系统 数据库建表脚本
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4（支持中文及emoji）
-- 排序规则：utf8mb4_general_ci
-- ============================================================

-- 如果数据库已存在则删除重建
DROP DATABASE IF EXISTS campus_book_db;

-- 创建数据库
CREATE DATABASE campus_book_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE campus_book_db;

-- 设置客户端连接字符集为utf8mb4，确保中文数据正确写入
SET NAMES utf8mb4;


-- ============================================================
-- 1. 用户表 user
-- 存储系统所有注册用户（管理员、卖家、买家）的基础信息
-- 一个用户可以既是卖家也是买家（通过role字段区分，普通用户可同时发布和购买）
-- ============================================================
CREATE TABLE user (
    user_id     INT             AUTO_INCREMENT  COMMENT '用户ID，自增主键',
    user_no     VARCHAR(30)     NOT NULL        COMMENT '学号/工号，登录账号',
    user_name   VARCHAR(50)     NOT NULL        COMMENT '用户姓名',
    password    VARCHAR(255)    NOT NULL        COMMENT '密码（加密存储）',
    phone       VARCHAR(11)     NOT NULL        COMMENT '联系电话（手机号）',
    role        ENUM('admin','user') NOT NULL DEFAULT 'user' COMMENT '角色：admin管理员 / user普通用户（兼具买卖身份）',
    status      ENUM('active','disabled','pending') NOT NULL DEFAULT 'pending' COMMENT '账号状态：active正常 / disabled禁用 / pending待审核',
    message_read_time DATETIME DEFAULT NULL COMMENT '消息中心最后查看时间',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (user_id),
    UNIQUE INDEX uk_user_no (user_no),                      -- 唯一索引：保证登录账号唯一
    INDEX idx_phone (phone),                                -- 普通索引：按手机号查询
    INDEX idx_role (role),                                  -- 普通索引：按角色筛选
    INDEX idx_status (status)                               -- 普通索引：按状态筛选
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';


-- ============================================================
-- 2. 书籍分类表 category
-- 存储二手书的分类目录（教材、考研、文学、计算机等）
-- ============================================================
CREATE TABLE category (
    category_id     INT             AUTO_INCREMENT  COMMENT '分类ID，自增主键',
    category_name   VARCHAR(50)     NOT NULL        COMMENT '分类名称',
    description     VARCHAR(200)    DEFAULT NULL    COMMENT '分类描述',
    PRIMARY KEY (category_id),
    INDEX idx_category_name (category_name)         -- 普通索引：按分类名称查询
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='书籍分类表';


-- ============================================================
-- 3. 二手书表 book
-- 存储每本发布的二手书详细信息
-- 外码seller_id引用user表（1:n 发布联系）
-- 外码category_id引用category表（1:n 归属联系）
-- ============================================================
CREATE TABLE book (
    book_id         INT             AUTO_INCREMENT  COMMENT '书籍ID，自增主键',
    title           VARCHAR(100)    NOT NULL        COMMENT '书名',
    author          VARCHAR(50)     NOT NULL        COMMENT '作者',
    original_price  DECIMAL(10,2)   NOT NULL        COMMENT '原价',
    sale_price      DECIMAL(10,2)   NOT NULL        COMMENT '售价',
    `condition`     ENUM('全新','九成新','八成新','七成新','六成新及以下')
                                    NOT NULL        COMMENT '成色',
    image_path      VARCHAR(255)    DEFAULT NULL    COMMENT '实物图片路径',
    description     TEXT            DEFAULT NULL    COMMENT '详细描述',
    status          ENUM('pending','listed','delisted')
                                    NOT NULL DEFAULT 'pending' COMMENT '上架状态：pending待审核 / listed已上架 / delisted已下架',
    publish_time    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    seller_id       INT             NOT NULL        COMMENT '卖家ID，引用user表',
    category_id     INT             NOT NULL        COMMENT '分类ID，引用category表',
    PRIMARY KEY (book_id),
    INDEX idx_title (title),                                  -- 普通索引：按书名模糊搜索
    INDEX idx_sale_price (sale_price),                        -- 普通索引：按售价区间筛选排序
    INDEX idx_publish_time (publish_time),                    -- 普通索引：按发布时间排序
    INDEX idx_category_status (category_id, status),          -- 联合索引：分类筛选+状态过滤
    INDEX idx_seller (seller_id),                             -- 普通索引：按卖家查询其发布的书籍
    INDEX idx_status (status),                                -- 普通索引：按上架状态筛选
    CONSTRAINT fk_book_seller FOREIGN KEY (seller_id)
        REFERENCES user(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_book_category FOREIGN KEY (category_id)
        REFERENCES category(category_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_original_price CHECK (original_price > 0),
    CONSTRAINT chk_sale_price CHECK (sale_price > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='二手书表';


-- ============================================================
-- 4. 订单表 order_info
-- 存储每笔交易订单信息
-- 外码buyer_id引用user表（1:n 下单联系）
-- 外码book_id引用book表（1:1 产生联系，每本书库存为1）
-- 注意：表名使用order_info而非order，因为order是MySQL保留字
-- ============================================================
CREATE TABLE order_info (
    order_id        INT             AUTO_INCREMENT  COMMENT '订单ID，自增主键',
    status          ENUM('待确认','交易中','已完成','已取消')
                                    NOT NULL DEFAULT '待确认' COMMENT '订单状态',
    order_time      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    confirm_time    DATETIME        DEFAULT NULL    COMMENT '卖家确认时间',
    complete_time   DATETIME        DEFAULT NULL    COMMENT '交易完成时间（买家确认收货）',
    buyer_id        INT             NOT NULL        COMMENT '买家ID，引用user表',
    book_id         INT             NOT NULL        COMMENT '书籍ID，引用book表（一对一）',
    PRIMARY KEY (order_id),
    INDEX idx_buyer (buyer_id),                             -- 普通索引：买家查询自己的订单
    INDEX idx_book (book_id),                               -- 普通索引：卖家通过书籍查订单
    INDEX idx_status (status),                              -- 普通索引：按订单状态筛选
    UNIQUE INDEX uk_book_id (book_id),                      -- 唯一索引：每本书对应一笔订单（1:1联系）
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id)
        REFERENCES user(user_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_order_book FOREIGN KEY (book_id)
        REFERENCES book(book_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';


-- ============================================================
-- 5. 留言表 message
-- 存储买家对书籍的留言咨询信息
-- 外码user_id引用user表（1:n 撰写联系）
-- 外码book_id引用book表（1:n 包含联系）
-- ============================================================
CREATE TABLE message (
    message_id      INT             AUTO_INCREMENT  COMMENT '留言ID，自增主键',
    content         TEXT            NOT NULL        COMMENT '留言内容',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
    reply_content   TEXT            DEFAULT NULL    COMMENT '卖家回复内容',
    reply_time      DATETIME        DEFAULT NULL    COMMENT '回复时间',
    user_id         INT             NOT NULL        COMMENT '留言用户ID，引用user表',
    book_id         INT             NOT NULL        COMMENT '所属书籍ID，引用book表',
    PRIMARY KEY (message_id),
    INDEX idx_book (book_id),                               -- 普通索引：按书籍查看留言（最高频查询）
    INDEX idx_user (user_id),                               -- 普通索引：按用户查看其留言
    CONSTRAINT fk_message_user FOREIGN KEY (user_id)
        REFERENCES user(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_message_book FOREIGN KEY (book_id)
        REFERENCES book(book_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='留言表';


-- ============================================================
-- 视图1：二手书详情视图 v_book_detail
-- 将二手书表、书籍分类表、用户表连接为扁平化的书籍详情视图
-- 用途：前台浏览搜索时直接获取包含分类名称和卖家信息的完整数据
-- ============================================================
CREATE VIEW v_book_detail AS
SELECT
    b.book_id,
    b.title,
    b.author,
    b.original_price,
    b.sale_price,
    b.`condition`,
    b.image_path,
    b.description,
    b.status,
    b.publish_time,
    c.category_name,
    u.user_name     AS seller_name,
    u.phone         AS seller_phone
FROM book b
    JOIN category c ON b.category_id = c.category_id
    JOIN user u     ON b.seller_id   = u.user_id;


-- ============================================================
-- 视图2：订单详情视图 v_order_detail
-- 将订单表、二手书表、用户表（买家和卖家）关联整合
-- 用途：买家查看"我的订单"、卖家查看"售出订单"、管理员查看全量订单
-- ============================================================
CREATE VIEW v_order_detail AS
SELECT
    o.order_id,
    o.status            AS order_status,
    o.order_time,
    o.confirm_time,
    o.complete_time,
    b.book_id,
    b.title             AS book_title,
    b.sale_price        AS book_sale_price,
    buyer.user_id       AS buyer_id,
    buyer.user_name     AS buyer_name,
    buyer.phone         AS buyer_phone,
    seller.user_id      AS seller_id,
    seller.user_name    AS seller_name,
    seller.phone        AS seller_phone
FROM order_info o
    JOIN book b           ON o.book_id    = b.book_id
    JOIN user buyer       ON o.buyer_id   = buyer.user_id
    JOIN user seller      ON b.seller_id  = seller.user_id;


-- ============================================================
-- 初始数据：插入默认管理员账号
-- 密码为明文示例，实际应用中应存储加密后的密码
-- ============================================================
INSERT INTO user (user_no, user_name, password, phone, role, status)
VALUES ('admin001', '系统管理员', 'admin123', '13800000000', 'admin', 'active');

-- 插入初始书籍分类
INSERT INTO category (category_name, description) VALUES
('教材',     '各学科课程教材'),
('考研',     '考研复习相关书籍'),
('文学',     '文学类课外读物'),
('计算机',   '计算机技术类书籍'),
('外语',     '外语学习类书籍'),
('经济',     '经济管理类书籍'),
('理工',     '理工科类书籍'),
('其他',     '其他类别书籍');

-- ============================================================
-- 初始数据：插入示例用户（密码均为 123456 的 BCrypt 加密）
-- ============================================================
INSERT INTO user (user_no, user_name, password, phone, role, status) VALUES
('2021001', '张三', '$2a$10$N.zmdr9kPLuLAmMnO8BzzeQe0HQH7BvmkDyvBJfEeVnoLqCMz7Oe', '13800138001', 'user', 'active'),
('2021002', '李四', '$2a$10$N.zmdr9kPLuLAmMnO8BzzeQe0HQH7BvmkDyvBJfEeVnoLqCMz7Oe', '13800138002', 'user', 'active'),
('2021003', '王五', '$2a$10$N.zmdr9kPLuLAmMnO8BzzeQe0HQH7BvmkDyvBJfEeVnoLqCMz7Oe', '13800138003', 'user', 'active');

-- ============================================================
-- 初始数据：插入示例二手书（含封面图片）
-- ============================================================
INSERT INTO book (title, author, original_price, sale_price, `condition`, image_path, description, status, publish_time, seller_id, category_id) VALUES
('高等数学(第七版)', '同济大学数学系', 45.80, 25.00, '九成新', 'images/books/math.svg', '上下两册，有少量笔记，不影响阅读。高等数学经典教材。', 'listed', NOW(), 2, 1),
('大学英语综合教程', '何兆熊', 58.00, 30.00, '八成新', 'images/books/english.svg', '第二册，有划线和笔记，适合英语学习。', 'listed', NOW(), 2, 5),
('数据结构(C语言版)', '严蔚敏', 39.00, 20.00, '全新', 'images/books/data-structure.svg', '计算机专业核心教材，全新未拆封。', 'listed', NOW(), 2, 4),
('红楼梦', '曹雪芹', 35.00, 15.00, '七成新', 'images/books/honglou.svg', '人民文学出版社，有轻微泛黄，经典文学作品。', 'listed', NOW(), 3, 3),
('计算机网络(第7版)', '库罗斯', 79.00, 45.00, '九成新', 'images/books/network.svg', '自顶向下方法，计算机专业必读，有少量笔记。', 'listed', NOW(), 3, 4),
('线性代数(第六版)', '同济大学数学系', 28.00, 12.00, '八成新', 'images/books/linear-algebra.svg', '工科数学基础教材，有课堂笔记。', 'listed', NOW(), 3, 1),
('Python编程从入门到实践', 'Eric Matthes', 89.00, 50.00, '全新', 'images/books/python.svg', 'Python入门经典教程，全新未使用。', 'listed', NOW(), 4, 4),
('经济学原理(微观经济学分册)', '曼昆', 88.00, 40.00, '九成新', 'images/books/economics.svg', '经济学入门必读，有少量铅笔标注。', 'listed', NOW(), 4, 6),
('大学物理(第四版)', '张三慧', 52.00, 28.00, '八成新', 'images/books/physics.svg', '理工科物理教材，有课堂笔记和习题解答。', 'listed', NOW(), 4, 7),
('操作系统概念与设计', '哈维', 99.00, 55.00, '九成新', 'images/books/os.svg', '计算机专业核心课程教材，品相良好。', 'listed', NOW(), 2, 4);
