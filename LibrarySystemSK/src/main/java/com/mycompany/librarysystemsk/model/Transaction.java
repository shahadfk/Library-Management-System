

package com.mycompany.librarysystemsk.model;


import java.time.LocalDateTime;
import java.util.UUID;

/*
    This class represents a book transaction in the library system.
    It storeS transaction details,
    including:
    Transaction ID, TransactionType, Book IB, Branch, Member IB, Timestamp;
    
*/

public class Transaction {
    
    
    private String transactionId, transactionType, bookId,
            branch, memberId, timestamp;
    
    
   
    
    //  Creates a transaction,
    //  and automatically generates the timestamp and transaction ID
    public Transaction(String transactionType, String bookId,
            String branch, String memberId){
        
        this.transactionId = UUID.randomUUID().toString();
        this.transactionType = transactionType;
        this.bookId = bookId;
        this.branch = branch;
        this.memberId = memberId;
        this.timestamp = LocalDateTime.now().toString();
    }

    
    public Transaction(){
        
    }
           
    
    public String getTransactionId() {
        return transactionId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBranch() {
        return branch;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
    
    
 
    
}
