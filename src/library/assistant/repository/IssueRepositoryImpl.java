package library.assistant.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import library.assistant.database.DatabaseHandler;

// SRP: Implementación CONCRETA solo para Préstamos
public class IssueRepositoryImpl implements IssueRepository {
    
    private final DatabaseHandler dbHandler;
    private final Connection conn;

    public IssueRepositoryImpl() {
        this.dbHandler = DatabaseHandler.getInstance();
        this.conn = dbHandler.getConnection();
    }
    
    @Override
    public boolean issueBook(String bookID, String memberID) {
        try {
            // Verificar disponibilidad del libro
            String checkBook = "SELECT * FROM BOOK WHERE ID = ? AND isAvail = true";
            PreparedStatement stmtBook = conn.prepareStatement(checkBook);
            stmtBook.setString(1, bookID);
            ResultSet rsBook = stmtBook.executeQuery();
            if (!rsBook.next()) {
                System.out.println("Book is not available or doesn't exist.");
                return false;
            }
            
            // Verificar existencia del miembro
            String checkMember = "SELECT * FROM MEMBER WHERE ID = ?";
            PreparedStatement stmtMember = conn.prepareStatement(checkMember);
            stmtMember.setString(1, memberID);
            if (!stmtMember.executeQuery().next()) {
                System.out.println("Member doesn't exist.");
                return false;
            }
            
            // Operaciones de transacción
            String issue = "INSERT INTO ISSUE(bookID, memberID) VALUES (?, ?)";
            PreparedStatement stmtIssue = conn.prepareStatement(issue);
            stmtIssue.setString(1, bookID);
            stmtIssue.setString(2, memberID);
            
            String updateBook = "UPDATE BOOK SET isAvail = false WHERE ID = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(updateBook);
            stmtUpdate.setString(1, bookID);
            
            // Iniciar transacción
            conn.setAutoCommit(false);
            stmtIssue.executeUpdate();
            stmtUpdate.executeUpdate();
            conn.commit(); // Confirmar transacción
            
            return true;
        } catch (SQLException ex) {
            try {
                conn.rollback(); // Revertir en caso de error
            } catch (SQLException e) {
                 Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, e);
            }
            Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } finally {
             try {
                conn.setAutoCommit(true); // Restaurar auto-commit
            } catch (SQLException ex) {
                 Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
    @Override
    public boolean renewBook(String bookID) {
         String update = "UPDATE ISSUE SET issueTime = CURRENT_TIMESTAMP, renew_count = renew_count + 1 WHERE bookID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(update)) {
            stmt.setString(1, bookID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    @Override
    public boolean submitBook(String bookID) {
         try {
            String deleteIssue = "DELETE FROM ISSUE WHERE bookID = ?";
            PreparedStatement stmtIssue = conn.prepareStatement(deleteIssue);
            stmtIssue.setString(1, bookID);
            
            String updateBook = "UPDATE BOOK SET isAvail = true WHERE ID = ?";
            PreparedStatement stmtUpdate = conn.prepareStatement(updateBook);
            stmtUpdate.setString(1, bookID);
            
            // Transacción
            conn.setAutoCommit(false);
            stmtIssue.executeUpdate();
            stmtUpdate.executeUpdate();
            conn.commit();
            
            return true;
        } catch (SQLException ex) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                 Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, e);
            }
            Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } finally {
             try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                 Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }
    
    @Override
    public ResultSet getIssueInfo(String bookID) {
        String qu = "SELECT * FROM ISSUE WHERE bookID = ?";
        try (PreparedStatement stmt = conn.prepareStatement(qu)) {
            stmt.setString(1, bookID);
            return stmt.executeQuery();
        } catch (SQLException ex) {
            Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    @Override
    public int getBookIssueCount(String bookID) {
        int count = 0;
        String qu = "SELECT COUNT(*) FROM ISSUE WHERE bookID = ?";
         try (PreparedStatement stmt = conn.prepareStatement(qu)) {
            stmt.setString(1, bookID);
            ResultSet rs = stmt.executeQuery();
            if(rs.next()) {
                count = rs.getInt(1);
            }
        } catch (SQLException ex) {
            Logger.getLogger(IssueRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return count;
    }
}