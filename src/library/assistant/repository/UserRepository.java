package library.assistant.repository;

import library.assistant.util.Preferences;

// ISP: Interfaz segregada solo para operaciones de Usuarios/Login
public interface UserRepository {
    boolean checkUser(String username, String password);
    // Las preferencias están ligadas al login/configuración
    void savePreferences(Preferences preferences);
    Preferences loadPreferences();
}