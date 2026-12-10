
package com.mycompany.librarianclient;

/*
    This class is the entry point of librarian application.
    It launches the LibrarianGUI.
*/

import com.mycompany.librarianclient.soap.LibrarySoapService;
import com.mycompany.librarianclient.soap.LibrarySoapServiceService;


public class LibrarianClient {

    public static void main(String[] args) {
        try{
            LibrarySoapServiceService service = 
                    new LibrarySoapServiceService();
            
            LibrarySoapService soapPort =
                    service.getLibrarySoapServicePort();
            
            System.out.println("Connected to Library SOAP Service!");
        }  catch (Exception e){
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}
