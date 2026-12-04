package electricity.billing.system.repository;

import electricity.billing.system.model.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.TaxRates;

import java.util.*;

public interface BillingRepository {
    TaxRates getTaxRates();

    void save(Bill bill);

    Optional<Bill> findByMeterAndMonth(String meterNo, String month);

    List<Bill> findByMeterNo(String meterNo);

    List<Bill> findAll();

    boolean markAsPaid(String meterNo, String month);
}
