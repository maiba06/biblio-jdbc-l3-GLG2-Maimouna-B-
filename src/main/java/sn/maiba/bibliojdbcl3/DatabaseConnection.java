package sn.maiba.bibliojdbcl3;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL = System.getenv().getOrDefault(
            "BIBLIO_DB_URL",
            "jdbc:postgresql://localhost:5432/bibliojdbcl3"
    );
    private static final String USER = System.getenv().getOrDefault(
            "BIBLIO_DB_USER",
            "postgres"
    );
    private static final String PASSWORD = System.getenv().getOrDefault(
            "BIBLIO_DB_PASSWORD",
            "MOT_DE_PASSE"
    );

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}