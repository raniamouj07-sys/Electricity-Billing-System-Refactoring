package electricity.billing.system.repository;
import electricity.billing.system.Database.ConnectionProvider;
import electricity.billing.system.model.*;
import electricity.billing.system.model.BillType;
import electricity.billing.system.model.Meter;
import electricity.billing.system.model.MeterLocation;
import electricity.billing.system.model.MeterType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public final class MeterRepository {

    private final ConnectionProvider connectionProvider;

    public MeterRepository(
            ConnectionProvider connectionProvider) {

        this.connectionProvider =
                Objects.requireNonNull(connectionProvider);
    }

    public int createMeter(Meter meter) throws SQLException {

        String query = """
                INSERT INTO meter_info
                (meter_number, meter_location, meter_type,
                 phase_code, bill_type, Days)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {

            statement.setString(1, meter.getMeterNumber());
            statement.setString(2, meter.getMeterLocation().getValue());
            statement.setString(3, meter.getMeterType().getValue());
            statement.setString(4, meter.getPhaseCode());
            statement.setString(5, meter.getBillType().getValue());
            statement.setInt(6, meter.getBillingDays());

            return statement.executeUpdate();
        }
    }

    public Meter findByMeterNumber(
            String meterNumber) throws SQLException {

        String query = """
                SELECT meter_number, meter_location,
                       meter_type, phase_code, bill_type, Days
                FROM meter_info
                WHERE meter_number = ?
                """;

        try (
                Connection connection =
                        connectionProvider.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(query)
        ) {

            statement.setString(1, meterNumber);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Meter(
                            resultSet.getString("meter_number"),

                            MeterLocation.fromString(
                                    resultSet.getString("meter_location")
                            ),

                            MeterType.fromString(
                                    resultSet.getString("meter_type")
                            ),

                            resultSet.getString("phase_code"),

                            BillType.fromString(
                                    resultSet.getString("bill_type")
                            ),

                            resultSet.getInt("Days")
                    );
                }

                return null;
            }
        }
    }
}