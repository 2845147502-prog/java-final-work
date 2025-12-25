## 图书借阅管理系统
基于 JavaFX + MySQL 开发的桌面端图书借阅管理系统，实现图书管理、读者管理、借还书操作、热门书籍统计等核心功能，界面简洁易用，数据层采用 JDBC 实现与 MySQL 的交互。
一、项目介绍
核心功能
图书管理：新增 / 修改 / 删除图书、按 ISBN 精准查询、查看图书列表（含可借状态）
读者管理：新增 / 删除不同类型读者（本科生 / 研究生 / 教师，不同可借数量上限）
借还书管理：借书（校验库存 / 可借数量）、还书（更新状态 / 备注）、查看借阅记录
热门书籍统计：展示借阅次数 Top10 的图书
技术栈
技术 / 工具	版本 / 说明
开发语言	Java（JDK 8+ / JDK 11+）
界面框架	JavaFX（JDK 8 内置，JDK 11+ 需手动引入）
数据库	MySQL 5.7+ / 8.0+
数据访问	JDBC
数据库驱动	mysql-connector-java 8.0.30+
二、环境准备
1. 基础环境安装
   JDK：安装 JDK 8（推荐，内置 JavaFX）或 JDK 11+（需单独下载 JavaFX SDK 并配置）
   MySQL：安装 MySQL 并启动服务，记住账号（默认 root）和密码
   开发工具：IntelliJ IDEA / Eclipse（推荐 IDEA，自带 JavaFX 支持）
2. 依赖准备
   下载 MySQL 驱动包：mysql-connector-java-8.0.30.jar
   若使用 JDK 11+，需下载 JavaFX SDK 并配置到项目依赖中
   三、项目结构




   plaintext
   com.library/
   ├── util/                # 工具类
   │   └── DBUtil.java      # 数据库连接/资源关闭工具
   ├── dao/                 # 数据访问层
   │   ├── DataAccess.java  # 通用DAO接口
   │   ├── BookDAO.java     # 图书数据操作
   │   ├── ReaderDAO.java   # 读者数据操作
   │   └── BorrowRecordDAO.java # 借阅记录数据操作
   ├── model/               # 实体模型层
   │   ├── Book.java        # 图书实体
   │   ├── Reader.java      # 读者父类
   │   ├── UndergraduateReader.java # 本科生读者子类
   │   ├── GraduateReader.java      # 研究生读者子类
   │   ├── TeacherReader.java       # 教师读者子类
   │   └── BorrowRecord.java        # 借阅记录实体
   ├── service/             # 业务逻辑层
   │   └── LibraryService.java # 借还书/热门书籍统计等业务
   └── ui/                  # 界面层
   └── LibraryManagementSystemUI.java # 主界面（JavaFX）
   四、快速开始
## 1. 数据库初始化
   打开 MySQL 客户端（Navicat/MySQL Workbench / 命令行）；
   执行以下 SQL 脚本创建数据库和表（含测试数据）：
   sql
   DROP DATABASE IF EXISTS library_db;
   CREATE DATABASE IF NOT EXISTS library_db
   DEFAULT CHARACTER SET utf8mb4
   DEFAULT COLLATE utf8mb4_unicode_ci;

USE library_db;

-- 图书表
CREATE TABLE IF NOT EXISTS book (
isbn VARCHAR(50) PRIMARY KEY COMMENT '图书ISBN',
book_name VARCHAR(100) NOT NULL COMMENT '图书名称',
author VARCHAR(50) COMMENT '作者',
publisher VARCHAR(100) COMMENT '出版社',
price DOUBLE DEFAULT 0.0 COMMENT '价格',
total_num INT DEFAULT 0 COMMENT '总数量',
available_num INT DEFAULT 0 COMMENT '可借数量',
is_borrowable BOOLEAN DEFAULT FALSE COMMENT '是否可借'
) COMMENT '图书信息表';

