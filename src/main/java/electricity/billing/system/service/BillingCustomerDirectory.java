package electricity.billing.system.service;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Customer;
import electricity.billing.system.model.Meter;

import java.util.*;

public interface BillingCustomerDirectory {
    List<Customer> findAllCustomers();
    Optional<Customer> findCustomer(String meterNo);
    Optional<Meter> findMeter(String meterNo);
}
