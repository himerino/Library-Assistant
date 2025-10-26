package library.assistant.service.rules;

// DTO (Data Transfer Object) para pasar datos a las reglas de validación
public class ValidationData {
    private String id;
    private String title;
    private String author;
    private String publisher;

    public ValidationData(String id, String title, String author, String publisher) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
    }

    // Getters para que las reglas accedan a los datos
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getPublisher() { return publisher; }
}