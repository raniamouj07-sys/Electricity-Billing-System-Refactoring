package electricity.billing.system.after.model;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

public final class BillingMonth {

    private BillingMonth() {}

    public static String normalize(String value) {
        if (value != null)
            for (String month : values())
                if (month.equalsIgnoreCase(value.trim()))
                    return month;

        throw new IllegalArgumentException("Select a valid month.");
    }

    public static List<String> values() {
        return Arrays.stream(Month.values()).map(m -> m.getDisplayName(TextStyle.FULL, Locale.ENGLISH)).toList();
    }
}
