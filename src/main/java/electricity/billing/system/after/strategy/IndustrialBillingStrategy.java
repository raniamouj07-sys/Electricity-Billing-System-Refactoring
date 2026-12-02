package electricity.billing.system.after.strategy;

import electricity.billing.system.after.model.TaxRates;
import java.util.Objects;

public final class IndustrialBillingStrategy implements BillingStrategy {

    @Override public int calculate(int units, TaxRates rates) {
        if (units < 0)
            throw new IllegalArgumentException("Units must be nonnegative.");

        Objects.requireNonNull(rates);

        // Preserve legacy formula: serviceTax is not applied.
        long total = (long) units * rates.costPerUnit()
                + rates.meterRent()
                + rates.serviceCharge()
                + rates.swacchBharat()
                + rates.fixedTax();



        if (total > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Total exceeds database INT capacity.");

        return (int) total;
    }
}