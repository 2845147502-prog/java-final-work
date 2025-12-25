package com.library.model;

/**
 * 借阅记录实体类
 */
public class BorrowRecord {
    private String recordId;
    private Reader reader;
    private Book book;
    private String lendDate; // 借出日期 yyyy-MM-dd
    private String dueDate;  // 应还日期 yyyy-MM-dd
    private String status;   // 状态：在借/已还/超期
    private String remark;   // 备注

    // 构造方法
    public BorrowRecord() {}

    // Getter & Setter
    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public Reader getReader() { return reader; }
    public void setReader(Reader reader) { this.reader = reader; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public String getLendDate() { return lendDate; }
    public void setLendDate(String lendDate) { this.lendDate = lendDate; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
