package electricity.billing.system.after.repository;

import electricity.billing.system.after.model.*;
import java.util.*;

public interface BillingRepository {
    TaxRates getTaxRates();

    void save(Bill bill);

    Optional<Bill> findByMeterAndMonth(String meterNo, String month);

    List<Bill> findByMeterNo(String meterNo);

    List<Bill> findAll();

    boolean markAsPaid(String meterNo, String month);
}
