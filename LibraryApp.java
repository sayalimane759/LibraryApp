import java.sql.*;
import java.util.Scanner;

public class LibraryApp {

    static final String DB_URL = "jdbc:sqlite:C:/sayali/library.db";

    public static void main(String[] args) {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            try (Connection conn = DriverManager.getConnection(DB_URL)) {
                if (conn != null) {
                    System.out.println("Connected to library database!");

                    // Pre-fill books and users if not already added
                    preFillData(conn);

                    Scanner sc = new Scanner(System.in);

                    while (true) {
                        System.out.println("\n===== LIBRARY MENU =====");
                        System.out.println("1. Add Book");
                        System.out.println("2. View Books");
                        System.out.println("3. Add User");
                        System.out.println("4. Issue Book");
                        System.out.println("5. Return Book");
                        System.out.println("6. Exit");
                        System.out.print("Choose option: ");
                        int choice = sc.nextInt();
                        sc.nextLine(); // consume newline

                        switch (choice) {
                            case 1 -> addBook(conn, sc);
                            case 2 -> viewBooks(conn);
                            case 3 -> addUser(conn, sc);
                            case 4 -> issueBook(conn, sc);
                            case 5 -> returnBook(conn, sc);
                            case 6 -> {
                                System.out.println("Exiting...");
                                System.exit(0);
                            }
                            default -> System.out.println("Invalid choice!");
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            System.out.println("SQLite JDBC driver not found!");
            e.printStackTrace();
        }
    }

    // Pre-fill some books and users
    static void preFillData(Connection conn) throws SQLException {
        Statement stmt = conn.createStatement();

        // Add books
        stmt.executeUpdate("INSERT OR IGNORE INTO books(id, title, author, available) VALUES(1, 'Harry Potter', 'J.K. Rowling', 1)");
        stmt.executeUpdate("INSERT OR IGNORE INTO books(id, title, author, available) VALUES(2, 'The Alchemist', 'Paulo Coelho', 1)");
        stmt.executeUpdate("INSERT OR IGNORE INTO books(id, title, author, available) VALUES(3, '1984', 'George Orwell', 1)");

        // Add users
        stmt.executeUpdate("INSERT OR IGNORE INTO users(id, name) VALUES(1, 'Sayali')");
        stmt.executeUpdate("INSERT OR IGNORE INTO users(id, name) VALUES(2, 'Rohit')");
    }

    static void addBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Book Title: ");
        String title = sc.nextLine();
        System.out.print("Author: ");
        String author = sc.nextLine();

        String sql = "INSERT INTO books(title, author) VALUES(?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, title);
        pstmt.setString(2, author);
        pstmt.executeUpdate();

        System.out.println("Book added successfully!");
    }

    static void viewBooks(Connection conn) throws SQLException {
        String sql = "SELECT * FROM books";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        System.out.println("\nID | Title | Author | Available");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("title") + " | " +
                    rs.getString("author") + " | " + (rs.getInt("available") == 1 ? "Yes" : "No"));
        }
    }

    static void addUser(Connection conn, Scanner sc) throws SQLException {
        System.out.print("User Name: ");
        String name = sc.nextLine();
        String sql = "INSERT INTO users(name) VALUES(?)";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, name);
        pstmt.executeUpdate();
        System.out.println("User added successfully!");
    }

    static void issueBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Book ID to issue: ");
        int bookId = sc.nextInt();
        System.out.print("User ID: ");
        int userId = sc.nextInt();

        // Check availability
        String checkSql = "SELECT available FROM books WHERE id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, bookId);
        ResultSet rs = checkStmt.executeQuery();

        if (rs.next() && rs.getInt("available") == 1) {
            String sql = "INSERT INTO loans(book_id, user_id) VALUES(?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, bookId);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();

            // Update book availability
            String updateSql = "UPDATE books SET available = 0 WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, bookId);
            updateStmt.executeUpdate();

            System.out.println("Book issued successfully!");
        } else {
            System.out.println("Book not available!");
        }
    }

    static void returnBook(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Book ID to return: ");
        int bookId = sc.nextInt();

        // Delete loan
        String sql = "DELETE FROM loans WHERE book_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, bookId);
        int rows = pstmt.executeUpdate();

        if (rows > 0) {
            // Update availability
            String updateSql = "UPDATE books SET available = 1 WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, bookId);
            updateStmt.executeUpdate();
            System.out.println("Book returned successfully!");
        } else {
            System.out.println("This book was not issued!");
        }
    }
}
