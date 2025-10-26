package library.assistant.service;

// ... (otros imports de repositorio)
import library.assistant.repository.*;

// MODIFICADO: Imports para el Validador OCP
import java.util.List;
import java.util.ArrayList;
import library.assistant.service.rules.ValidationRule;
import library.assistant.service.rules.NotEmptyRule;
import library.assistant.service.rules.IdLengthRule;


public class ServiceLocator {

    // Instancias de Repositorio (de SRP)
    private static final BookRepository bookRepo = new BookRepositoryImpl();
    private static final MemberRepository memberRepo = new MemberRepositoryImpl();
    private static final IssueRepository issueRepo = new IssueRepositoryImpl();
    private static final UserRepository userRepo = new UserRepositoryImpl();

    // MODIFICADO: Instancia del Validador (OCP)
    private static final BookValidator bookValidator;

    /**
     * Bloque estático para "ensamblar" nuestras dependencias.
     * Este es el ÚNICO lugar que se modifica para añadir nuevas reglas.
     * Está ABIERTO A LA EXTENSIÓN.
     */
    static {
        // Crear la lista de reglas de validación
        List<ValidationRule> bookRules = new ArrayList<>();
        bookRules.add(new NotEmptyRule());
        bookRules.add(new IdLengthRule(3)); // <-- Punto de extensión

        // Inyectar la lista de reglas en el validador
        bookValidator = new BookValidator(bookRules);
    }

    // --- Getters para los Repositorios ---
    public static BookRepository getBookRepository() { return bookRepo; }
    public static MemberRepository getMemberRepository() { return memberRepo; }
    public static IssueRepository getIssueRepository() { return issueRepo; }
    public static UserRepository getUserRepository() { return userRepo; }

    /**
     * MODIFICADO: Getter para el Validador
     * @return La instancia única del validador de libros.
     */
    public static BookValidator getBookValidator() {
        return bookValidator;
    }
}