package electricity.billing.system.after.service;

import electricity.billing.system.after.Database.ConnectionProvider;
import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.repository.CustomerRepository;
import electricity.billing.system.after.repository.UserRepository;
import electricity.billing.system.after.repository.MeterRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public final class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final MeterRepository meterRepository;
    private final ConnectionProvider connectionProvider;

    private final Random random = new Random();

    public CustomerService(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            MeterRepository meterRepository,
            ConnectionProvider connectionProvider) {

        this.customerRepository =
                Objects.requireNonNull(customerRepository);

        this.userRepository =
                Objects.requireNonNull(userRepository);

        this.meterRepository =
                Objects.requireNonNull(meterRepository);

        this.connectionProvider =
                Objects.requireNonNull(connectionProvider);
    }
    public String generateAvailableMeterNumber()
            throws SQLException {

        for (int attempt = 0; attempt < 100; attempt++) {

            String meterNumber = String.valueOf(
                    100000 + random.nextInt(900000)
            );

            if (customerRepository.findByMeterNumber(meterNumber) == null
                    && userRepository.findNameByMeterNumber(meterNumber) == null
                    && meterRepository.findByMeterNumber(meterNumber) == null) {

                return meterNumber;
            }
        }

        throw new SQLException(
                "Unable to generate an available meter number."
        );
    }

    public void createCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);

        if (customerRepository.findByMeterNumber(
                customer.getMeterNumber()) != null) {

            throw new IllegalArgumentException(
                    "A customer with this meter number already exists."
            );
        }

        if (userRepository.findNameByMeterNumber(
                customer.getMeterNumber()) != null) {

            throw new IllegalArgumentException(
                    "An account with this meter number already exists."
            );
        }

        if (meterRepository.findByMeterNumber(
                customer.getMeterNumber()) != null) {

            throw new IllegalArgumentException(
                    "This meter number is already registered."
            );
        }

        try (Connection connection =
                     connectionProvider.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int customerRows =
                        customerRepository.createCustomer(
                                connection, customer
                        );

                if (customerRows != 1) {
                    throw new SQLException(
                            "Customer creation failed."
                    );
                }

                int accountRows =
                        userRepository.createCustomerAccount(
                                connection,
                                customer.getMeterNumber(),
                                customer.getName()
                        );

                if (accountRows != 1) {
                    throw new SQLException(
                            "Customer account initialization failed."
                    );
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }
        }
    }
    public Customer findByMeterNumber(
            String meterNumber) throws SQLException {

        validateRequired(meterNumber, "Meter number");

        return customerRepository.findByMeterNumber(
                meterNumber.trim()
        );
    }

    public List<Customer> findAllCustomers()
            throws SQLException {

        return customerRepository.findAll();
    }

    public List<Customer> searchCustomers(
            String meterNumber,
            String name) throws SQLException {

        validateRequired(meterNumber, "Meter number");
        validateRequired(name, "Name");

        return customerRepository.searchCustomers(
                meterNumber.trim(),
                name.trim()
        );
    }

    public boolean updateCustomer(Customer customer)
            throws SQLException {

        validateCustomer(customer);

        int affectedRows =
                customerRepository.updateCustomer(customer);

        if (affectedRows > 1) {
            throw new SQLException(
                    "Unexpected number of customers updated."
            );
        }

        return affectedRows == 1;
    }

    public boolean registerMeter(Meter meter)
            throws SQLException {

        if (meter == null) {
            throw new IllegalArgumentException(
                    "Meter is required."
            );
        }

        validateRequired(
                meter.getMeterNumber(), "Meter number"
        );

        Customer customer =
                customerRepository.findByMeterNumber(
                        meter.getMeterNumber()
                );

        if (customer == null) {
            throw new IllegalArgumentException(
                    "No customer exists for this meter number."
            );
        }

        Meter existingMeter =
                meterRepository.findByMeterNumber(
                        meter.getMeterNumber()
                );

        if (existingMeter != null) {
            throw new IllegalArgumentException(
                    "This meter is already registered."
            );
        }

        int affectedRows =
                meterRepository.createMeter(meter);

        if (affectedRows > 1) {
            throw new SQLException(
                    "Unexpected number of meters inserted."
            );
        }

        return affectedRows == 1;
    }

    public Meter findMeter(String meterNumber)
            throws SQLException {

        validateRequired(meterNumber, "Meter number");

        return meterRepository.findByMeterNumber(
                meterNumber.trim()
        );
    }

    private void validateCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer is required."
            );
        }

        validateRequired(
                customer.getMeterNumber(), "Meter number"
        );

        validateRequired(customer.getName(), "Name");
        validateRequired(customer.getAddress(), "Address");
        validateRequired(customer.getCity(), "City");
        validateRequired(customer.getState(), "State");
        validateRequired(customer.getEmail(), "Email");
        validateRequired(
                customer.getPhoneNumber(), "Phone number"
        );

        if (!customer.getEmail().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Invalid email address."
            );
        }

        if (!customer.getPhoneNumber().matches(
                "\\+?[0-9]{7,15}")) {

            throw new IllegalArgumentException(
                    "Invalid phone number."
            );
        }
    }

    private void validateRequired(
            String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }
    }
}