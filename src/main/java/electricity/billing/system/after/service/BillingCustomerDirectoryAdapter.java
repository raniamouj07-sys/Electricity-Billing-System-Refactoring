package electricity.billing.system.after.service;

import electricity.billing.system.after.model.Customer;
import electricity.billing.system.after.model.Meter;
import electricity.billing.system.after.repository.CustomerRepository;
import electricity.billing.system.after.repository.MeterRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class BillingCustomerDirectoryAdapter
        implements BillingCustomerDirectory {

    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;

    public BillingCustomerDirectoryAdapter(
            CustomerRepository customerRepository,
            MeterRepository meterRepository) {

        this.customerRepository =
                Objects.requireNonNull(customerRepository);

        this.meterRepository =
                Objects.requireNonNull(meterRepository);
    }

    @Override
    public List<Customer> findAllCustomers() {
        try {
            return customerRepository.findAll();
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve customers", e);
        }
    }

    @Override
    public Optional<Customer> findCustomer(String meterNo) {
        try {
            return Optional.ofNullable(
                    customerRepository.findByMeterNumber(meterNo)
            );
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve customer: " + meterNo, e);
        }
    }

    @Override
    public Optional<Meter> findMeter(String meterNo) {
        try {
            return Optional.ofNullable(
                    meterRepository.findByMeterNumber(meterNo)
            );
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve meter: " + meterNo, e);
        }
    }

}
