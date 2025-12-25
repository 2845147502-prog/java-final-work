package com.library.model;

/**
 * 图书实体类
 */
public class Book {
    private String isbn;
    private String bookName;
    private String author;
    private String publisher;
    private double price;
    private int totalNum;
    private int availableNum;
    private boolean borrowable;

    // 空参构造
    public Book() {}

    // 全参构造
    public Book(String isbn, String bookName, String author, String publisher, double price, int totalNum, int availableNum) {
        this.isbn = isbn;
        this.bookName = bookName;
        this.author = author;
        this.publisher = publisher;
        this.price = price;
        this.totalNum = totalNum;
        this.availableNum = availableNum;
        this.borrowable = availableNum > 0; // 可借数量>0则可借
    }

    // Getter & Setter
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public String getBookName() { return bookName; }
    public void setBookName(String bookName) { this.bookName = bookName; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getTotalNum() { return totalNum; }
    public void setTotalNum(int totalNum) { this.totalNum = totalNum; }
    public int getAvailableNum() { return availableNum; }
    public void setAvailableNum(int availableNum) {
        this.availableNum = availableNum;
        this.borrowable = availableNum > 0; // 联动更新可借状态
    }
    public boolean isBorrowable() { return borrowable; }
    public void setBorrowable(boolean borrowable) { this.borrowable = borrowable; }
}