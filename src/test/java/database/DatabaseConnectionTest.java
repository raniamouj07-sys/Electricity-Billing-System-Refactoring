package database;

import electricity.billing.system.after.Database.DatabaseConnection;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldReturnTheSameInstance() {

        DatabaseConnection first =
                DatabaseConnection.getInstance();

        DatabaseConnection second =
                DatabaseConnection.getInstance();

        assertNotNull(first);
        assertSame(first, second);
    }
}