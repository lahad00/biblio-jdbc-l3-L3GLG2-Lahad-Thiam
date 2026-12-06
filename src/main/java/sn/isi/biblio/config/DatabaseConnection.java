package sn.isi.biblio.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Properties CONFIG = load();
    private DatabaseConnection() {}

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in == null) throw new IllegalStateException("Copiez db.properties.example vers db.properties.");
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONFIG.getProperty("db.url"), CONFIG.getProperty("db.user"), CONFIG.getProperty("db.password"));
    }
}
