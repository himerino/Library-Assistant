package library.assistant.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 * SRP: Esta clase ahora tiene la ÚNICA RESPONSABILIDAD de:
 * 1. Manejar la conexión a la base de datos (Singleton).
 * 2. Ejecutar consultas SQL genéricas.
 * 3. Configurar las tablas iniciales.
 */
public final class DatabaseHandler {

    private static DatabaseHandler handler = null;
    private static final String DB_URL = "jdbc:derby:database;create=true";
    private static Connection conn = null;

    static {
        createConnection();
        // La configuración de tablas es parte de la responsabilidad de "manejar la DB"
        setupBookTable();
        setupMemberTable();
        setupIssueTable();
        setupUserTable();
    }

    private DatabaseHandler() {
        // Constructor privado
    }

    public static DatabaseHandler getInstance() {
        if (handler == null) {
            handler = new DatabaseHandler();
        }
        return handler;
    }

    // --- MÉTODOS PÚBLICOS DE RESPONSABILIDAD ÚNICA ---
    
    /**
     * Obtiene la conexión a la base de datos.
     * Usado por los repositorios para crear PreparedStatement.
     * @return la conexión a la DB
     */
    public Connection getConnection() {
        // Lanza una excepción si la conexión es nula
        if (conn == null) {
            throw new RuntimeException("Database connection is null. Failed to initialize.");
        }
        return conn;
    }

    /**
     * Ejecuta una consulta genérica (ej. SELECT)
     * @param query La consulta SQL
     * @return un ResultSet con los resultados
     */
    public ResultSet execQuery(String query) {
        ResultSet result;
        try (Statement stmt = conn.createStatement()) {
            result = stmt.executeQuery(query);
        } catch (SQLException ex) {
            System.out.println("Exception at execQuery:dataHandler" + ex.getLocalizedMessage());
            return null;
        }
        return result;
    }

    /**
     * Ejecuta una acción genérica (ej. INSERT, UPDATE, DELETE)
     * @param qu La consulta SQL de acción
     * @return true si fue exitosa, false si no
     */
    public boolean execAction(String qu) {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(qu);
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error:" + ex.getMessage(), "Error Occured", JOptionPane.ERROR_MESSAGE);
            System.out.println("Exception at execAction:dataHandler" + ex.getLocalizedMessage());
            return false;
        }
    }
    
    // --- MÉTODOS PRIVADOS DE CONFIGURACIÓN ---
    
    private static void createConnection() {
        try {
            Class.forName("org.apache.derby.jdbc.EmbeddedDriver").newInstance();
            conn = DriverManager.getConnection(DB_URL);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Cant load database", "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private static void setupBookTable() {
        String TABLE_NAME = "BOOK";
        try (Statement stmt = conn.createStatement()) {
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, TABLE_NAME.toUpperCase(), null);
            if (!tables.next()) {
                stmt.execute("CREATE TABLE " + TABLE_NAME + "("
                        + "	id varchar(200) primary key,\n"
                        + "	title varchar(200),\n"
                        + "	author varchar(200),\n"
                        + "	publisher varchar(200),\n"
                        + "	isAvail boolean default true"
                        + " )");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage() + " --- setupDatabase (Book)");
        }
    }

    private static void setupMemberTable() {
        String TABLE_NAME = "MEMBER";
        try (Statement stmt = conn.createStatement()) {
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, TABLE_NAME.toUpperCase(), null);
            if (!tables.next()) {
                stmt.execute("CREATE TABLE " + TABLE_NAME + "("
                        + "	id varchar(200) primary key,\n"
                        + "	name varchar(200),\n"
                        + "	mobile varchar(20),\n"
                        + "	email varchar(100)"
                        + " )");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage() + " --- setupDatabase (Member)");
        }
    }

    private static void setupIssueTable() {
        String TABLE_NAME = "ISSUE";
        try (Statement stmt = conn.createStatement()) {
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, TABLE_NAME.toUpperCase(), null);
            if (!tables.next()) {
                stmt.execute("CREATE TABLE " + TABLE_NAME + "("
                        + "	bookID varchar(200) primary key,\n"
                        + "	memberID varchar(200),\n"
                        + "	issueTime timestamp default CURRENT_TIMESTAMP,\n"
                        + "	renew_count integer default 0,\n"
                        + "	FOREIGN KEY (bookID) REFERENCES BOOK(id),\n"
                        + "	FOREIGN KEY (memberID) REFERENCES MEMBER(id)"
                        + " )");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage() + " --- setupDatabase (Issue)");
        }
    }

    private static void setupUserTable() {
        String TABLE_NAME = "USER";
        try (Statement stmt = conn.createStatement()) {
            DatabaseMetaData dbm = conn.getMetaData();
            ResultSet tables = dbm.getTables(null, null, TABLE_NAME.toUpperCase(), null);
            if (!tables.next()) {
                stmt.execute("CREATE TABLE " + TABLE_NAME + "("
                        + "	username varchar(200) primary key,\n"
                        + "	password varchar(200)"
                        + " )");
                // Añadir usuario admin por defecto
                stmt.execute("INSERT INTO USER VALUES ('admin', 'admin')");
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage() + " --- setupDatabase (User)");
        }
    }
}