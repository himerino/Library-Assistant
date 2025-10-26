package library.assistant.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import library.assistant.database.DatabaseHandler;
import library.assistant.ui.listbook.BookListController.Book;

// SRP: Implementación CONCRETA solo para Libros
public class BookRepositoryImpl implements BookRepository {

    // DIP: Depende del DatabaseHandler, pero solo para su funcionalidad genérica
    private final DatabaseHandler dbHandler;
    private final Connection conn;

    public BookRepositoryImpl() {
        this.dbHandler = DatabaseHandler.getInstance();
        this.conn = dbHandler.getConnection();
    }

    @Override
    public ResultSet getBookData(String query) {
        return dbHandler.execQuery(query);
    }

    @Override
    public boolean deleteBook(Book book) {
        String deleteStatement = "DELETE FROM BOOK WHERE ID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(deleteStatement)) {
            stmt.setString(1, book.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(BookRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    @Override
    public boolean updateBook(Book book) {
        String update = "UPDATE BOOK SET TITLE=?, AUTHOR=?, PUBLISHER=? WHERE ID=?";
        try (PreparedStatement stmt = conn.prepareStatement(update)) {
            stmt.setString(1, book.getTitle());
            stmt.setString(2, book.getAuthor());
            stmt.setString(3, book.getPublisher());
            stmt.setString(4, book.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(BookRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    @Override
    public boolean addBook(Book book) {
        // Usamos el execAction genérico del handler
        String qu = "INSERT INTO BOOK (id, title, author, publisher, isAvail) VALUES ("
                + "'" + book.getId() + "',"
                + "'" + book.getTitle() + "',"
                + "'" + book.getAuthor() + "',"
                + "'" + book.getPublisher() + "',"
                + "" + book.isAvailable() + "" 
                + ")";
        return dbHandler.execAction(qu);
    }

    @Override
    public List<Book> findAllBooks() {
        List<Book> list = new ArrayList<>();
        String qu = "SELECT * FROM BOOK";
        // Usamos el execQuery genérico del handler
        try (ResultSet rs = dbHandler.execQuery(qu)) {
            while (rs.next()) {
                list.add(new Book(
                        rs.getString("id"), 
                        rs.getString("title"), 
                        rs.getString("author"), 
                        rs.getString("publisher"), 
                        rs.getBoolean("isAvail")
                ));
            }
        } catch (SQLException ex) {
            Logger.getLogger(BookRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return list;
    }

    @Override
    public Book findBookById(String id) {
        String qu = "SELECT * FROM BOOK WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(qu)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Book(
                        rs.getString("id"), 
                        rs.getString("title"), 
                        rs.getString("author"), 
                        rs.getString("publisher"), 
                        rs.getBoolean("isAvail")
                );
            }
        } catch (SQLException ex) {
            Logger.getLogger(BookRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }
    
    @Override
    public boolean isBookAlreadyIssued(Book book) {
        String checkstmt = "SELECT COUNT(*) FROM ISSUE WHERE bookID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(checkstmt)) {
            stmt.setString(1, book.getId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                return (count > 0);
            }
        } catch (SQLException ex) {
            Logger.getLogger(BookRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }
}