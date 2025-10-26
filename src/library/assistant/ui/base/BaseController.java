package library.assistant.ui.base;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * LSP: Esta es la clase base abstracta para los controladores de formularios.
 * Contiene el estado y comportamiento común (isInEditMode, cancel).
 * Define un contrato (inflateUI) que las subclases deben implementar.
 */
public abstract class BaseController {

    // 1. Estado común movido a la superclase
    protected Boolean isInEditMode = false;

    /**
     * 2. Comportamiento común movido a la superclase.
     * Este método FXML ahora es heredado por todas las subclases.
     */
    @FXML
    protected void cancel(ActionEvent event) {
        getStage(event).close();
    }

    /**
     * Método de ayuda genérico para obtener la ventana (Stage)
     * desde cualquier evento de un componente de UI.
     */
    protected Stage getStage(ActionEvent event) {
        return (Stage) ((Node) event.getSource()).getScene().getWindow();
    }

    /**
     * 3. Contrato abstracto (LSP).
     * Todas las subclases DEBEN implementar este método,
     * garantizando que son sustituibles.
     * * @param entity El objeto (ej. Book o Member) para poblar el formulario.
     */
    public abstract void inflateUI(Object entity);
}