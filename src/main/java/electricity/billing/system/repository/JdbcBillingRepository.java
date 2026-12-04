package electricity.billing.system.repository;

import electricity.billing.system.Database.ConnectionProvider;
import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillStatus;
import electricity.billing.system.model.BillingMonth;
import electricity.billing.system.model.TaxRates;

import java.sql.*;
import java.util.*;

public final class JdbcBillingRepository implements BillingRepository {
    private static final String COLUMNS = "meter_no, month, unit, total_bill, status";
    private final ConnectionProvider connections;

    public JdbcBillingRepository(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(connections);
    }

    private static int requiredInt(ResultSet rs, String name) throws SQLException {
        int value = rs.getInt(name);

        if (rs.wasNull())
            throw new BillingDataException("Missing value in " + name);

        return value;
    }

    @Override
    public TaxRates getTaxRates() {
        String sql = "SELECT cost_per_unit, meter_rent, service_charge, service_tax, swacch_bharat, fixed_tax FROM tax";

        try (Connection c = connections.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next())
                throw new BillingDataException("Tax rates are not configured.");

            TaxRates rates = new TaxRates(requiredInt(rs,"cost_per_unit"),
                                                        requiredInt(rs,"meter_rent"),
                                                        requiredInt(rs,"service_charge"),
                                                        requiredInt(rs,"service_tax"),
                                                        requiredInt(rs,"swacch_bharat"),
                                                        requiredInt(rs,"fixed_tax"));

            if (rs.next())
                throw new BillingDataException("Expected exactly one tax row.");

            return rates;

        } catch (SQLException | IllegalArgumentException e) {
            throw new BillingDataException("Cannot read tax rates.", e);
        }
    }
    @Override
    public void save(Bill bill) {
        Objects.requireNonNull(bill);

        if (findByMeterAndMonth(bill.getMeterNo(), bill.getMonth()).isPresent())
            throw new DuplicateBillException();

        String sql = "INSERT INTO bill (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?)";

        try (Connection c = connections.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1,bill.getMeterNo());
            ps.setString(2,bill.getMonth());
            ps.setInt(3,bill.getUnit());
            ps.setInt(4,bill.getTotalBill());
            ps.setString(5,bill.getStatus().getValue());

            if (ps.executeUpdate() != 1)
                throw new BillingDataException("Bill was not inserted.");

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new DuplicateBillException();

            throw new BillingDataException("Cannot save bill.",e);
        }
    }

    @Override
    public Optional<Bill> findByMeterAndMonth(String meterNo, String month) {
        List<Bill> bills = query(" WHERE meter_no = ? AND month = ?",
                                        meterNo,
                                        BillingMonth.normalize(month));
        if (bills.size() > 1)
            throw new BillingDataException("Duplicate stored bills: resolve database records first.");

        return bills.stream().findFirst();
    }

    @Override
    public List<Bill> findByMeterNo(String meterNo) {
        return query(" WHERE meter_no = ?", meterNo);
    }

    @Override
    public List<Bill> findAll() {
        return query("");
    }

    private List<Bill> query(String where, String... args) {
        String sql = "SELECT " + COLUMNS + " FROM bill" + where + " ORDER BY meter_no, month";

        try (Connection c = connections.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i=0; i<args.length; i++)
                ps.setString(i+1,args[i]);

            try (ResultSet rs = ps.executeQuery()) {
                List<Bill> result = new ArrayList<>();
                while (rs.next())
                    result.add(new Bill(rs.getString("meter_no"),
                                rs.getString("month"),
                                requiredInt(rs,"unit"),
                                requiredInt(rs,"total_bill"),
                                BillStatus.fromString(rs.getString("status")
                                )
                    ));

                return List.copyOf(result);
            }
        } catch (SQLException | IllegalArgumentException | NullPointerException e) {
            throw new BillingDataException("Cannot retrieve bills.",e);
        }
    }

    @Override
    public boolean markAsPaid(String meterNo, String month) {

        String normalized = BillingMonth.normalize(month);

        // Detect legacy duplicates even when one is already paid.
        if (findByMeterAndMonth(meterNo, normalized).isEmpty())
            return false;

        String sql = "UPDATE bill SET status = ? WHERE meter_no = ? AND month = ? AND status IN (?, ?)";

        try (Connection c = connections.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1,"Paid");
                ps.setString(2,meterNo);
                ps.setString(3,normalized);
                ps.setString(4,"Not Paid");
                ps.setString(5,"Unpaid");

                int count = ps.executeUpdate();

                if (count > 1)
                    throw new BillingDataException("Multiple bills matched; payment cancelled.");

                c.commit();
                return count == 1;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException rollback) {
                    e.addSuppressed(rollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new BillingDataException("Cannot update payment status.",e);
        }
    }
}
