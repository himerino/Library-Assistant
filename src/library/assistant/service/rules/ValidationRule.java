package library.assistant.service.rules;

// OCP: La abstracción de la "regla".
// El sistema estará cerrado a esta interfaz.
public interface ValidationRule {
    
    /**
     * Comprueba si los datos pasados son válidos según esta regla.
     * @param data El DTO con la información del libro.
     * @return true si es válido, false si no.
     */
    boolean isValid(ValidationData data);
    
    /**
     * @return El mensaje de error a mostrar si la regla falla.
     */
    String getErrorMessage();
}