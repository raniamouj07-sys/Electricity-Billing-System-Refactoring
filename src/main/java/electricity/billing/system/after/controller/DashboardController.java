package electricity.billing.system.after.controller;

import electricity.billing.system.after.command.DashboardActions;
import electricity.billing.system.after.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public final class DashboardController {
    @FXML private VBox actionsBox;
    @FXML private Label welcome, message;
    private final User user;
    private final DashboardActions actions;

    public DashboardController(User user,DashboardActions actions) {
        this.user=user;
        this.actions=actions;
    }

    @FXML
    private void initialize() {
        welcome.setText("Welcome, " + user.getName() + " (" + user.getUserType() + ")");

        for (String label:actions.labels()) {

            Button button=new Button(label);
            button.setMaxWidth(Double.MAX_VALUE);

            button.setOnAction(e -> {
                try { actions.execute(label);
                } catch (RuntimeException ex) {
                    message.setText(ex.getMessage());
                }
            });

            actionsBox.getChildren().add(button);
        }
    }
}
