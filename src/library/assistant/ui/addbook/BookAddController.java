package library.assistant.ui.addbook;

import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXTextField;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.AnchorPane;

// MODIFICADO: Imports para DIP/ISP/SRP/LSP
import library.assistant.ui.base.BaseController;
import library.assistant.ui.listbook.BookListController.Book;
import library.assistant.util.AlertMaker;
import library.assistant.repository.BookRepository; // <- Abstracción
import library.assistant.service.BookValidator;
import library.assistant.service.ServiceLocator;    // <- Inversor de Control

// Esta clase extiende BaseController (LSP) y aplica DIP
public class BookAddController extends BaseController implements Initializable {

    @FXML private JFXTextField title;
    @FXML private JFXTextField id;
    @FXML private JFXTextField author;
    @FXML private JFXTextField publisher;
    @FXML private JFXButton saveButton;
    @FXML private JFXButton cancelButton;
    @FXML private AnchorPane rootPane;

    // MODIFICADO: Depende de la ABSTRACCIÓN (Interfaz), no de la clase concreta. (DIP Parte 1)
    private BookRepository bookRepository;
    private BookValidator bookValidator; // (De OCP)

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // MODIFICADO: INVERSIÓN DE CONTROL (DIP Parte 2)
        // Ya NO hay 'DatabaseHandler.getInstance()'.
        // El ServiceLocator nos PROVEE la implementación concreta.
        this.bookRepository = ServiceLocator.getBookRepository();
        this.bookValidator = ServiceLocator.getBookValidator();
    }

    @FXML
    private void addBook(ActionEvent event) {
        String bookID = id.getText();
        String bookTitle = title.getText();
        String bookAuthor = author.getText();
        String bookPublisher = publisher.getText();

        // Validación (OCP)
        if (!bookValidator.validate(bookID, bookTitle, bookAuthor, bookPublisher)) {
            return;
        }

        Book book = new Book(bookID, bookTitle, bookAuthor, bookPublisher, true);

        // Persistencia (SRP)
        if (isInEditMode) { // 'isInEditMode' es heredado (LSP)
            handleUpdateBook(book, event);
            return;
        }

        // MODIFICADO: Usa la ABSTRACCIÓN (DIP Parte 3)
        if (bookRepository.addBook(book)) {
            AlertMaker.showSimpleAlert("Success", "Book added successfully");
            getStage(event).close(); // Método heredado (LSP)
        } else {
            AlertMaker.showErrorMessage("Failed", "Failed to add book");
        }
    }

    private void handleUpdateBook(Book book, ActionEvent event) {
        // MODIFICADO: Usa la ABSTRACCIÓN (DIP Parte 3)
        if (bookRepository.updateBook(book)) {
            AlertMaker.showSimpleAlert("Success", "Book updated successfully");
            getStage(event).close(); // Método heredado (LSP)
        } else {
            AlertMaker.showErrorMessage("Failed", "Failed to update book");
        }
    }

    // El método cancel() es heredado de BaseController (LSP)

    // Método de BaseController (LSP)
    @Override
    public void inflateUI(Object entity) {
        if (!(entity instanceof Book)) {
            throw new IllegalArgumentException("Tipo de entidad incorrecto: se esperaba Book.");
        }

        Book book = (Book) entity;
        title.setText(book.getTitle());
        id.setText(book.getId());
        author.setText(book.getAuthor());
        publisher.setText(book.getPublisher());
        id.setEditable(false);
        isInEditMode = true; // 'isInEditMode' es heredado (LSP)
    }
}