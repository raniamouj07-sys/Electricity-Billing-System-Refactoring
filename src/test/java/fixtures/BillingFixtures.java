package fixtures;

import electricity.billing.system.model.*;
import electricity.billing.system.repository.BillingRepository;
import electricity.billing.system.repository.DuplicateBillException;
import electricity.billing.system.service.BillingCustomerDirectory;
import java.util.*;

/** Test-only fake implementations; never use these in production. */
public final class BillingFixtures {
    public static final TaxRates RATES = new TaxRates(5,100,50,20,10,30);
    public static final User ADMIN = new User(null,"admin","Admin",UserType.ADMIN);
    public static final User A = new User("M1","a","Alice",UserType.CUSTOMER);
    public static final User B = new User("M2","b","Bob",UserType.CUSTOMER);

    public static final class MemoryBills implements BillingRepository {
        private final List<Bill> data = new ArrayList<>();
        public TaxRates getTaxRates() { return RATES; }

        public synchronized void save(Bill b) {
            if (findByMeterAndMonth(b.getMeterNo(),b.getMonth()).isPresent()) throw new DuplicateBillException();
            data.add(b);
        }

        public synchronized Optional<Bill> findByMeterAndMonth(String m,String p) {
            return data.stream().filter(b -> b.getMeterNo().equals(m) && b.getMonth().equals(BillingMonth.normalize(p))).findFirst();
        }

        public synchronized List<Bill> findByMeterNo(String m) { return data.stream().filter(b -> b.getMeterNo().equals(m)).toList(); }

        public synchronized List<Bill> findAll() { return List.copyOf(data); }

        public synchronized boolean markAsPaid(String m,String p) {

            Optional<Bill> found = findByMeterAndMonth(m,p);
            if (found.isEmpty() || found.get().getStatus()== BillStatus.PAID) return false;
            Bill b=found.get(); data.remove(b); data.add(new Bill(m,p,b.getUnit(),b.getTotalBill(),BillStatus.PAID)); return true;
        }
    }


    public static final class Directory implements BillingCustomerDirectory {

        public List<Customer> findAllCustomers() { return List.of(customer("M1","Alice"),customer("M2","Bob")); }

        private Customer customer(String m,String name) { return new Customer(m,name,"1 Main Street","City","State",name+"@example.test","000"); }

        public Optional<Customer> findCustomer(String m) { return findAllCustomers().stream().filter(c -> c.getMeterNumber().equals(m)).findFirst(); }

        public Optional<Meter> findMeter(String m) {
            return findCustomer(m).map(c -> new Meter(m, MeterLocation.INSIDE,MeterType.ELECTRIC,"011",m.equals("M1")?BillType.NORMAL:BillType.INDUSTRIAL));
        }

    }
}
