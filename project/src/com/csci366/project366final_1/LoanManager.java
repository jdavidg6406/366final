package com.csci366.project366final_1;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class LoanManager {
    public User findUserByEmail(String email) throws IOException, SQLException {
        String sql = "SELECT user_id, first_name, last_name, email "
                + "FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    return new User(
                            results.getInt("user_id"),
                            results.getString("first_name"),
                            results.getString("last_name"),
                            results.getString("email"));
                }
            }
        }

        return null;
    }

    public List<Loan> findLoansForUser(int userId) throws IOException, SQLException {
        String sql = "SELECT loan_id, user_id, book_id, book_title, loan_date "
                + "FROM loan_details WHERE user_id = ? "
                + "ORDER BY loan_date DESC, loan_id, book_title";
        List<Loan> loans = new ArrayList<>();

        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    loans.add(new Loan(
                            results.getInt("loan_id"),
                            results.getInt("user_id"),
                            results.getInt("book_id"),
                            results.getString("book_title"),
                            results.getTimestamp("loan_date")));
                }
            }
        }

        return loans;
    }

    public Loan createLoan(int userId, int bookId) throws IOException, SQLException {
        String findBookSql = "SELECT quantity, book_title FROM book "
                + "WHERE book_id = ?";
        String countActiveLoansSql = "SELECT COUNT(*) AS active_loans "
                + "FROM book_in_loan WHERE book_id = ?";
        String insertLoanSql = "INSERT INTO loan (user_id) VALUES (?) "
                + "RETURNING loan_id, loan_date";
        String insertBookInLoanSql = "INSERT INTO book_in_loan (loan_id, book_id) "
                + "VALUES (?, ?)";

        try (Connection connection = DatabaseConnectionManager.getConnection()) {
            String bookTitle;
            int totalOwned;
            try (PreparedStatement statement = connection.prepareStatement(findBookSql)) {
                statement.setInt(1, bookId);
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        throw new IllegalArgumentException("Book ID was not found.");
                    }
                    bookTitle = results.getString("book_title");
                    totalOwned = results.getInt("quantity");
                }
            }

            int activeLoans;
            try (PreparedStatement statement = connection.prepareStatement(countActiveLoansSql)) {
                statement.setInt(1, bookId);
                try (ResultSet results = statement.executeQuery()) {
                    results.next();
                    activeLoans = results.getInt("active_loans");
                }
            }

            if (totalOwned - activeLoans <= 0) {
                throw new IllegalStateException("That book is out of stock.");
            }

            int loanId;
            Timestamp loan_date;
            try (PreparedStatement statement = connection.prepareStatement(insertLoanSql)) {
                statement.setInt(1, userId);
                try (ResultSet results = statement.executeQuery()) {
                    if (!results.next()) {
                        throw new SQLException("The database did not return the new loan.");
                    }
                    loanId = results.getInt("loan_id");
                    loan_date = results.getTimestamp("loan_date");
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(insertBookInLoanSql)) {
                statement.setInt(1, loanId);
                statement.setInt(2, bookId);
                statement.executeUpdate();
            }

            return new Loan(loanId, userId, bookId, bookTitle, loan_date);
        }
    }

    public boolean returnLoan(int loanId) throws IOException, SQLException {
        String deleteLoanSql = "DELETE FROM loan WHERE loan_id = ?";

        try (Connection connection = DatabaseConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(deleteLoanSql)) {
            statement.setInt(1, loanId);
            int deletedRows = statement.executeUpdate();
            if (deletedRows == 0) {
                return false;
            }
            return true;
        }
    }
}
