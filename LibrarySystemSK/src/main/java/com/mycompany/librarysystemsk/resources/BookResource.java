
package com.mycompany.librarysystemsk.resources;



import com.mycompany.librarysystemsk.service.BookInventory;
import com.mycompany.librarysystemsk.model.Book;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.annotation.security.RolesAllowed;
import java.util.List;


/*
    This class provides RESTful web services for managing the library inventory.
    It allows administrators to retrieve all available books
    and search for books using different attributes.
*/



@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN")
public class BookResource {
    
    private static final BookInventory inventory = new BookInventory();
    
    
    //  Gets all the books from the inventory 
    @GET
    public List<Book> fetchAllBooks(){    
        return inventory.getAllBooks();
    }
    
    
    
    //  Searches for books by branch and optional filters (ID, Title, Author)
    @GET
    @Path("/search")
    public Response searchBooks(
            @QueryParam("branch") String branch,
            @QueryParam("bookId") String bookId,
            @QueryParam("title") String title,
            @QueryParam("author") String author ){
        
        //  Check that the branch is provided
        //  if not, returns HTTP 400 (Bad Request) and an error message
        if (branch == null || branch.isBlank()){
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Branch is required")
                    .build();
        }
        
        //  Searches the inventory based on the provided filters
        List<Book> results  = inventory.findBook(branch, bookId, title, author);
        
        //  Returns HTTP 200 (OK) and sends the matching results to the client
        return Response.ok(results).build();
    }
    
    
}

