package com.library.model;

/**
 * 研究生读者（最大可借8本）
 */
public class GraduateReader extends Reader {
    public GraduateReader() {
        super();
        super.setMaxBorrowNum(8);
    }
    public GraduateReader(String readerId, String name) {
        super(readerId, name, 8);
    }
    @Override
    public String getReaderType() {
        return "graduate";
    }
}