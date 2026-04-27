package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.domain.Tag;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.repository.TagRepository;
import fi.harjoitustyo.studyhub.service.HistoryService;
import jakarta.annotation.security.PermitAll;

@Route(value = "tags", layout = MainLayout.class)
@PageTitle("Tags")
@PermitAll
public class TagView extends VerticalLayout {
    private final TagRepository tags;
    private final CustomerRepository customers;
    private final HistoryService history;
    private final Grid<Tag> grid = new Grid<>(Tag.class, false);
    private final Binder<Tag> binder = new BeanValidationBinder<>(Tag.class);
    private Tag editing;

    private final TextField name = new TextField("Name");
    private final TextField color = new TextField("Color");
    private final TextArea description = new TextArea("Description");
    private final IntegerField priority = new IntegerField("Priority");
    private final DatePicker createdOn = new DatePicker("Created on");
    private final Checkbox active = new Checkbox("Active");
    private final MultiSelectComboBox<Customer> customersField = new MultiSelectComboBox<>("Customers");

    public TagView(TagRepository tags, CustomerRepository customers, HistoryService history) {
        this.tags = tags;
        this.customers = customers;
        this.history = history;
        setSizeFull();
        binder.bindInstanceFields(this);
        binder.forField(customersField).bind(Tag::getCustomers, Tag::setCustomers);
        grid.addColumn(Tag::getName).setHeader("Name");
        grid.addColumn(Tag::getColor).setHeader("Color");
        grid.addColumn(Tag::getPriority).setHeader("Priority");
        grid.addColumn(Tag::getActive).setHeader("Active");
        grid.addColumn(Tag::customerNames).setHeader("M:N Customers").setAutoWidth(true);
        grid.addItemDoubleClickListener(event -> openEditor(event.getItem()));
        grid.setSizeFull();
        Button create = new Button("New tag", event -> openEditor(new Tag()));
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete selected", event -> grid.asSingleSelect().getOptionalValue().ifPresent(this::delete));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        add(new H2("Tags"), create, delete, grid);
        expand(grid);
        refresh();
    }

    private void openEditor(Tag tag) {
        editing = tag;
        customersField.setItems(customers.findAll());
        customersField.setItemLabelGenerator(Customer::displayName);
        Dialog dialog = new Dialog();
        binder.setBean(editing);
        Button save = new Button("Save", event -> {
            if (binder.validate().isOk()) {
                boolean create = editing.getId() == null;
                Tag saved = tags.save(editing);
                if (create) {
                    history.created(saved, saved.getName());
                } else {
                    history.updated(saved, saved.getName());
                }
                dialog.close();
                refresh();
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(name, color, description, priority, createdOn, active, customersField, save));
        dialog.open();
    }

    private void delete(Tag tag) {
        tags.delete(tag);
        history.deleted(tag, tag.getName());
        refresh();
    }

    private void refresh() {
        grid.setItems(tags.findAll());
    }
}
