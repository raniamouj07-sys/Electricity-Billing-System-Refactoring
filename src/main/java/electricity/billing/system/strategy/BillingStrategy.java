package electricity.billing.system.strategy;

import electricity.billing.system.model.TaxRates;

public interface BillingStrategy {
    int calculate(int units, TaxRates rates);
}