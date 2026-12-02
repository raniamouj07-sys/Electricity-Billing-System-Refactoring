package electricity.billing.system.after.controller;

import electricity.billing.system.after.model.Bill;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.*;
import java.util.function.Function;

final class BillTable {

    private BillTable() {}

    static void configure(TableView<Bill> table) {
        table.getColumns().clear();
        add(table,"Meter",Bill::getMeterNo); add(table,"Month",Bill::getMonth);
        add(table,"Units",b->Integer.toString(b.getUnit()));
        add(table,"Total",b->Integer.toString(b.getTotalBill()));
        add(table,"Status",b->b.getStatus().getValue());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    private static void add(TableView<Bill> table,String name,Function<Bill,String> getter) {
        TableColumn<Bill,String> column=new TableColumn<>(name);
        column.setCellValueFactory(c->new ReadOnlyStringWrapper(getter.apply(c.getValue())));
        table.getColumns().add(column);
    }
}
