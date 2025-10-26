package library.assistant.repository;

import java.sql.ResultSet;

// ISP: Interfaz segregada solo para operaciones de Préstamos
public interface IssueRepository {
    boolean issueBook(String bookID, String memberID);
    boolean renewBook(String bookID);
    boolean submitBook(String bookID);
    ResultSet getIssueInfo(String bookID);
    int getBookIssueCount(String bookID);
}
