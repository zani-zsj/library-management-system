CREATE DATABASE IF NOT EXISTS book_manager DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE book_manager;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书分类表';

CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图书ID',
    book_name VARCHAR(100) NOT NULL COMMENT '图书名称',
    author VARCHAR(50) NOT NULL COMMENT '作者',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-在库，1-已借出',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN编号',
    description TEXT COMMENT '图书描述',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    CONSTRAINT fk_books_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

CREATE TABLE IF NOT EXISTS borrow_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '借阅记录ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    user_phone VARCHAR(20) NOT NULL COMMENT '用户手机号',
    user_name VARCHAR(50) COMMENT '用户姓名',
    borrow_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    return_time DATETIME COMMENT '归还时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-借阅中，1-已归还',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_book_id (book_id),
    INDEX idx_user_phone (user_phone),
    INDEX idx_status (status),
    CONSTRAINT fk_borrow_books FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

INSERT INTO categories (category_name) VALUES 
('文学小说'),
('科技计算机'),
('历史传记'),
('经济管理'),
('儿童读物'),
('艺术设计');

INSERT INTO books (book_name, author, category_id, status, isbn, description) VALUES
('活着', '余华', 1, 0, '9787506358164', '讲述了一个人一生的故事'),
('三体', '刘慈欣', 2, 1, '9787536692930', '中国科幻里程碑式作品'),
('明朝那些事儿', '当年明月', 3, 0, '9787505722460', '通俗历史读物'),
('经济学原理', '曼昆', 4, 0, '9787301150900', '经济学经典教材'),
('小王子', '圣埃克苏佩里', 5, 0, '9787020042509', '童话经典'),
('设计心理学', '唐纳德·诺曼', 6, 1, '9787111216533', '设计领域经典著作');