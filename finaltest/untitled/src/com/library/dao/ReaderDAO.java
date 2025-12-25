package com.library.dao;

import com.library.model.Reader;
import com.library.model.UndergraduateReader;
import com.library.model.GraduateReader;
import com.library.model.TeacherReader;
import com.library.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReaderDAO implements DataAccess<Reader> {
    @Override
    public void add(Reader reader) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "INSERT INTO reader(reader_id, name, reader_type, borrowed_num, max_borrow_num) VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, reader.getReaderId());
            pstmt.setString(2, reader.getName());
            pstmt.setString(3, reader.getReaderType());
            pstmt.setInt(4, reader.getBorrowedNum());
            pstmt.setInt(5, reader.getMaxBorrowNum());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void delete(String readerId) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "DELETE FROM reader WHERE reader_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, readerId);
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public void update(Reader reader) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "UPDATE reader SET name=?, borrowed_num=?, max_borrow_num=? WHERE reader_id=?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, reader.getName());
            pstmt.setInt(2, reader.getBorrowedNum());
            pstmt.setInt(3, reader.getMaxBorrowNum());
            pstmt.setString(4, reader.getReaderId());
            pstmt.executeUpdate();
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

    @Override
    public Reader query(String readerId) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Reader reader = null;
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM reader WHERE reader_id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, readerId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                String type = rs.getString("reader_type");
                switch (type) {
                    case "undergraduate":
                        reader = new UndergraduateReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                    case "graduate":
                        reader = new GraduateReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                    case "teacher":
                        reader = new TeacherReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                }
                if (reader != null) {
                    reader.setBorrowedNum(rs.getInt("borrowed_num"));
                    reader.setMaxBorrowNum(rs.getInt("max_borrow_num"));
                }
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return reader;
    }

    @Override
    public List<Reader> queryAll() throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Reader> readerList = new ArrayList<>();
        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM reader";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Reader reader = null;
                String type = rs.getString("reader_type");
                switch (type) {
                    case "undergraduate":
                        reader = new UndergraduateReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                    case "graduate":
                        reader = new GraduateReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                    case "teacher":
                        reader = new TeacherReader(rs.getString("reader_id"), rs.getString("name"));
                        break;
                }
                if (reader != null) {
                    reader.setBorrowedNum(rs.getInt("borrowed_num"));
                    reader.setMaxBorrowNum(rs.getInt("max_borrow_num"));
                    readerList.add(reader);
                }
            }
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return readerList;
    }
}