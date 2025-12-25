package com.library.dao;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.Reader;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO implements DataAccess<BorrowRecord> {
    @Override
    public void add(BorrowRecord record) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO borrow_record(record_id, reader_id, book_isbn, lend_date, due_date, status, remark) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, record.getRecordId());
            pstmt.setString(2, record.getReader().getReaderId());
            pstmt.setString(3, record.getBook().getIsbn());
            pstmt.setString(4, record.getLendDate());
            pstmt.setString(5, record.getDueDate());
            pstmt.setString(6, record.getStatus());
            pstmt.setString(7, record.getRemark());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void delete(String recordId) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM borrow_record WHERE record_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, recordId);
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void update(BorrowRecord record) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE borrow_record SET status=?, remark=? WHERE record_id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, record.getStatus());
            pstmt.setString(2, record.getRemark());
            pstmt.setString(3, record.getRecordId());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public BorrowRecord query(String recordId) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        BorrowRecord record = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM borrow_record WHERE record_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, recordId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                record = new BorrowRecord();
                record.setRecordId(rs.getString("record_id"));
                record.setLendDate(rs.getString("lend_date"));
                record.setDueDate(rs.getString("due_date"));
                record.setStatus(rs.getString("status"));
                record.setRemark(rs.getString("remark"));

                // 关联读者和图书
                ReaderDAO readerDAO = new ReaderDAO();
                Reader reader = readerDAO.query(rs.getString("reader_id"));
                record.setReader(reader);

                BookDAO bookDAO = new BookDAO();
                Book book = bookDAO.query(rs.getString("book_isbn"));
                record.setBook(book);
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return record;
    }

    @Override
    public List<BorrowRecord> queryAll() throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT record_id FROM borrow_record";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                BorrowRecord record = this.query(rs.getString("record_id"));
                if (record != null) {
                    recordList.add(record);
                }
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return recordList;
    }

    // 新增：按读者ID查询借阅记录
    public List<BorrowRecord> queryByReaderId(String readerId) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT record_id FROM borrow_record WHERE reader_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, readerId);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                BorrowRecord record = this.query(rs.getString("record_id"));
                if (record != null) {
                    recordList.add(record);
                }
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return recordList;
    }

    // 新增：按图书ISBN查询借阅记录
    public List<BorrowRecord> queryByBookIsbn(String bookIsbn) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<BorrowRecord> recordList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT record_id FROM borrow_record WHERE book_isbn = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, bookIsbn);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                BorrowRecord record = this.query(rs.getString("record_id"));
                if (record != null) {
                    recordList.add(record);
                }
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return recordList;
    }

    // 热门书籍统计
    public List<Object[]> countBookBorrowTimes() throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Object[]> borrowCountList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT b.isbn, b.book_name, COUNT(br.record_id) AS borrow_times " +
                    "FROM book b LEFT JOIN borrow_record br ON b.isbn = br.book_isbn " +
                    "GROUP BY b.isbn, b.book_name ORDER BY borrow_times DESC LIMIT 10";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                borrowCountList.add(new Object[]{
                        rs.getString("isbn"),
                        rs.getString("book_name"),
                        rs.getInt("borrow_times")
                });
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return borrowCountList;
    }
}