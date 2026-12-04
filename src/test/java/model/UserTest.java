package model;

import electricity.billing.system.model.User;
import electricity.billing.system.model.UserType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldRecognizeAdminRole() {
        User user = new User(
                "123456", "admin01", "Admin",
                UserType.ADMIN
        );

        assertTrue(user.isAdmin());
        assertFalse(user.isCustomer());
    }

    @Test
    void shouldRecognizeCustomerRole() {
        User user = new User(
                "123456", "customer01", "Customer",
                UserType.CUSTOMER
        );

        assertTrue(user.isCustomer());
        assertFalse(user.isAdmin());
    }

    @Test
    void shouldRejectNullUserType() {
        assertThrows(
                NullPointerException.class,
                () -> new User(
                        "123456", "user01", "User", null
                )
        );
    }
}