package electricity.billing.system.after.command;

import electricity.billing.system.after.model.User;
import java.util.*;
import java.util.function.Consumer;

/** Role-based command registry, independently testable without JavaFX. */
public final class DashboardActions {
    private final Map<String,Command> actions = new LinkedHashMap<>();

    public DashboardActions(User user, Consumer<String> navigate, Map<String,Command> member1, Command logout) {
        Objects.requireNonNull(user);
        Objects.requireNonNull(member1);

        if (user.isAdmin()) {
            include(member1,"New Customer");
            include(member1,"Customer Details");
            actions.put("Calculate Bill",new CalculateBillCommand(navigate));
            actions.put("Deposit Details",new NavigationCommand(navigate,"deposit-details.fxml"));
        }
        else if (user.isCustomer()) {
            actions.put("Generate Bill",new GenerateBillCommand(navigate));
            actions.put("Pay Bill",new PayBillCommand(navigate));
            actions.put("Bill Details",new NavigationCommand(navigate,"bill-details.fxml"));
            include(member1,"View Information");
            include(member1,"Update Information");
        }
        else
            throw new SecurityException("Unknown role.");

        actions.put("Notepad",() -> launch("notepad.exe"));
        actions.put("Calculator",() -> launch("calc.exe"));
        actions.put("Logout",Objects.requireNonNull(logout));
    }

    private void include(Map<String,Command> extra,String name) {
        if (extra.containsKey(name))
            actions.put(name,extra.get(name));
    }

    private static void launch(String application) {
        try {
            new ProcessBuilder(application).start();
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Windows utility unavailable.",e);
        }
    }

    public List<String> labels() {
        return List.copyOf(actions.keySet());
    }

    public void execute(String label) {
        Command command=actions.get(label);

        if (command==null)
            throw new SecurityException("Action is unavailable for this role.");

        command.execute();
    }
}
