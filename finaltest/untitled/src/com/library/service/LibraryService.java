package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.ReaderDAO;
import com.library.dao.BorrowRecordDAO;
import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 业务逻辑层：封装借书、还书等核心业务
 */
public class LibraryService {
    private final BookDAO bookDAO = new BookDAO();
    private final ReaderDAO readerDAO = new ReaderDAO();
    private final BorrowRecordDAO recordDAO = new BorrowRecordDAO();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 借书业务
     */
    public String borrowBook(String readerId, String bookIsbn) {
        try {
            // 1. 校验参数
            if (readerId == null || readerId.trim().isEmpty() || bookIsbn == null || bookIsbn.trim().isEmpty()) {
                return "读者ID和图书ISBN不能为空！";
            }

            // 2. 查询读者和图书
            Reader reader = readerDAO.query(readerId);
            if (reader == null) {
                return "读者不存在！";
            }
            Book book = bookDAO.query(bookIsbn);
            if (book == null) {
                return "图书不存在！";
            }

            // 3. 校验借阅规则
            if (!book.isBorrowable()) {
                return "该图书暂无可借库存！";
            }
            if (reader.getBorrowedNum() >= reader.getMaxBorrowNum()) {
                return "读者已达到最大可借数量（" + reader.getMaxBorrowNum() + "本）！";
            }

            // 4. 生成借阅记录
            BorrowRecord record = new BorrowRecord();
            record.setRecordId("BR" + System.currentTimeMillis()); // 生成唯一记录ID
            record.setReader(reader);
            record.setBook(book);
            LocalDate now = LocalDate.now();
            record.setLendDate(now.format(dateFormatter));
            record.setDueDate(now.plusDays(30).format(dateFormatter)); // 30天借阅期
            record.setStatus("在借");
            record.setRemark("");

            // 5. 更新数据
            book.setAvailableNum(book.getAvailableNum() - 1); // 图书可借数量-1
            bookDAO.update(book);

            reader.setBorrowedNum(reader.getBorrowedNum() + 1); // 读者已借数量+1
            readerDAO.update(reader);

            recordDAO.add(record); // 新增借阅记录

            return "借书成功！借阅记录ID：" + record.getRecordId();
        } catch (SQLException e) {
            return "借书失败：" + e.getMessage();
        }
    }

    /**
     * 还书业务
     */
    public String returnBook(String recordId, String remark) {
        try {
            // 1. 校验参数
            if (recordId == null || recordId.trim().isEmpty()) {
                return "借阅记录ID不能为空！";
            }

            // 2. 查询借阅记录
            BorrowRecord record = recordDAO.query(recordId);
            if (record == null) {
                return "借阅记录不存在！";
            }
            if ("已还".equals(record.getStatus())) {
                return "该记录已完成还书，无需重复操作！";
            }

            // 3. 更新数据
            Book book = record.getBook();
            book.setAvailableNum(book.getAvailableNum() + 1); // 图书可借数量+1
            bookDAO.update(book);

            Reader reader = record.getReader();
            reader.setBorrowedNum(reader.getBorrowedNum() - 1); // 读者已借数量-1
            readerDAO.update(reader);

            record.setStatus("已还");
            record.setRemark(remark == null ? "" : remark);
            recordDAO.update(record); // 更新借阅记录

            return "还书成功！";
        } catch (SQLException e) {
            return "还书失败：" + e.getMessage();
        }
    }

    /**
     * 获取十大热门书籍
     */
    public List<Object[]> getHotBooksTop10() {
        try {
            return recordDAO.countBookBorrowTimes();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}