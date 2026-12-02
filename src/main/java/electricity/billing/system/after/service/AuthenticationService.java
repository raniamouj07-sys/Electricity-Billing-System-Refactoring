package electricity.billing.system.after.service;
import electricity.billing.system.after.model.User;
import electricity.billing.system.after.model.UserType;
import electricity.billing.system.after.repository.UserRepository;

import java.sql.SQLException;
import java.util.Objects;

public final class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {

        this.userRepository =
                Objects.requireNonNull(userRepository);
    }

    public User login(String username,
                      String password,
                      UserType userType) throws SQLException {

        validateRequired(username, "Username");
        validateRequired(password, "Password");

        if (userType == null) {
            throw new IllegalArgumentException(
                    "User type is required."
            );
        }

        return userRepository.findByCredentials(
                username.trim(),
                password,
                userType
        );
    }

    public String findCustomerName(String meterNumber) throws SQLException {
        validateRequired(meterNumber, "Meter number");
        return userRepository.findNameByMeterNumber(
                meterNumber.trim()
        );
    }

    public boolean registerCustomer(String meterNumber, String username, String password) throws SQLException {

        validateRequired(meterNumber, "Meter number");
        validateRequired(username, "Username");
        validateRequired(password, "Password");
        int affectedRows = userRepository.registerCustomer(
                meterNumber.trim(),
                username.trim(),
                password
        );

        return registrationSucceeded(affectedRows);
    }

    public boolean registerAdmin(
            User authenticatedUser,
            String employeeId,
            String username,
            String name,
            String password) throws SQLException {

        if (authenticatedUser == null ||
                !authenticatedUser.isAdmin()) {

            throw new SecurityException(
                    "Only administrators can create admin accounts."
            );
        }

        validateRequired(employeeId, "Employee ID");
        validateRequired(username, "Username");
        validateRequired(name, "Name");
        validateRequired(password, "Password");

        int affectedRows = userRepository.createAdmin(
                employeeId.trim(),
                username.trim(),
                name.trim(),
                password
        );

        return registrationSucceeded(affectedRows);
    }

    private void validateRequired(// DRY, Extract Method and Fail Fast.
            String value, String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }
    }

    private boolean registrationSucceeded(
            int affectedRows) throws SQLException {

        if (affectedRows > 1) {
            throw new SQLException(
                    "Unexpected number of accounts affected."
            );
        }

        return affectedRows == 1;
    }
}
