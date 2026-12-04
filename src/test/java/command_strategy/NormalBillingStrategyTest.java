package command_strategy;

import electricity.billing.system.after.model.TaxRates;
import electricity.billing.system.after.strategy.NormalBillingStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class NormalBillingStrategyTest {

    private final NormalBillingStrategy strategy = new NormalBillingStrategy();

    private final TaxRates rates = new TaxRates(5,100,50,20,10,30);

    @ParameterizedTest
    @CsvSource({"0,190", "1,195", "100,690", "200,1190"})
    void preservesLegacyFormula(int units, int expected) {
        assertEquals(expected, strategy.calculate(units,rates));
    }

    @Test
    void serviceTaxNotApplied() {
        assertEquals(690,
                strategy.calculate(100,
                        new TaxRates(
                                5,
                                100,
                                50,
                                999,
                                10,
                                30)
                ));
    }

    @Test
    void rejectsNegativeAndOverflow() {
        assertThrows(IllegalArgumentException.class, () -> strategy.calculate(-1,rates));
        assertThrows(IllegalArgumentException.class, () -> strategy.calculate(Integer.MAX_VALUE,rates));
    }
}
