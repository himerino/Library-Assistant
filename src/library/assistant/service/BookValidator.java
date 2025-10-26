package library.assistant.service;

import java.util.List;
import library.assistant.service.rules.ValidationData;
import library.assistant.service.rules.ValidationRule;
import library.assistant.util.AlertMaker;

/**
 * SRP: Esta clase solo valida libros.
 * OCP: Esta clase está CERRADA a la modificación.
 * Recibe sus reglas (estrategias) desde fuera (DIP)
 * y no sabe ni cuántas ni cuáles son.
 */
public class BookValidator {
    
    private final List<ValidationRule> rules;

    /**
     * El constructor recibe la lista de reglas (Inyección de Dependencias).
     * @param rules La lista de estrategias de validación a ejecutar.
     */
    public BookValidator(List<ValidationRule> rules) {
        this.rules = rules;
    }

    /**
     * Ejecuta todas las reglas de validación sobre los datos.
     * Este método está CERRADO a la modificación.
     * @return true si todas las reglas pasan, false si alguna falla.
     */
    public boolean validate(String id, String title, String author, String publisher) {
        ValidationData data = new ValidationData(id, title, author, publisher);
        
        for (ValidationRule rule : rules) {
            if (!rule.isValid(data)) {
                AlertMaker.showErrorMessage("Error de Validación", rule.getErrorMessage());
                return false;
            }
        }
        return true;
    }
}