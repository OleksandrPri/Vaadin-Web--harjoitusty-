package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.domain.CustomerOrder;
import fi.harjoitustyo.studyhub.repository.CustomerOrderRepository;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.service.HistoryService;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "orders", layout = MainLayout.class)
@PageTitle("Orders")
@RolesAllowed({"USER", "SUPER"})
public class OrderView extends VerticalLayout {
    private final CustomerOrderRepository orders;
    private final CustomerRepository customers;
    private final HistoryService history;
    private final Grid<CustomerOrder> grid = new Grid<>(CustomerOrder.class, false);
    private final Binder<CustomerOrder> binder = new BeanValidationBinder<>(CustomerOrder.class);
    private CustomerOrder editing;

    private final TextField orderNumber = new TextField("Order number");
    private final TextField title = new TextField("Title");
    private final BigDecimalField totalAmount = new BigDecimalField("Total amount");
    private final DatePicker orderedAt = new DatePicker("Ordered at");
    private final DatePicker deliveryDate = new DatePicker("Delivery date");
    private final TextField status = new TextField("Status");
    private final ComboBox<Customer> customerBox = new ComboBox<>("Customer");

    public OrderView(CustomerOrderRepository orders, CustomerRepository customers, HistoryService history) {
        this.orders = orders;
        this.customers = customers;
        this.history = history;
        setSizeFull();
        binder.bindInstanceFields(this);
        binder.forField(customerBox).asRequired().bind(CustomerOrder::getCustomer, CustomerOrder::setCustomer);
        grid.addColumn(CustomerOrder::getOrderNumber).setHeader("Number");
        grid.addColumn(CustomerOrder::getTitle).setHeader("Title");
        grid.addColumn(o -> o.getCustomer().displayName()).setHeader("Customer");
        grid.addColumn(CustomerOrder::getTotalAmount).setHeader("Total");
        grid.addColumn(CustomerOrder::getStatus).setHeader("Status");
        grid.addItemDoubleClickListener(event -> openEditor(event.getItem()));
        grid.setSizeFull();
        Button create = new Button("New order", event -> openEditor(new CustomerOrder()));
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete selected", event -> grid.asSingleSelect().getOptionalValue().ifPresent(this::delete));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        add(new H2("Orders"), create, delete, grid);
        expand(grid);
        refresh();
    }

    private void openEditor(CustomerOrder order) {
        editing = order;
        customerBox.setItems(customers.findAll());
        customerBox.setItemLabelGenerator(Customer::displayName);
        Dialog dialog = new Dialog();
        binder.setBean(editing);
        Button save = new Button("Save", event -> {
            if (binder.validate().isOk()) {
                boolean create = editing.getId() == null;
                CustomerOrder saved = orders.save(editing);
                if (create) {
                    history.created(saved, saved.getOrderNumber());
                } else {
                    history.updated(saved, saved.getOrderNumber());
                }
                dialog.close();
                refresh();
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(customerBox, orderNumber, title, totalAmount, orderedAt, deliveryDate, status, save));
        dialog.open();
    }

    private void delete(CustomerOrder order) {
        orders.delete(order);
        history.deleted(order, order.getOrderNumber());
        refresh();
    }

    private void refresh() {
        grid.setItems(orders.findAll());
    }
}
