package electricity.billing.system.after.strategy;

import electricity.billing.system.after.model.TaxRates;

public interface BillingStrategy {
    int calculate(int units, TaxRates rates);
}