-- 读者表
CREATE TABLE IF NOT EXISTS reader (
reader_id VARCHAR(50) PRIMARY KEY COMMENT '读者ID',
name VARCHAR(50) NOT NULL COMMENT '姓名',
reader_type VARCHAR(20) NOT NULL COMMENT '读者类型：undergraduate/graduate/teacher',
borrowed_num INT DEFAULT 0 COMMENT '已借数量',
max_borrow_num INT NOT NULL COMMENT '最大可借数量'
) COMMENT '读者信息表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
record_id VARCHAR(50) PRIMARY KEY COMMENT '记录ID',
reader_id VARCHAR(50) NOT NULL COMMENT '读者ID',
book_isbn VARCHAR(50) NOT NULL COMMENT '图书ISBN',
lend_date VARCHAR(20) NOT NULL COMMENT '借出日期(yyyy-MM-dd)',
due_date VARCHAR(20) NOT NULL COMMENT '应还日期(yyyy-MM-dd)',
status VARCHAR(10) NOT NULL COMMENT '状态：在借/已还/超期',
remark VARCHAR(500) DEFAULT '' COMMENT '备注',
FOREIGN KEY (reader_id) REFERENCES reader(reader_id) ON DELETE CASCADE,
FOREIGN KEY (book_isbn) REFERENCES book(isbn) ON DELETE CASCADE
) COMMENT '借阅记录表';

-- 测试数据
INSERT INTO book (isbn, book_name, author, publisher, price, total_num, available_num, is_borrowable)
VALUES
('9787115546081', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', 108.0, 10, 8, TRUE),
('9787302246642', '深入理解Java虚拟机', '周志明', '清华大学出版社', 69.0, 15, 12, TRUE);

INSERT INTO reader (reader_id, name, reader_type, borrowed_num, max_borrow_num)
VALUES
('R001', '张三', 'undergraduate', 0, 5),
('R002', '李四', 'graduate', 0, 8),
('R003', '王老师', 'teacher', 0, 10);


## 2. 配置数据库连接
   修改 com.library.util.DBUtil.java 中的 MySQL 账号和密码：
   java
   运行
   private static final String USER = "root";     // 你的MySQL用户名
   private static final String PASSWORD = "123456"; // 你的MySQL密码
## 3. 运行程序
   将所有代码按包结构导入 IDE；
   添加 MySQL 驱动包到项目依赖；
   运行 com.library.ui.LibraryManagementSystemUI.java 的 main 方法；
   若提示数据库连接成功，即可进入系统界面。
   五、功能使用说明
## 1. 图书管理模块
   新增图书：填写 ISBN、书名、作者等信息，点击「新增图书」；
   修改图书：选中表格中的图书，修改表单信息后点击「修改图书」；
   删除图书：输入 ISBN，点击「删除图书」；
   ISBN 查询：输入 ISBN 点击「按 ISBN 查询」，点击「显示全部图书」返回完整列表。
## 2. 读者管理模块
   新增读者：填写读者 ID、姓名，选择读者类型（本科生 / 研究生 / 教师），点击「新增读者」；
   删除读者：输入读者 ID，点击「删除读者」；
   刷新列表：查看最新的读者列表。
## 3. 借还书管理模块
   借书：输入读者 ID 和图书 ISBN，点击「借书」，系统自动校验库存和可借数量；
   还书：选中表格中的借阅记录（自动填充记录 ID），填写备注后点击「还书」；
   刷新借阅记录：查看最新的借阅记录列表。
## 4. 热门书籍模块
   点击「刷新十大热门书籍」，查看按借阅次数排序的 Top10 图书。
   六、常见问题与解决
## 1. 数据库连接失败
   检查 DBUtil.java 中的 URL、用户名、密码是否正确；
   确认 MySQL 服务已启动；
   确认 MySQL 端口为 3306（若修改过端口，需同步修改 URL 中的端口号）。



   ## 七、注意事项
   借阅记录 ID 由系统自动生成（格式：BR + 时间戳），确保唯一性；
   不同类型读者的最大可借数量：本科生 5 本、研究生 8 本、教师 10 本；
   图书可借状态由「可借数量」自动决定（可借数量 > 0 则可借）；
   还书时会自动恢复图书可借数量，并减少读者已借数量。