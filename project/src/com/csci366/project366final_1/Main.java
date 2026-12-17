package com.csci366.project366final_1;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        LoanManager loanManager = new LoanManager();        
        BookManager bookManager = new BookManager();
        
        //Logic for handling input on the main menu
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true; //used for stopping the program

            while (running) {
                printMainMenu();
                String choice1to9 = scanner.nextLine().trim();

                switch (choice1to9) { //Every number calls a method that handles its functionality
                    //Order of functionalities is based on the Assignment 9 word doc
                    case "1":
                        handleFindBookByTitle(scanner, bookManager);
                        pauseForInput(scanner); //Waits for the user to enter something before printing the main menu again
                        break;
                    case "2":
                        handleFindBookByAuthor(scanner, bookManager);
                        pauseForInput(scanner); 
                        break;
                    case "3":
                        handleLoanOfUser(scanner, loanManager);
                        pauseForInput(scanner); 
                        break;
                    case "4":
                        handleListAllBookQuantities(bookManager);
                        pauseForInput(scanner); 
                        break;
                    case "5":
                        handleAddBook(scanner, bookManager);
                        pauseForInput(scanner); 
                        break;
                    case "6":
                        handleAddLoan(scanner, loanManager);
                        pauseForInput(scanner); 
                        break;
                    case "7":
                        handleUpdateBookQuantity(scanner, bookManager);
                        pauseForInput(scanner); 
                        break;
                    case "8":
                        handleReturnLoan(scanner, loanManager);
                        pauseForInput(scanner); 
                        break;
                    case "9":
                        running = false;
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Try again. Enter a number between 1 and 9.");
                        pauseForInput(scanner);
                        break;
                }
            }
        }
    
    }
    //This is the main menu that appears whenever the user finishes using one of the 8 functionalities, and prompts them to select a functionality to jump to
    private static void printMainMenu() {
        System.out.println();
        System.out.println("-=== Simple Library ===-");
        System.out.println("1. Find book by title"); //Done. James.
        System.out.println("2. Find book by author"); //Done. James
        System.out.println("3. Show loans of a user"); //Nathan. Do this, or list all loans.
        System.out.println("4. Show the quantity of each book"); //Done. James
        System.out.println("5. Add a book"); //Done. James
        System.out.println("6. Add a loan"); //Nathan
        System.out.println("7. Update quantity of a book"); //Done. James
        System.out.println("8. Delete a loan"); //Nathan.
        System.out.println("9. Exit");
        System.out.print("Enter a number (1-9): ");
    }
    
    //Used as a buffer between the output and the main menu
    private static void pauseForInput(Scanner scanner) {
        System.out.print("\nPress Enter to return to the menu...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    
    private static void handleFindBookByTitle(Scanner scanner, BookManager bookManager) { //1
        System.out.print("Search for books by title: ");
        String query = scanner.nextLine().trim();

        try {
            List<Book> results = bookManager.findBookByTitle(query);
            if (results.isEmpty()) {
                System.out.println("No books found matching: " + query);
            } else {
                System.out.println("Matching books (" + results.size() + "):");
                for (Book book : results) {
                    System.out.println(" - " + book);
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    
    private static void handleFindBookByAuthor(Scanner scanner, BookManager bookManager) { //2
        System.out.print("Search for books by an author: ");
        String query = scanner.nextLine().trim();

        try {
            List<Book> results = bookManager.findBookByAuthor(query);
            if (results.isEmpty()) {
                System.out.println("No books found matching: " + query);
            } else {
                System.out.println("Matching books (" + results.size() + "):");
                for (Book book : results) {
                    System.out.println(" - " + book);
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    
    private static void handleListAllBookQuantities(BookManager bookManager) { //4.
       try {
            List<Book> results = bookManager.listAllBookQuantities();
            if (results.isEmpty()) {
                System.out.println("No books found");
            } else {
                System.out.println("Books (" + results.size() + "):");
                for (Book book : results) {
                    System.out.println(" - " + book);
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private static void handleAddBook(Scanner scanner, BookManager bookManager) { //5
        System.out.print("Enter book title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter quantity: ");
        int quantity = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Enter author first name: ");
        String firstName = scanner.nextLine().trim();

        System.out.print("Enter author last name: ");
        String lastName = scanner.nextLine().trim();

        try {
            Book created = bookManager.addBook(title, quantity, firstName, lastName);
            System.out.println("Added book: " + created);
        } catch (IOException | SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private static void handleUpdateBookQuantity(Scanner scanner, BookManager manager) { //7
        int bookId = readNonNegativeInt(scanner, "Enter book ID: ", 1);
        int newQuantity = readNonNegativeInt(scanner, "Enter new quantity (0 to remove book): ", 0);

        try {
            boolean found = manager.updateBookQuantity(bookId, newQuantity);
            if (!found) {
                System.out.println("No book found with ID: " + bookId);
            } else if (newQuantity == 0) {
                System.out.println("Book ID " + bookId + " removed from the database.");
            } else {
                System.out.println("Updated Book ID " + bookId + " quantity to " + newQuantity + ".");
            }
        } catch (IOException | SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static int readNonNegativeInt(Scanner scanner, String prompt, int minAllowed) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= minAllowed) {
                    return value;
                }
                System.out.println("Please enter an integer greater than or equal to " + minAllowed + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }
    
    
    
    
    
    private static void handleLoanOfUser(Scanner scanner, LoanManager loanManager) { //3
        try {
            System.out.print("Enter a borrower email to test: ");
            String email = scanner.nextLine();
            User user = loanManager.findUserByEmail(email);

            if (user == null) {
                System.out.println("Test user was not found.");
                return;
            }

            System.out.println("Found user: " + user.getFirstName() + " "
                    + user.getLastName() + " (" + user.getEmail() + ")");

            List<Loan> loan = loanManager.findLoansForUser(user.getId());
            if (loan == null) {
                System.out.println("No loan was found for this user.");
            } else {
                System.out.println("Found loan: " + loan);
            }
        } catch (IOException exception) {
            System.out.println("The database test could not be completed.");
            System.err.println("Details: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("The database test could not be completed.");
            System.err.println("Details: " + exception.getMessage());
        }
    }
    
    
    private static void handleAddLoan(Scanner scanner, LoanManager loanManager) { //6
        try {
            System.out.print("Enter the borrower's email: ");
            String email = scanner.nextLine().trim();
            User user = loanManager.findUserByEmail(email);
            if (user == null) {
                System.out.println("No user was found with that email.");
                return;
            }

            System.out.print("Enter the book ID to check out: ");
            Integer bookId = readPositiveInteger(scanner);
            if (bookId == null) {
                return;
            }

            Loan loan = loanManager.createLoan(user.getId(), bookId);
            System.out.println("Loan created: " + loan);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println("The loan could not be created: " + exception.getMessage());
        } catch (IOException | SQLException exception) {
            System.out.println("The loan could not be created.");
            System.err.println("Details: " + exception.getMessage());
        }
    }
    
    
    private static void handleReturnLoan(Scanner scanner, LoanManager loanManager) { //8
        System.out.print("Enter the loan ID to return: ");
        Integer loanId = readPositiveInteger(scanner);
        if (loanId == null) {
            return;
        }

        try {
            if (loanManager.returnLoan(loanId)) {
                System.out.println("Loan " + loanId + " returned.");
            } else {
                System.out.println("No loan was found with that ID.");
            }
        } catch (IOException | SQLException exception) {
            System.out.println("The loan could not be returned.");
            System.err.println("Details: " + exception.getMessage());
        }
    }

    private static Integer readPositiveInteger(Scanner scanner) {
        String value = scanner.nextLine().trim();
        try {
            int number = Integer.parseInt(value);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException exception) {
            // Report the same validation message for non-numeric and non-positive input.
        }
        System.out.println("Enter a positive whole number.");
        return null;
    }
    
    

}
