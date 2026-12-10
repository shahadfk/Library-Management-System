# Library Management System

A Java-based Library Management System developed to manage book inventory and handle borrowing and returning operations through web services.

The project consists of two separate Maven applications: a backend system that manages library operations and a desktop application that allows librarians to interact with the system.

## About the Project

The system uses two types of web services, REST and SOAP, for different operations.

- **LibrarySystemSK:** The backend application responsible for managing books, tracking transactions, and providing REST and SOAP services.
- **LibrarianClient:** A Java Swing desktop application that allows librarians to borrow and return books through the SOAP service.

## How It Works

The backend manages the library inventory and handles requests from the client application.

The REST API provides book retrieval and search functionality, while the SOAP service handles borrowing and returning operations. The librarian application communicates with the SOAP service and displays transaction details after an operation.

Inventory and transaction information are stored in JSON files.

## Main Features

**Backend (LibrarySystemSK)**

- Retrieve books from the library inventory.
- Search for books by branch, book ID, title, and author.
- Handle book borrowing and returning requests.
- Record transaction IDs and timestamps.
- Track available book copies.
- Identify books that need restocking.
- Store inventory and transaction data in JSON files.

**Desktop Application (LibrarianClient)**

- Simple graphical interface built with Java Swing.
- Borrow and return books.
- Connect to the backend through SOAP web services.
- Display transaction receipts and operation details.

## Technologies Used

- Java
- Jakarta EE 11
- JAX-RS (RESTful Web Services)
- JAX-WS (SOAP Web Services)
- Java Swing
- JSON
- XML and WSDL
- Apache Maven

## Project Structure



## Running the Project

### Requirements

- JDK 25
- Apache Maven
- A compatible Jakarta EE application server
- NetBeans (recommended)

### Backend

1. Open `LibrarySystemSK` in NetBeans.
2. Configure a compatible application server.
3. Build and deploy the project.
4. Make sure the REST and SOAP services are running.

### Librarian Client

1. Open `LibrarianClient` in NetBeans.
2. Make sure the backend SOAP service is running.
3. Check that the WSDL configuration points to the correct service endpoint.
4. Run `LibrarianGUI.java` to open the desktop application.

## Data Storage

The project uses three JSON files:

- `books.json` stores book inventory information.
- `transactions.json` stores borrowing and returning records.
- `books_to_restock.json` keeps track of books identified for restocking.

