package com.csci366.project366final_1;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author James Gulbranson
 */
public class BookManager {
    
    public List<Book> findBookByTitle(String titlePortion) throws IOException, SQLException {
        String sql = "SELECT book_id, book_title, quantity FROM book WHERE book_title ILIKE ? ORDER BY book_id";
        
        List<Book> matches = new ArrayList<>();

            try (Connection connection = DatabaseConnectionManager.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, "%" + titlePortion + "%");

                try (ResultSet results = statement.executeQuery()) {
                    while (results.next()) {
                        matches.add(new Book(
                                results.getInt("book_id"),
                                results.getString("book_title"),
                                results.getInt("quantity")));
                    }
                }
            }
        return matches;
    }
    
    
    public List<Book> findBookByAuthor(String authorNamePortion) throws IOException, SQLException {
        String sql = "SELECT DISTINCT b.book_id, b.book_title, b.quantity FROM book b"
                    + " JOIN written_by wb ON b.book_id = wb.book_id"
                    + " JOIN author a ON wb.author_id = a.author_id"
                    + " WHERE a.first_name ILIKE ? OR a.last_name ILIKE ?"
                    + " ORDER BY b.book_id";

        List<Book> matches = new ArrayList<>();

        try (Connection connection = DatabaseConnectionManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
                String pattern = "%" + authorNamePortion + "%";
                statement.setString(1, pattern);
                statement.setString(2, pattern);

                try (ResultSet results = statement.executeQuery()) {
                    while (results.next()) {
                        matches.add(new Book(
                                results.getInt("book_id"),
                                results.getString("book_title"),
                                results.getInt("quantity")));
                    }
                }
            }

       return matches;
    }
    
    
    public List<Book> listAllBookQuantities() throws IOException, SQLException {
        String sql = "SELECT * FROM book";

        List<Book> books = new ArrayList<>();

        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                books.add(new Book(
                        results.getInt("book_id"),
                        results.getString("book_title"),
                        results.getInt("quantity")));
            }
        }

        return books;
    }
    
    
    public Book addBook(String title, int quantity, String authorFname, String authorLname)
        throws IOException, SQLException {
        String selectAuthorSql = "SELECT author_id FROM author WHERE first_name ILIKE ? AND last_name ILIKE ?";
        String insertAuthorSql = "INSERT INTO author (first_name, last_name) VALUES (?, ?) RETURNING author_id";
        String insertBookSql = "INSERT INTO book (book_title, quantity) VALUES (?, ?) RETURNING book_id";
        String insertWrittenBySql = "INSERT INTO written_by (book_id, author_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnectionManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int authorId;
                //selectAuthor pprepared to check if it already exists
                try (PreparedStatement selectAuthor = connection.prepareStatement(selectAuthorSql)) { 
                    selectAuthor.setString(1, authorFname.trim());
                    selectAuthor.setString(2, authorLname.trim());

                    try (ResultSet rs = selectAuthor.executeQuery()) {
                        if (rs.next()) {
                            authorId = rs.getInt("author_id");
                        } else {
                            try (PreparedStatement insertAuthor = connection.prepareStatement(insertAuthorSql)) {
                                insertAuthor.setString(1, authorFname.trim());
                                insertAuthor.setString(2, authorLname.trim());
                                try (ResultSet insertedRs = insertAuthor.executeQuery()) {
                                    insertedRs.next();
                                    authorId = insertedRs.getInt("author_id");
                                }
                            }
                        }
                    }
                }

                //insert the book
                int bookId;
                try (PreparedStatement insertBook = connection.prepareStatement(insertBookSql)) {
                    insertBook.setString(1, title.trim());
                    insertBook.setInt(2, quantity);

                    try (ResultSet bookRs = insertBook.executeQuery()) {
                        bookRs.next();
                        bookId = bookRs.getInt("book_id");
                    }
                }

                //link the author and book in written_by
                try (PreparedStatement insertWrittenBy = connection.prepareStatement(insertWrittenBySql)) {
                    insertWrittenBy.setInt(1, bookId);
                    insertWrittenBy.setInt(2, authorId);
                    insertWrittenBy.executeUpdate();
                }

                connection.commit();
                return new Book(bookId, title.trim(), quantity);

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
    
    
    public boolean updateBookQuantity(int bookId, int newQuantity) throws IOException, SQLException {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }

        String updateSql = "UPDATE book SET quantity = ? WHERE book_id = ?";
        String deleteBookSql = "DELETE FROM book WHERE book_id = ?";

        try (Connection connection = DatabaseConnectionManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int rowsAffected;
                if (newQuantity == 0) {
                    try (PreparedStatement deleteBook = connection.prepareStatement(deleteBookSql)) {
                        deleteBook.setInt(1, bookId);
                        rowsAffected = deleteBook.executeUpdate();
                    }
                } else {
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, newQuantity);
                        updateStmt.setInt(2, bookId);
                        rowsAffected = updateStmt.executeUpdate();
                    }
                }

                connection.commit();
                return rowsAffected > 0;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
    
    
    
    
    
    
    
    
}
