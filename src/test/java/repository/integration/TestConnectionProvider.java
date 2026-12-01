package repository.integration;
import electricity.billing.system.after.Database.ConnectionProvider;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class TestConnectionProvider
        implements ConnectionProvider {// we want to test our Bill_system_test database not the Bill_sytem one!!!

    private static final String URL =
            "jdbc:mysql://localhost:3306/Bill_system_test";

    @Override
    public Connection getConnection() throws SQLException {

        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || password == null) {
            throw new SQLException(
                    "Test database credentials are missing."
            );
        }

        return DriverManager.getConnection(
                URL, username, password
        );
    }
}