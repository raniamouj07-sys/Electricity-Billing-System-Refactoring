package electricity.billing.system.after.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection  implements ConnectionProvider{

    private static final DatabaseConnection INSTANCE =
            new DatabaseConnection();

    private DatabaseConnection() {
    }

    public static DatabaseConnection getInstance() {
        return INSTANCE;
    }
    @Override
    public Connection getConnection() throws SQLException {

        String url = System.getenv().getOrDefault(
                "DB_URL",
                "jdbc:mysql://localhost:3306/Bill_system"
        );

        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || password == null) {
            throw new SQLException(
                    "Database credentials are not configured."
            );
        }

        return DriverManager.getConnection(
                url, username, password
        );
    }
}