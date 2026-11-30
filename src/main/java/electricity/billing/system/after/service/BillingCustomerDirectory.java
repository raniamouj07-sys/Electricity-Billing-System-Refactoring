package electricity.billing.system.after.service;

import electricity.billing.system.after.model.*;
import java.util.*;

public interface BillingCustomerDirectory {
    List<Customer> findAllCustomers();
    Optional<Customer> findCustomer(String meterNo);
    Optional<Meter> findMeter(String meterNo);
}
