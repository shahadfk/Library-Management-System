
package com.mycompany.librarysystemsk.service;


import com.mycompany.librarysystemsk.model.Book;
import com.mycompany.librarysystemsk.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;


/*
    This class manages the library inventory.
    It handles retriving, searching borrowing, and returning books,
    Also updating and saving data in JSON files
*/


public class BookInventory {
    
    private List<Book> books = new ArrayList<>();
    
    private List<Transaction> transactions = new ArrayList<>();
    
    
    private final Path storageFolder = Path.of(
        System.getProperty("library.data", "data" )).toAbsolutePath();
    
    private final Path inventoryPath =
            storageFolder.resolve("books.json");
    
    private final Path transactionsPath =
            storageFolder.resolve("transactions.json");
    
    private final Path restockPath =
            storageFolder.resolve("books_to_restock.json");
    
    
    
    //  Constructor automatically loads Books and Transactions,
    //  when an object of the bookInventory is created
    public BookInventory(){
        System.out.println("Data folder: " + storageFolder.toAbsolutePath());
        
        try{
            Files.createDirectories(storageFolder);
        }  catch (IOException e){
                throw new RuntimeException("Failed to create data folder", e);
        }
        
        loadBooks();
        loadTransactions();
        addToRestockFile();
        
    }
    
    
    // Adds a Book to the list
    public void addBook(Book book){
        books.add(book);
    }
    
    
    // Retrives all books
    public List<Book> getAllBooks(){
        return books;
    }
    
    
    
    // Searches for a book by title or ID or Author in a certain branch
    public List<Book> findBook(
            String branch, String bookId, String title, String author){
        
        // stores results in an ArrayList
        List<Book> results = new ArrayList<>();
        
        // if branch is not given return the empty List
        if (branch == null || branch.isBlank()){
            return results;
        }

        // loops over the books list
        for (Book book :books){
            
            // if this specific book is not in the given branch,
            // skip this book and move to the next book
            if(!book.getBranch().equalsIgnoreCase(branch.trim())){
                continue;
            }
            
            //  Check if filters are provided
            //  if not, add all books in this branch
            if ( 
                    (bookId == null || bookId.isBlank()) 
                    && (title == null || title.isBlank())
                    && (author == null || author.isBlank()) ){
                results.add(book);
                continue;
            }
            
            // checks for book ID match
            boolean matchesId =
                    bookId != null && !bookId.isBlank()
                    && book.getBookId().toLowerCase(Locale.ROOT)
                            .contains(bookId.trim().toLowerCase(Locale.ROOT));
            
            // checks for book title match
            boolean matchesTitle =
                    title != null && !title.isBlank()
                    && book.getBookTitle().toLowerCase(Locale.ROOT)
                            .contains(title.trim().toLowerCase(Locale.ROOT));
            
            // checks for book author match
            boolean matchesAuthor =
                    author != null && !author.isBlank()
                    && book.getAuthor().toLowerCase(Locale.ROOT)
                            .contains(author.trim().toLowerCase(Locale.ROOT));
            
            // if any of the three (ID, Title, or author) matches,
            // add the book to the results list
            if (matchesId || matchesTitle || matchesAuthor){
                results.add(book);
            }
            
        }

        return results; // return the results list
    }
    
    
    
    
    //  Check if a book is a Available 
    private boolean isAvailable(Book book){
        return book.getAvailableCopies() > 0;
    }
    
    
    
    
     //  Handles both returning and borrowing books
    private Transaction handleBookTransaction(
            String bookId, String branch, String memberId, int change ){
        
        //  Rejects the request if the book ID or branch or member ID is missing
        if ( bookId == null || bookId.isBlank() 
            || branch == null || branch.isBlank() 
            || memberId == null || memberId.isBlank()){
            return null;
        }
        
        Book foundBook = null;
        
        //  Searches for the book using the ID and branch
        for (Book book : books){
            if (book.getBookId().equalsIgnoreCase(bookId.trim())
                    && book.getBranch().equalsIgnoreCase(branch.trim())){
                foundBook = book;
                break;
            }
        }
        
        //  Returns null if the book was not found
        if (foundBook == null){
            return null;
        }
        
        //   Checks if the book is available for borrowing
        if (change == -1 && !isAvailable(foundBook)){
            return null;
        }
        
        // Prevents returning more copies than the total library stock
        if (change == 1 && foundBook.getAvailableCopies() >= foundBook.getTotalCopies() ){
            return null;
        }
        
        //  Decrement/Increment the available copies
        //  change= -1   Decrements stock when borrowing a book
        //  change= +1   Increments stock when returning a book
        foundBook.setAvailableCopies(foundBook.getAvailableCopies() + change);
        
        
        //  Determines type of transaction
        String transactionType = (change == -1)? "BORROW" : "RETURN";
        
        
        //  Creates a transaction 
        Transaction transaction = new Transaction(transactionType, bookId, branch, memberId);
        
        //  Adds the transaction to the list of transactions 
        transactions.add(transaction);
        
        
        //  Saves the updated inventory to books.json
        saveInventory();
        
        //  Updates the list of books that need restocking
        addToRestockFile();
        
        //  Saves the updated transaction list to transactions.json
        saveTransaction();
        
        return transaction;
    }
    
    
    
    
    //  Borrows a book from a selected branch
    public Transaction borrowBook(
            String bookId, String branch, String memberId){
        
        return handleBookTransaction(bookId, branch, memberId, -1);
        
    }
    
    
    
