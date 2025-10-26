package library.assistant.repository;

import java.sql.ResultSet;
import java.util.List;
import library.assistant.ui.listbook.BookListController.Book;

// ISP: Interfaz segregada solo para operaciones de Libros
public interface BookRepository {
    ResultSet getBookData(String query);
    boolean deleteBook(Book book);
    boolean updateBook(Book book);
    boolean addBook(Book book);
    Book findBookById(String id);
    List<Book> findAllBooks();
    boolean isBookAlreadyIssued(Book book);
}

