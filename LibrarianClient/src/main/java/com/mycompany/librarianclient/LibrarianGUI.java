
package com.mycompany.librarianclient;

/*  
    This class implements the Librarian graphical user interface
    using Java Swing.
    It allows librarians to borrow and return books by communitcating 
    with the SOAP web service and displays a transaction receipt.

*/


import javax.swing.*;
import java.awt.*;
import com.mycompany.librarianclient.soap.LibrarySoapService;
import com.mycompany.librarianclient.soap.LibrarySoapServiceService;
import com.mycompany.librarianclient.soap.Transaction;



public class LibrarianGUI extends JFrame {
    
    //  Text fields for entering information 
    private JTextField bookIdField, branchField, memberIdField;
    
    //  Buttons for borrowing and returning books
    private JButton borrowButton, returnButton;
    
    //  Displays transaction receipts
    private JTextArea receiptArea;
    
    //  Creates SOAP service connection
    private LibrarySoapServiceService service;
    
    //  Provides access to SOAP operations
    private LibrarySoapService soapPort;
    
    
    
    public LibrarianGUI(){
        setTitle("Library Management System - Librarian");  //  Window title
        setSize(600,450);   //  Window dimensions
        
        //  Closes the application when window closes
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); 

        setLocationRelativeTo(null);
        
        createInterface();
        
