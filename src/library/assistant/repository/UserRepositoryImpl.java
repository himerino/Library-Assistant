package library.assistant.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import library.assistant.database.DatabaseHandler;
import library.assistant.util.Preferences;

// SRP: Implementación CONCRETA solo para Usuarios
public class UserRepositoryImpl implements UserRepository {
    
    private final DatabaseHandler dbHandler;
    private final Connection conn;

    public UserRepositoryImpl() {
        this.dbHandler = DatabaseHandler.getInstance();
        this.conn = dbHandler.getConnection();
    }
    
    @Override
    public boolean checkUser(String username, String password) {
         String check = "SELECT * FROM USER WHERE username = ? AND password = ?";
         try (PreparedStatement stmt = conn.prepareStatement(check)) {
            stmt.setString(1, username);
            stmt.setString(2, password); // NOTA: Las contraseñas deben estar hasheadas
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException ex) {
            Logger.getLogger(UserRepositoryImpl.class.getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public void savePreferences(Preferences preferences) {
        // La lógica original está en Preferences.writePreferenceToFile()
        Preferences.writePreferenceToFile(preferences);
    }

    @Override
    public Preferences loadPreferences() {
        // La lógica original está en Preferences.getPreferences()
        return Preferences.getPreferences();
    }
}