package com.library.dao;

import com.library.model.Book;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO implements DataAccess<Book> {
    @Override
    public void add(Book book) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO book(isbn, book_name, author, publisher, price, total_num, available_num, is_borrowable) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getBookName());
            pstmt.setString(3, book.getAuthor());
            pstmt.setString(4, book.getPublisher());
            pstmt.setDouble(5, book.getPrice());
            pstmt.setInt(6, book.getTotalNum());
            pstmt.setInt(7, book.getAvailableNum());
            pstmt.setBoolean(8, book.isBorrowable());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void delete(String isbn) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM book WHERE isbn = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, isbn);
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void update(Book book) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE book SET book_name=?, author=?, publisher=?, price=?, total_num=?, available_num=?, is_borrowable=? WHERE isbn=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getBookName());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getPublisher());
            pstmt.setDouble(4, book.getPrice());
            pstmt.setInt(5, book.getTotalNum());
            pstmt.setInt(6, book.getAvailableNum());
            pstmt.setBoolean(7, book.isBorrowable());
            pstmt.setString(8, book.getIsbn());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public Book query(String isbn) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Book book = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM book WHERE isbn = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, isbn);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                book = new Book();
                book.setIsbn(rs.getString("isbn"));
                book.setBookName(rs.getString("book_name"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPrice(rs.getDouble("price"));
                book.setTotalNum(rs.getInt("total_num"));
                book.setAvailableNum(rs.getInt("available_num"));
                book.setBorrowable(rs.getBoolean("is_borrowable"));
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return book;
    }

    @Override
    public List<Book> queryAll() throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> bookList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM book";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Book book = new Book();
                book.setIsbn(rs.getString("isbn"));
                book.setBookName(rs.getString("book_name"));
                book.setAuthor(rs.getString("author"));
                book.setPublisher(rs.getString("publisher"));
                book.setPrice(rs.getDouble("price"));
                book.setTotalNum(rs.getInt("total_num"));
                book.setAvailableNum(rs.getInt("available_num"));
                book.setBorrowable(rs.getBoolean("is_borrowable"));
                bookList.add(book);
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return bookList;
    }
}