-- 1. 创建图书借阅管理数据库（指定字符集，避免中文乱码）
CREATE DATABASE IF NOT EXISTS library_db
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

-- 2. 使用该数据库（后续表都创建在这个库下）
USE library_db;

-- 3. 创建图书表（book）
CREATE TABLE IF NOT EXISTS book (
    isbn VARCHAR(50) PRIMARY KEY COMMENT '图书ISBN，唯一标识',
    book_name VARCHAR(100) NOT NULL COMMENT '图书名称',
    author VARCHAR(50) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    price DOUBLE DEFAULT 0.0 COMMENT '图书价格',
    total_num INT DEFAULT 0 COMMENT '图书总数量',
    available_num INT DEFAULT 0 COMMENT '可借数量',
    is_borrowable BOOLEAN DEFAULT FALSE COMMENT '是否可借（由available_num决定）'
) COMMENT '图书信息表';

-- 4. 创建读者表（reader）
CREATE TABLE IF NOT EXISTS reader (
    reader_id VARCHAR(50) PRIMARY KEY COMMENT '读者ID，唯一标识',
    name VARCHAR(50) NOT NULL COMMENT '读者姓名',
    reader_type VARCHAR(20) NOT NULL COMMENT '读者类型：undergraduate/graduate/teacher',
    borrowed_num INT DEFAULT 0 COMMENT '已借图书数量',
    max_borrow_num INT NOT NULL COMMENT '最大可借数量（本科生5/研究生8/教师10）'
) COMMENT '读者信息表';

-- 5. 创建借阅记录表（borrow_record）
CREATE TABLE IF NOT EXISTS borrow_record (
    record_id VARCHAR(50) PRIMARY KEY COMMENT '借阅记录ID，唯一标识',
    reader_id VARCHAR(50) NOT NULL COMMENT '关联读者ID（外键）',
    book_isbn VARCHAR(50) NOT NULL COMMENT '关联图书ISBN（外键）',
    lend_date VARCHAR(20) NOT NULL COMMENT '借出日期（格式：yyyy-MM-dd）',
    due_date VARCHAR(20) NOT NULL COMMENT '应还日期（格式：yyyy-MM-dd）',
    status VARCHAR(10) NOT NULL COMMENT '状态：在借/已还/超期',
    remark VARCHAR(500) COMMENT '还书备注',
    -- 外键约束（可选：增强数据完整性，新手可注释掉避免关联报错）
    FOREIGN KEY (reader_id) REFERENCES reader(reader_id) ON DELETE CASCADE,
    FOREIGN KEY (book_isbn) REFERENCES book(isbn) ON DELETE CASCADE
) COMMENT '借阅记录表';