        try{
            service = new LibrarySoapServiceService();
            soapPort = service.getLibrarySoapServicePort();
        }  catch (Exception e){
            JOptionPane.showMessageDialog(
                    this,
                    "Could not connect to SOAP service: " + e.getMessage(),
                    "Connection Error", JOptionPane.ERROR_MESSAGE  );
        }
    }
    
    
    
    //  Starts Librarian Application
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {     
            LibrarianGUI gui = new LibrarianGUI();
            gui.setVisible(true);
        });
        
    }
    
    

    //  Creates the Librarian interface
    private void createInterface(){
        
        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        add(mainPanel);
        
        
        
        //  Creates the Panel that holds input fields
        JPanel inputPanel = new JPanel(new GridLayout(3,2,10,10));
        
        //  Creates label and text field for entering the book ID
        inputPanel.add(new JLabel("Book ID: "));
        bookIdField = new JTextField(15);
        inputPanel.add(bookIdField);
        
        //  Creates label and text field for entering the branch
        inputPanel.add(new JLabel("Branch: "));
        branchField = new JTextField(15);
        inputPanel.add(branchField);
        
        //  Creates label and text field for entering the member ID
        inputPanel.add(new JLabel("Member ID: "));
        memberIdField = new JTextField(15);
        inputPanel.add(memberIdField);
        
        mainPanel.add(inputPanel, BorderLayout.NORTH);
        
        
        
        //  Creates a panel that holds the buttons
        JPanel buttonPanel =
                new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        //  Creates the borrow and return buttons
        borrowButton = new JButton("Borrow Book");
        returnButton = new JButton("Return Book");
        
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        
        
        
        //  Creates a text area to display transaction receipts
        receiptArea = new JTextArea(10, 40);
        
        //  prevent user from editing the receipt
        receiptArea.setEditable(false); 
        
        receiptArea.setLineWrap(true);
        receiptArea.setWrapStyleWord(true);
        
        //  Receipt area  title
        JLabel receiptLabel = new JLabel("Transaction Receipt ");
        
        //  Adds scrolling in case (content > visible area)
        JScrollPane scrollPane = new JScrollPane(receiptArea);
        
        JPanel receiptPanel = new JPanel(new BorderLayout(5,5));
        
        receiptPanel.add(receiptLabel, BorderLayout.NORTH);
        receiptPanel.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(receiptPanel, BorderLayout.SOUTH);
        
        
        borrowButton.addActionListener( e -> borrowBook());
        returnButton.addActionListener( e -> returnBook());
    }
    
    
    
    //  Handles book borrowing
    private void borrowBook(){
        
        //  Gets the information entered by the Librarian
        String bookId = bookIdField.getText().trim();
        String branch = branchField.getText().trim();
        String memberId = memberIdField.getText().trim();
        
        
        // check if any of the fields are empty
        if (bookId.isEmpty() || branch.isEmpty() || memberId.isEmpty()){
            JOptionPane.showMessageDialog(
                    this, 
                    "Please enter Book ID, Branch, and member ID",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE  );
            
            return; // Stop the method if any field is empty
        }
        
        
        if (soapPort == null){
            JOptionPane.showMessageDialog(
                    this, 
                    "SOAP service is not connected.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE  );
            
            return;
        }
        
        try {
            //  Sends the borrowing request to SOAP web service
            Transaction result = soapPort.borrowBook(bookId, branch, memberId);
            
            //  Checks if borrowing operation was successful
            if (result != null){
                //  Display borrowing receipt
                receiptArea.setText(
                    "BORROW RECEIPT\n"
                + "**************************\n"
                + "Operation: Successful\n"        
                + "Book ID: " + result.getBookId() + "\n"
                + "Branch: "  + result.getBranch() + "\n"
                + "Member ID: " + result.getMemberId() + "\n"
                + "Transaction ID: " + result.getTransactionId() + "\n"
                + "Timestamp: " + result.getTimestamp() );
            }
            else{
                //  Display a message when borrowing fails
                receiptArea.setText(
                    "BORROW REQUEST FAILED\n"      
                + "Book ID: " + bookId + "\n"
                + "Branch: "  + branch + "\n"
                + "Member ID: " + memberId ); 
            }
        }  catch (Exception e){
            //  Display an error message if an exception occurred 
            //  while processing the borrowing request
            JOptionPane.showMessageDialog(
                this,
                "Unable to process borrowing request: " + e.getMessage(),
                "SOAP Error",
                JOptionPane.ERROR_MESSAGE );
        }
    }
    
    
    
    //  Handles book returning
    private void returnBook(){
                
        //  Gets the information entered by the Librarian
        String bookId = bookIdField.getText().trim();
        String branch = branchField.getText().trim();
        String memberId = memberIdField.getText().trim();
        
        
        // check if any of the fields are empty
        if (bookId.isEmpty() || branch.isEmpty() || memberId.isEmpty()){
            JOptionPane.showMessageDialog(
                    this, 
                    "Please enter Book ID, Branch, and member ID",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE  );
            
            return; // Stop the method if any field is empty
        }
        
           if (soapPort == null){
            JOptionPane.showMessageDialog(
                    this, 
                    "SOAP service is not connected.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE  );
            
            return;
        }
        
        try {
            //  Sends the returning request to SOAP web service
            Transaction result = soapPort.returnBook(bookId, branch, memberId);
            
            //  Checks if returning operation was successful
            if (result != null){
                //  Display Returning receipt
                receiptArea.setText(
                    "RETURN RECEIPT\n"
                + "**************************\n"
                + "Operation: Successful\n"        
                + "Book ID: " + result.getBookId() + "\n"
                + "Branch: "  + result.getBranch() + "\n"
                + "Member ID: " + result.getMemberId() + "\n"
                + "Transaction ID: " + result.getTransactionId() + "\n"
                + "Timestamp: " + result.getTimestamp() );
            }
            else{
                //  Display a message when returning fails
                receiptArea.setText(
                    "RETURN REQUEST FAILED\n"      
                + "Book ID: " + bookId + "\n"
                + "Branch: "  + branch + "\n"
                + "Member ID: " + memberId ); 
            }
        }  catch (Exception e){
            //  Display an error message if an exception occurred 
            //  while processing the returning request
            JOptionPane.showMessageDialog(
                this,
                "Unable to process returning request: " + e.getMessage(),
                "SOAP Error",
                JOptionPane.ERROR_MESSAGE );
        }
    }
    
    
}
