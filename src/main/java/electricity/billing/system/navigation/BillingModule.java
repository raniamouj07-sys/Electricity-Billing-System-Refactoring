package electricity.billing.system.navigation;

import electricity.billing.system.command.*;
import electricity.billing.system.controller.*;
import electricity.billing.system.model.*;
import electricity.billing.system.command.Command;
import electricity.billing.system.command.DashboardActions;
import electricity.billing.system.controller.*;
import electricity.billing.system.model.Bill;
import electricity.billing.system.model.BillType;
import electricity.billing.system.model.User;
import electricity.billing.system.repository.BillingRepository;
import electricity.billing.system.service.*;
import electricity.billing.system.strategy.*;
import electricity.billing.system.service.*;
import electricity.billing.system.strategy.BillingStrategy;
import electricity.billing.system.strategy.NormalBillingStrategy;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;


public final class BillingModule {

    private final SceneManager scenes;
    private final SessionContext sessionContext;
    private final BillCalculationService calculation;
    private final BillGenerationService generation;
    private final PaymentService payment;
    private final Function<User,Map<String, Command>> member1Actions;
    private final Runnable onLogout;
    private final Function<Class<?>,Object> otherControllers;
    private Bill pending;

    public BillingModule(SceneManager scenes, SessionContext sessionContext, BillingRepository bills, BillingCustomerDirectory directory,
                         Function<User,Map<String,Command>> member1Actions, Runnable onLogout,
                         Function<Class<?>,Object> otherControllers) {

        this.scenes=Objects.requireNonNull(scenes);
        this.sessionContext = Objects.requireNonNull(sessionContext);
        this.member1Actions=Objects.requireNonNull(member1Actions);
        this.onLogout=Objects.requireNonNull(onLogout);
        this.otherControllers=Objects.requireNonNull(otherControllers);
        BillingStrategy normal=new NormalBillingStrategy();
        calculation=new BillCalculationService(bills,directory,Map.of(BillType.NORMAL,normal,BillType.INDUSTRIAL,normal));
        generation=new BillGenerationService(bills,directory);
        payment=new PaymentService(bills);
    }

    public void openDashboard(User authenticatedUser) {
        sessionContext.setAuthenticatedUser(
                Objects.requireNonNull(authenticatedUser)
        );

        pending = null;
        navigate("dashboard.fxml");
    }
    public void logout() {
        sessionContext.clear();
        pending = null;
        onLogout.run();
    }

    private User user() {
        User actor = sessionContext.getAuthenticatedUser();

        if (actor == null) {
            throw new SecurityException("Login required.");
        }

        return actor;
    }

    public void navigate(String view) {
        switch(view) {
            case "calculate-bill.fxml", "deposit-details.fxml" -> BillingAccess.requireAdmin(user());
            case "generate-bill.fxml", "pay-bill.fxml", "bill-details.fxml", "payment-confirmation.fxml" -> BillingAccess.customerMeter(user());
            case "dashboard.fxml" -> user();
            default -> { }
        }
        try {
            scenes.switchScene(view);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot open " + view,e);
        }
    }

    private void dashboard() {
        navigate("dashboard.fxml");
    }

    public Object createController(Class<?> type) {
        if (type== DashboardController.class)
            return new DashboardController(user(),
                    new DashboardActions(user(),
                    this::navigate,member1Actions.apply(user()),this::logout));

        if (type== CalculateBillController.class)
            return new CalculateBillController(calculation,user(),this::dashboard);

        if (type== GenerateBillController.class)
            return new GenerateBillController(generation,user(),this::dashboard);

        if (type==PayBillController.class)
            return new PayBillController(payment,user(),this::dashboard,
                    b->{ pending=b; navigate("payment-confirmation.fxml"); }
            );

        if (type==PaymentConfirmationController.class) {
            if (pending==null || !BillingAccess.customerMeter(user()).equals(pending.getMeterNo()))
                throw new SecurityException("No payment selected.");

            return new PaymentConfirmationController(payment,user(),pending,
                    ()->{ pending=null; navigate("pay-bill.fxml"); }
            );
        }

        if (type== BillDetailsController.class)
            return new BillDetailsController(generation,user(),this::dashboard);

        if (type== DepositDetailsController.class)
            return new DepositDetailsController(payment,user(),this::dashboard);

        return otherControllers.apply(type);
    }
}
