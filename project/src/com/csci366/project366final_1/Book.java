package com.csci366.project366final_1;

/**
 *
 * @author James Gulbranson
 */
public class Book {
    
    private int bookId;
    private String title;
    private int quantity;
    
    public Book(int bookId, String title, int quantity) {
        this.bookId = bookId;
        this.title = title;
        this.quantity = quantity;
    }
    
    public int getBookId() {
        return bookId;
    }
    public String getTitle() {
        return title;
    }
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int q) {
        this.quantity = q;
    }
    
    @Override
    public String toString() {
        return "Book ID: " + bookId + " | Title: " + title + " | Quantity: " + quantity;
    }
}
