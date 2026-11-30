package electricity.billing.system.after.repository;

import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CustomerRepository {

    private final ConnectionProvider connectionProvider;

    public CustomerRepository(
            ConnectionProvider connectionProvider) {

        this.connectionProvider =
                Objects.requireNonNull(connectionProvider);
    }

    public int createCustomer(
            Connection connection,
            Customer customer) throws SQLException {

        String query = """
                INSERT INTO new_customer
                (meter_no, name, address, city,
                 state, email, phone_no)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, customer.getMeterNumber());
            statement.setString(2, customer.getName());
            statement.setString(3, customer.getAddress());
            statement.setString(4, customer.getCity());
            statement.setString(5, customer.getState());
            statement.setString(6, customer.getEmail());
            statement.setString(7, customer.getPhoneNumber());

            return statement.executeUpdate();
        }
    }

    public Customer findByMeterNumber(
            String meterNumber) throws SQLException {

        String query = """
                SELECT meter_no, name, address, city,
                       state, email, phone_no
                FROM new_customer
                WHERE meter_no = ?
                """;

        try (Connection connection =
                        connectionProvider.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(query)) {
            statement.setString(1, meterNumber);
            try (ResultSet resultSet =
                         statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Customer(
                            resultSet.getString("meter_no"),
                            resultSet.getString("name"),
                            resultSet.getString("address"),
                            resultSet.getString("city"),
                            resultSet.getString("state"),
                            resultSet.getString("email"),
                            resultSet.getString("phone_no")
                    );
                }
                return null;
            }
        }
    }

    public List<Customer> findAll() throws SQLException {
        String query = """
                SELECT meter_no, name, address, city,
                       state, email, phone_no
                FROM new_customer
                """;
        List<Customer> customers = new ArrayList<>();

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                Customer customer = new Customer(
                        resultSet.getString("meter_no"),
                        resultSet.getString("name"),
                        resultSet.getString("address"),
                        resultSet.getString("city"),
                        resultSet.getString("state"),
                        resultSet.getString("email"),
                        resultSet.getString("phone_no")
                );

                customers.add(customer);
            }
        }

        return customers;
    }
    public List<Customer> searchCustomers(
            String meterNumber,
            String name) throws SQLException {

        String query = """
                SELECT meter_no, name, address, city,
                       state, email, phone_no
                FROM new_customer
                WHERE meter_no = ? AND name = ?
                """;

        List<Customer> customers = new ArrayList<>();

        try ( Connection connection =
                        connectionProvider.getConnection();
                PreparedStatement statement =
                        connection.prepareStatement(query)) {

            statement.setString(1, meterNumber);
            statement.setString(2, name);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Customer customer = new Customer(
                            resultSet.getString("meter_no"),
                            resultSet.getString("name"),
                            resultSet.getString("address"),
                            resultSet.getString("city"),
                            resultSet.getString("state"),
                            resultSet.getString("email"),
                            resultSet.getString("phone_no")
                    );

                    customers.add(customer);
                }
            }
        }

        return customers;
    }

    public int updateCustomer(Customer customer) throws SQLException {

        String query = """
                UPDATE new_customer
                SET address = ?, city = ?, state = ?,
                    email = ?, phone_no = ?
                WHERE meter_no = ?
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {

            statement.setString(1, customer.getAddress());
            statement.setString(2, customer.getCity());
            statement.setString(3, customer.getState());
            statement.setString(4, customer.getEmail());
            statement.setString(5, customer.getPhoneNumber());
            statement.setString(6, customer.getMeterNumber());

            return statement.executeUpdate();
        }
    }
}