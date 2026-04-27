package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.domain.CustomerProfile;
import fi.harjoitustyo.studyhub.repository.CustomerProfileRepository;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.service.HistoryService;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "profiles", layout = MainLayout.class)
@PageTitle("Profiles")
@RolesAllowed({"SUPER", "ADMIN"})
public class ProfileView extends VerticalLayout {
    private final CustomerProfileRepository profiles;
    private final CustomerRepository customers;
    private final HistoryService history;
    private final Grid<CustomerProfile> grid = new Grid<>(CustomerProfile.class, false);
    private final Binder<CustomerProfile> binder = new BeanValidationBinder<>(CustomerProfile.class);
    private CustomerProfile editing;

    private final TextField street = new TextField("Street");
    private final TextField city = new TextField("City");
    private final TextField postalCode = new TextField("Postal code");
    private final TextField country = new TextField("Country");
    private final TextField loyaltyLevel = new TextField("Loyalty level");
    private final IntegerField satisfactionScore = new IntegerField("Satisfaction score");
    private final ComboBox<Customer> customerBox = new ComboBox<>("Customer");

    public ProfileView(CustomerProfileRepository profiles, CustomerRepository customers, HistoryService history) {
        this.profiles = profiles;
        this.customers = customers;
        this.history = history;
        setSizeFull();
        binder.bindInstanceFields(this);
        binder.forField(customerBox).asRequired().bind(CustomerProfile::getCustomer, CustomerProfile::setCustomer);
        grid.addColumn(p -> p.getCustomer() == null ? "" : p.getCustomer().displayName()).setHeader("Customer");
        grid.addColumn(CustomerProfile::getStreet).setHeader("Street");
        grid.addColumn(CustomerProfile::getCity).setHeader("City");
        grid.addColumn(CustomerProfile::getCountry).setHeader("Country");
        grid.addColumn(CustomerProfile::getLoyaltyLevel).setHeader("Loyalty");
        grid.addItemDoubleClickListener(event -> openEditor(event.getItem()));
        grid.setSizeFull();
        Button create = new Button("New profile", event -> openEditor(new CustomerProfile()));
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete selected", event -> grid.asSingleSelect().getOptionalValue().ifPresent(this::delete));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        add(new H2("Customer profiles"), create, delete, grid);
        expand(grid);
        refresh();
    }

    private void openEditor(CustomerProfile profile) {
        editing = profile;
        customerBox.setItems(customers.findAll());
        customerBox.setItemLabelGenerator(Customer::displayName);
        Dialog dialog = new Dialog();
        binder.setBean(editing);
        Button save = new Button("Save", event -> {
            if (binder.validate().isOk()) {
                boolean create = editing.getId() == null;
                CustomerProfile saved = profiles.save(editing);
                if (create) {
                    history.created(saved, saved.summary());
                } else {
                    history.updated(saved, saved.summary());
                }
                dialog.close();
                refresh();
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(customerBox, street, city, postalCode, country, loyaltyLevel, satisfactionScore, save));
        dialog.open();
    }

    private void delete(CustomerProfile profile) {
        profiles.delete(profile);
        history.deleted(profile, profile.summary());
        refresh();
    }

    private void refresh() {
        grid.setItems(profiles.findAll());
    }
}
