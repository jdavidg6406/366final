package com.csci366.project366final_1;

import java.sql.Timestamp;

public class Loan {
    private int loanId;
    private int userId;
    private int bookId;
    private String bookTitle;
    private Timestamp loan_date;

    public Loan(int loanId, int userId, int bookId, String bookTitle, Timestamp loan_date) {
        this.loanId = loanId;
        this.userId = userId;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.loan_date = loan_date;
    }

    public int getLoanId() {
        return loanId;
    }

    public int getUserId() {
        return userId;
    }

    public int getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Timestamp getLoanDate() {
        return loan_date;
    }

    @Override
    public String toString() {
        return "Loan ID: " + loanId + " | Book: " + bookTitle
                + " (ID " + bookId + ") | Date: " + loan_date;
    }
}
