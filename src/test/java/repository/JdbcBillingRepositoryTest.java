package repository;

import electricity.billing.system.Database.ConnectionProvider;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillStatus;
import electricity.billing.system.model.TaxRates;
import electricity.billing.system.repository.DuplicateBillException;
import electricity.billing.system.repository.JdbcBillingRepository;
import org.junit.jupiter.api.*;
import java.sql.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@Tag("integration")
class JdbcBillingRepositoryTest {
    private ConnectionProvider provider;
    private JdbcBillingRepository repo;
    private final String meter = "TEST-" + UUID.randomUUID();

    @BeforeEach
    void setup() {
        String url=System.getenv("TEST_DB_URL"),
                user=System.getenv("TEST_DB_USER"),
                password=System.getenv("TEST_DB_PASSWORD");

        assumeTrue(url!=null && user!=null && password!=null,
                "Configure test database environment variables to run JDBC tests.");

        assertTrue(url.matches("jdbc:mysql://[^/]+/Bill_system_test(?:\\?.*)?"),"Use only Bill_system_test.");

        provider=()->DriverManager.getConnection(url,user,password);
        repo=new JdbcBillingRepository(provider);
    }

    @AfterEach
    void cleanup() throws SQLException {
        if(provider==null)
            return;

        try(Connection c=provider.getConnection();
            PreparedStatement ps=c.prepareStatement("DELETE FROM bill WHERE meter_no = ?"))
        {
            ps.setString(1,meter); ps.executeUpdate();
        }
    }

    @Test
    void readConfiguredTaxRates() {

        assertEquals(new TaxRates(
                        5,
                        100,
                        50,
                        20,
                        10,
                        30),
                repo.getTaxRates());
    }

    @Test
    void insertRetrieveAndPay() {
        assertTrue(repo.findByMeterAndMonth(meter,"January").isEmpty());

        repo.save(new Bill(meter,"January",100,690, BillStatus.UNPAID));

        Bill b=repo.findByMeterAndMonth(meter,"January").orElseThrow();

        assertEquals(690,b.getTotalBill());
        assertEquals(100,b.getUnit());
        assertEquals(BillStatus.UNPAID,b.getStatus());

        assertEquals(1,repo.findByMeterNo(meter).size());
        assertTrue(repo.findAll().stream().anyMatch(x->x.getMeterNo().equals(meter)));

        assertThrows(DuplicateBillException.class,()->repo.save(b));

        assertTrue(repo.markAsPaid(meter,"January"));
        assertFalse(repo.markAsPaid(meter,"January"));

        assertEquals(BillStatus.PAID,repo.findByMeterAndMonth(meter,"January").orElseThrow().getStatus());

        assertFalse(repo.markAsPaid(meter,"February"));
    }

    @Test
    void legacySpellingAndPreparedStatement() throws SQLException {

        try(Connection c=provider.getConnection();
            PreparedStatement ps=c.prepareStatement("INSERT INTO bill (meter_no,month,unit,total_bill,status) VALUES (?, 'January', 0, 190, 'Not Paid')"))
        {
            ps.setString(1,meter);
            ps.executeUpdate();
        }

        assertEquals(BillStatus.UNPAID,repo.findByMeterAndMonth(meter,"January").orElseThrow().getStatus());

        assertTrue(repo.findByMeterNo("' OR 1=1 --").isEmpty());
    }
}