    //  Returns a book from a selected branch
    public Transaction returnBook(
            String bookId, String branch, String memberId){
        
        return handleBookTransaction(bookId, branch, memberId, 1);
    }
    
    

    
    //  Checks the book stock if it reached minimum threshold or not
    private boolean checkStock(Book book){
        return (book.getAvailableCopies() <= Book.getMIN_THRESHOLD());
    }
    
    
    
    //  Converts the list of books to JSON 
    //  and saves it to "books_to_restock.json" 
    private void convertListToJson(List<Book> booksToRestock){
        
        //  Enables JSON formatting
        JsonbConfig config = new JsonbConfig().withFormatting(true);
        
        try (Jsonb jsonb = JsonbBuilder.create(config)){
                
                //  Converts list to JSON
                String json = jsonb.toJson(booksToRestock);
                
                //  Writes JSON data to "books_to_restock.json"
                Files.writeString(restockPath, json);
                
        }  catch (Exception e){
                throw new RuntimeException("Failed to update the restocking file", e);
        }
    }
    
    
    
   //  Finds and saves all the books that needs to be restocked
    public void addToRestockFile(){
        List<Book> booksToRestock = new ArrayList<>();
        
        //  Checks each book stock 
        //  and adds books with low stock to a list
        for (Book book : books){
            if (checkStock(book)){
                booksToRestock.add(book);
            }
        }
        
        //  Converts the list to JSON and saves it to "books_to_restock.json" 
        convertListToJson(booksToRestock);
    } 
    
    
    
    //  Converts the current book inventory to JSON 
    //  and saves the updated data to "books.json"
    private void saveInventory(){
        
        //  Enables JSON formatting
        JsonbConfig config = new JsonbConfig().withFormatting(true);
        
        try (Jsonb jsonb = JsonbBuilder.create(config)){
            
                //  Converts books to JSON
                String json = jsonb.toJson(books);
                
                //  Writes JSON data to "books.json"
                Files.writeString(inventoryPath, json);
                
        }  catch (Exception e){
                throw new RuntimeException("Failed to save the book inventory", e);
        }
    }
    
    
    
       
    //  Converts transaction list to JSON, and save it to "transactions.json"
    private void saveTransaction(){
        
        //  Enables JSON formatting
        JsonbConfig config = new JsonbConfig().withFormatting(true);
        
        try (Jsonb jsonb = JsonbBuilder.create(config)){
            
                //  Converts transactions to JSON
                String json = jsonb.toJson(transactions);
                
                //  Writes JSON data to "transactions.json"
                Files.writeString(transactionsPath, json);
        }  catch (Exception e){
                throw new RuntimeException("Failed to save transaction", e);
        }
    }
    
    
    
    //  Loads previously saved transactions
    private void loadTransactions(){
        
        //  Checks if the file exist or not,
        //  if it does not exist, there are no previous transactions to load
        if (!Files.exists(transactionsPath)){
            return;
        }
        
        //  Reads and converts the JSON data
        try ( Jsonb jsonb = JsonbBuilder.create()){
            
            String json = Files.readString(transactionsPath);
            
            //  Converts JSON data into array of transaction objects
            Transaction[] savedTransactions = 
                    jsonb.fromJson(json, Transaction[].class);
            
            // Add all the loaded transactions to the transactions list
            transactions.addAll(List.of(savedTransactions));
            
        }  catch (Exception e){
            throw new RuntimeException("Failed to load Transactions", e);
        }
        
    }
    
    
    //  Loads books from books.json
    private void loadBooks(){
        
        try {
            Files.createDirectories(storageFolder);
        
            if (Files.notExists(inventoryPath)){
                try{
                    Files.writeString(inventoryPath, "[]");
                    
                } catch (IOException e){
                    throw new RuntimeException("Failed to create books.json", e);
                }
            }
      
            try (Jsonb jsonb = JsonbBuilder.create()){
                
                String json = Files.readString(inventoryPath);
            
           //  Converts the JSON data to array of Book objects
            Book[] booksFromJson = 
                    jsonb.fromJson(json, Book[].class);
            
            //  Adds all loaded books to the books list
            books.addAll(List.of(booksFromJson));
            }
            
            
        }  catch (Exception e){
            throw new RuntimeException("Failed to load books", e);
        }
        
    }
    
    
    
}



