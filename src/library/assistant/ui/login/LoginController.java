package library.assistant.ui.login;

import com.jfoenix.controls.JFXPasswordField;
import com.jfoenix.controls.JFXTextField;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

// MODIFICADO: Imports para ISP/DIP
import library.assistant.repository.UserRepository; // Importa la interfaz segregada
import library.assistant.service.ServiceLocator;    // Importa el Service Locator
import library.assistant.ui.main.MainController;
import library.assistant.util.Preferences;

public class LoginController implements Initializable {

    @FXML private JFXTextField username;
    @FXML private JFXPasswordField password;

    // MODIFICADO: Depende de la interfaz segregada (ISP), no de DatabaseHandler
    private UserRepository userRepository;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // MODIFICADO: DIP aplicado. Obtiene la dependencia del Service Locator.
        this.userRepository = ServiceLocator.getUserRepository();

        // Cargar preferencias usando la nueva interfaz
        Preferences prefs = userRepository.loadPreferences();
        // Asegúrate de manejar el caso donde las prefs podrían ser null inicialmente
        if (prefs != null) {
            username.setText(prefs.getUsername());
            password.setText(prefs.getPassword());
        } else {
            System.err.println("Preferences could not be loaded.");
            // Podrías inicializar con valores por defecto o mostrar un error
        }
    }

    @FXML
    private void handleLoginButtonAction(ActionEvent event) {
        String uname = username.getText();
        String pword = password.getText();

        // MODIFICADO: Llama al método de la interfaz segregada (ISP/DIP)
        if (userRepository.checkUser(uname, pword)) {
            // Guardar preferencias usando la nueva interfaz
            Preferences prefs = userRepository.loadPreferences();
            if (prefs == null) prefs = new Preferences(); // Asegurar que no sea null
            prefs.setUsername(uname);
            prefs.setPassword(pword); // ¡Recordatorio: no guardar contraseñas en texto plano!
            userRepository.savePreferences(prefs);

            closeStage();
            loadMain();
        } else {
            // Limpiar estilos anteriores antes de añadir nuevos
            username.getStyleClass().remove("wrong-credentials");
            password.getStyleClass().remove("wrong-credentials");
            // Añadir estilo de error
            username.getStyleClass().add("wrong-credentials");
            password.getStyleClass().add("wrong-credentials");
        }
    }

    @FXML
    private void handleCancelButtonAction(ActionEvent event) {
        System.exit(0);
    }

    private void closeStage() {
        ((Stage) username.getScene().getWindow()).close();
    }

    void loadMain() {
        try {
            Parent parent = FXMLLoader.load(getClass().getResource("/library/assistant/ui/main/main.fxml"));
            Stage stage = new Stage(StageStyle.DECORATED);
            stage.setTitle("Library Assistant");
            stage.setScene(new Scene(parent));
            stage.show();
        } catch (IOException ex) {
            Logger.getLogger(MainController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}