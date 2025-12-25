package com.library.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * 通用数据访问接口
 */
public interface DataAccess<T> {
    void add(T t) throws SQLException;
    void delete(String id) throws SQLException;
    void update(T t) throws SQLException;
    T query(String id) throws SQLException;
    List<T> queryAll() throws SQLException;
}