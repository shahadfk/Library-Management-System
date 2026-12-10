
package com.mycompany.librarysystemsk.service;

import com.mycompany.librarysystemsk.model.Transaction;
import jakarta.jws.WebService;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;

/*
    This class provides SOAP web services for the library system.
    It allows librarians to borrow and return books,
    by communicating with the book inventory.
*/


@WebService
public class LibrarySoapService {
    
    private static final BookInventory inventory = new BookInventory();
    
    
    //  Makes the book borrowing method available through SOAP
    @WebMethod
    public Transaction borrowBook(
            @WebParam(name = "bookId") String bookId,
            @WebParam(name = "branch") String branch,
            @WebParam(name = "memberId") String memberId ){
        
        return inventory.borrowBook(bookId, branch, memberId);
    }
    
    
    
    //  Makes the book returning method available through SOAP
    @WebMethod
    public Transaction returnBook(
            @WebParam(name = "bookId") String bookId,
            @WebParam(name = "branch") String branch,
            @WebParam(name = "memberId") String memberId ){
        
        return inventory.returnBook(bookId, branch, memberId);
    }
}
