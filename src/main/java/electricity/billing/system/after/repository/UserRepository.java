package electricity.billing.system.after.repository;

import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public final class UserRepository {

    private final ConnectionProvider connectionProvider;

    public UserRepository(ConnectionProvider connectionProvider) {// DIP and OCP principles respected (if we want to add new types of connections and not making the main high level classes depend on the low level)
        this.connectionProvider =
                Objects.requireNonNull(connectionProvider);
    }

    public User findByCredentials(
            String username,
            String password,
            UserType userType) throws SQLException {//no need to catch not the priority of this class but the users of this class
        // using preparedStatements are useful avoids SQL injections
        String query = """
                SELECT meter_no, username, name, usertype
                FROM Signup
                WHERE username = ?
                AND password = ?
                AND usertype = ?
                """;
        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(3, toDatabaseRole(userType));
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getString("meter_no"),
                            resultSet.getString("username"),
                            resultSet.getString("name"),
                            UserType.fromString(
                                    resultSet.getString("usertype")
                            )
                    );
                }
                return null;
            }
        }
    }

    public String findNameByMeterNumber(
            String meterNumber) throws SQLException {// same here we dont catch

        String query = """
                SELECT name FROM Signup
                WHERE meter_no = ?
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {
            statement.setString(1, meterNumber);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getString("name");
                }

                return null;
            }
        }
    }

    public int createAdmin(
            String employeeId,
            String username,
            String name,
            String password) throws SQLException {

        String query = """
                INSERT INTO Signup
                (meter_no, username, name, password, usertype)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {
            statement.setString(1, employeeId);
            statement.setString(2, username);
            statement.setString(3, name);
            statement.setString(4, password);
            statement.setString(
                    5, toDatabaseRole(UserType.ADMIN)
            );

            return statement.executeUpdate();//returning the number of affected rows allows the service to verify whether the expected operation occurred
        }
    }

    public int registerCustomer(
            String meterNumber,
            String username,
            String password) throws SQLException {

        String query = """
                UPDATE Signup
                SET username = ?, password = ?, usertype = ?
                WHERE meter_no = ?
                AND username = ''
                AND password = ''
                AND usertype = ''
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setString(
                    3, toDatabaseRole(UserType.CUSTOMER)
            );
            statement.setString(4, meterNumber);

            return statement.executeUpdate();
        }
    }

    public int createCustomerAccount(
            Connection connection,
            String meterNumber,
            String name) throws SQLException {

        String query = """
                INSERT INTO Signup
                (meter_no, username, name, password, usertype)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (
                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {
            statement.setString(1, meterNumber);
            statement.setString(2, "");
            statement.setString(3, name);
            statement.setString(4, "");
            statement.setString(5, "");

            return statement.executeUpdate();
        }
    }

    private String toDatabaseRole(UserType userType) {//again because the database hold Admin not ADMIN the enums values

        switch (userType) {
            case ADMIN:
                return "Admin";

            case CUSTOMER:
                return "Customer";

            default:
                throw new IllegalArgumentException(
                        "Invalid user type"
                );
        }
    }
}