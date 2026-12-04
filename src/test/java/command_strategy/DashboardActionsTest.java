package command_strategy;

import electricity.billing.system.command.CalculateBillCommand;
import electricity.billing.system.command.DashboardActions;
import electricity.billing.system.command.GenerateBillCommand;
import electricity.billing.system.command.PayBillCommand;
import org.junit.jupiter.api.Test;
import java.util.*;
import static fixtures.BillingFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class DashboardActionsTest {
    @Test
    void commandsNavigateToCorrectFiles() {
        List<String> visited=new ArrayList<>();
        new CalculateBillCommand(visited::add).execute();
        new GenerateBillCommand(visited::add).execute();
        new PayBillCommand(visited::add).execute();

        assertEquals(List.of("calculate-bill.fxml","generate-bill.fxml","pay-bill.fxml"),visited);
    }
    @Test
    void adminAndCustomerCommandsAreSeparated() {
        List<String> visited=new ArrayList<>();
        DashboardActions admin=new DashboardActions(ADMIN,visited::add,Map.of(
                "New Customer",
                ()->visited.add("customer")),
                ()->visited.add("logout"));

        admin.execute("Calculate Bill");
        admin.execute("New Customer");
        admin.execute("Logout");

        assertEquals(List.of("calculate-bill.fxml","customer","logout"),visited);
        assertThrows(SecurityException.class,()->admin.execute("Pay Bill"));
        DashboardActions customer=new DashboardActions(A,visited::add,Map.of(),()->{});
        assertTrue(customer.labels().containsAll(List.of("Generate Bill","Pay Bill","Bill Details")));
        assertFalse(customer.labels().contains("Calculate Bill"));
        assertThrows(SecurityException.class,()->customer.execute("Deposit Details"));
    }
}
