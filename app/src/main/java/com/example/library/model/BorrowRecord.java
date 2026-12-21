package com.example.library.model;

import java.io.Serializable;

public class BorrowRecord implements Serializable {
    private int id;
    private int bookId;
    private String borrowerName;
    private String borrowDate;   // yyyy-MM-dd
    private String dueDate;      // yyyy-MM-dd
    private String returnDate;   // null = chưa trả

    public BorrowRecord() {}

    public BorrowRecord(int id, int bookId, String borrowerName,
                        String borrowDate, String dueDate, String returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.borrowerName = borrowerName;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }

    public String getBorrowDate() { return borrowDate; }
    public void setBorrowDate(String borrowDate) { this.borrowDate = borrowDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }

    public boolean isReturned() { return returnDate != null; }

    // Quá hạn: chưa trả và hạn trả < hôm nay (today dạng yyyy-MM-dd)
    public boolean isOverdue(String today) {
        return !isReturned() && dueDate.compareTo(today) < 0;
    }
}