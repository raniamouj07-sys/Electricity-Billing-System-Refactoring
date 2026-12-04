package model;

import electricity.billing.system.model.Customer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void shouldUpdateContactInformationWithoutMutatingOriginal() {

        Customer original = new Customer(
                "123456",
                "Customer",
                "Old Address",
                "Rabat",
                "Old State",
                "old@example.com",
                "0612345678"
        );

        Customer updated =
                original.withUpdatedContactInformation(
                        "New Address",
                        "Casablanca",
                        "New State",
                        "new@example.com",
                        "0698765432"
                );

        assertNotSame(original, updated);

        // Preserve customer identity
        assertEquals(original.getMeterNumber(),
                updated.getMeterNumber());

        assertEquals(original.getName(),
                updated.getName());

        // Verify updated information
        assertEquals("New Address", updated.getAddress());
        assertEquals("Casablanca", updated.getCity());
        assertEquals("New State", updated.getState());
        assertEquals("new@example.com", updated.getEmail());
        assertEquals("0698765432", updated.getPhoneNumber());

        // Verify original information remains unchanged
        assertEquals("Old Address", original.getAddress());
        assertEquals("Rabat", original.getCity());
        assertEquals("Old State", original.getState());
        assertEquals("old@example.com", original.getEmail());
        assertEquals("0612345678", original.getPhoneNumber());
    }

    @Test
    void shouldRejectNullMeterNumber() {
        assertThrows(
                NullPointerException.class,
                () -> new Customer(
                        null, "Customer", "Address",
                        "City", "State", "Email", "Phone"
                )
        );
    }

    @Test
    void shouldRejectNullName() {
        assertThrows(
                NullPointerException.class,
                () -> new Customer(
                        "123456", null, "Address",
                        "City", "State", "Email", "Phone"
                )
        );
    }
}