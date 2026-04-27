package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.dependency.CssImport;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.repository.TagRepository;
import fi.harjoitustyo.studyhub.service.HistoryService;
import jakarta.annotation.security.PermitAll;

import java.util.LinkedHashSet;

@Route(value = "customers", layout = MainLayout.class)
@PageTitle("Customers")
@PermitAll
@CssImport("./views/customer-view.css")
public class CustomerView extends VerticalLayout {
    private final CustomerRepository customers;
    private final TagRepository tags;
    private final HistoryService history;
    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final Binder<Customer> binder = new BeanValidationBinder<>(Customer.class);
    private Customer editing;

    private final TextField firstName = new TextField("First name");
    private final TextField lastName = new TextField("Last name");
    private final EmailField email = new EmailField("Email");
    private final TextField phone = new TextField("Phone");
    private final TextField status = new TextField("Status");
    private final DatePicker registeredAt = new DatePicker("Registered at");

    public CustomerView(CustomerRepository customers, TagRepository tags, HistoryService history) {
        this.customers = customers;
        this.tags = tags;
        this.history = history;
        addClassName("customer-view");
        setSizeFull();
        configureGrid();
        binder.bindInstanceFields(this);

        Button create = new Button("New customer", event -> openEditor(new Customer()));
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.addClassName("create-button");
        create.getStyle().set("letter-spacing", "0");

        Button delete = new Button("Delete selected", event -> grid.asSingleSelect().getOptionalValue().ifPresent(this::delete));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        HorizontalLayout toolbar = new HorizontalLayout(create, delete);
        toolbar.addClassName("toolbar");
        add(new H2("Customers"), toolbar, grid);
        expand(grid);
        refresh();
    }

    private void configureGrid() {
        grid.addColumn(Customer::displayName).setHeader("Name").setAutoWidth(true);
        grid.addColumn(Customer::getEmail).setHeader("Email");
        grid.addColumn(Customer::getPhone).setHeader("Phone");
        grid.addColumn(Customer::getStatus).setHeader("Status");
        grid.addColumn(c -> c.getProfile() == null ? "" : c.getProfile().summary()).setHeader("1:1 Profile");
        grid.addColumn(c -> c.getOrders().size()).setHeader("1:N Orders");
        grid.addColumn(Customer::tagNames).setHeader("M:N Tags");
        grid.addItemDoubleClickListener(event -> openEditor(event.getItem()));
        grid.setSizeFull();
    }

    private void openEditor(Customer customer) {
        editing = customer;
        Dialog dialog = new Dialog();
        binder.setBean(editing);
        Button save = new Button("Save", event -> {
            if (binder.validate().isOk()) {
                boolean create = editing.getId() == null;
                Customer saved = customers.save(editing);
                if (create) {
                    history.created(saved, saved.displayName());
                } else {
                    history.updated(saved, saved.displayName());
                }
                dialog.close();
                refresh();
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(firstName, lastName, email, phone, status, registeredAt, save));
        dialog.open();
    }

    private void delete(Customer customer) {
        for (var tag : new LinkedHashSet<>(customer.getTags())) {
            tag.getCustomers().remove(customer);
            tags.save(tag);
        }
        customers.delete(customer);
        history.deleted(customer, customer.displayName());
        refresh();
    }

    private void refresh() {
        grid.setItems(customers.findAll());
    }
}
