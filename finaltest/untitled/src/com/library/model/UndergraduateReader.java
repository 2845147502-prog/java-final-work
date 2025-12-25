package com.library.model;

/**
 * 本科生读者（最大可借5本）
 */
public class UndergraduateReader extends Reader {
    public UndergraduateReader() {
        super();
        super.setMaxBorrowNum(5);
    }
    public UndergraduateReader(String readerId, String name) {
        super(readerId, name, 5);
    }
    @Override
    public String getReaderType() {
        return "undergraduate";
    }
}