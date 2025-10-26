package library.assistant.service.rules;

import library.assistant.util.AlertMaker;

// OCP: Una regla concreta. El sistema está ABIERTO a más clases como esta.
public class NotEmptyRule implements ValidationRule {
    @Override
    public boolean isValid(ValidationData data) {
        return !data.getId().isEmpty() && 
               !data.getTitle().isEmpty() &&
               !data.getAuthor().isEmpty() &&
               !data.getPublisher().isEmpty();
    }

    @Override
    public String getErrorMessage() {
        return "Todos los campos deben estar llenos.";
    }
}
