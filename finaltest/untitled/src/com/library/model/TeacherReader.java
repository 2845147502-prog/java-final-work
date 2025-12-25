package com.library.model;

/**
 * 教师读者（最大可借10本）
 */
public class TeacherReader extends Reader {
    public TeacherReader() {
        super();
        super.setMaxBorrowNum(10);
    }
    public TeacherReader(String readerId, String name) {
        super(readerId, name, 10);
    }
    @Override
    public String getReaderType() {
        return "teacher";
    }
}