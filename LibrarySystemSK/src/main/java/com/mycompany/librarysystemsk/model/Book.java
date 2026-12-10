
package com.mycompany.librarysystemsk.model;

/*
    This class represents a book in the library system.
    It defines book attributes, 
    including: 
    Book ID, Title, Author, Total copies, and available copies.
*/


public class Book {
    
    private String bookId, bookTitle, author, branch;
    private int availableCopies, totalCopies;
    
    private static final int MIN_THRESHOLD = 2;
    
    public Book(){
    }
    
    
    public Book(
            String bookId, String bookTitle, String author, String branch,
             int availableCopies, int totalCopies){
        
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.author = author;
        this.branch = branch;
        this.availableCopies = availableCopies;
        this.totalCopies = totalCopies;
        
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getAuthor() {
        return author;
    }

    public String getBranch() {
        return branch;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public static int getMIN_THRESHOLD() {
        return MIN_THRESHOLD;
    }
    

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
    }
    
    @Override
    public String toString(){
        return "Book ID: " + bookId + ", Book title: " + bookTitle + 
                ", Author: " + author + ", Branch: " + branch;
    }
         
}
