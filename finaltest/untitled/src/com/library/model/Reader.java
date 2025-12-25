package com.library.model;

/**
 * 读者实体父类
 */
public abstract class Reader {
    private String readerId;
    private String name;
    private int borrowedNum; // 已借数量
    private int maxBorrowNum; // 最大可借数量

    // 构造方法
    public Reader() {}
    public Reader(String readerId, String name, int maxBorrowNum) {
        this.readerId = readerId;
        this.name = name;
        this.maxBorrowNum = maxBorrowNum;
        this.borrowedNum = 0; // 默认已借0本
    }

    // Getter & Setter
    public String getReaderId() { return readerId; }
    public void setReaderId(String readerId) { this.readerId = readerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getBorrowedNum() { return borrowedNum; }
    public void setBorrowedNum(int borrowedNum) { this.borrowedNum = borrowedNum; }
    public int getMaxBorrowNum() { return maxBorrowNum; }
    public void setMaxBorrowNum(int maxBorrowNum) { this.maxBorrowNum = maxBorrowNum; }

    // 抽象方法：获取读者类型
    public abstract String getReaderType();
}