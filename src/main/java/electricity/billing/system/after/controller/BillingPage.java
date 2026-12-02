package electricity.billing.system.after.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.concurrent.Task;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public abstract class BillingPage {
    @FXML protected VBox page;
    @FXML protected Label message;
    private final Runnable back;

    protected BillingPage(Runnable back) {
        this.back = back;
    }

    @FXML
    protected void back() {
        back.run();
    }

    protected void error(Throwable e) {
        // Avoid exposing SQL or credentials; repository exceptions use safe messages.
        message.setText(e.getMessage() == null ? "Operation failed." : e.getMessage());
    }

    protected <T> void run(Callable<T> action, Consumer<T> success) {
        page.setDisable(true);
        message.setText("Working...");

        Task<T> task = new Task<>() { @Override protected T call() throws Exception {return action.call(); } };

        task.setOnSucceeded(e -> {
            page.setDisable(false);
            message.setText("");
            try {
                success.accept(task.getValue());
            } catch (RuntimeException ex) {
                error(ex);
            }
        });

        task.setOnFailed(e -> {
            page.setDisable(false);
            error(task.getException());
        });
        Thread thread = new Thread(task,"billing-operation");
        thread.setDaemon(true);
        thread.start();
    }

    protected void print(Node node) {
        PrinterJob job = PrinterJob.createPrinterJob();

        if (job == null) {
            message.setText("No printer available.");
            return;
        }
        if (job.showPrintDialog(page.getScene().getWindow())) {
            if (job.printPage(node)) job.endJob();
            else { job.cancelJob();
                message.setText("Printing failed.");
            }
        } else job.cancelJob();
    }
}
