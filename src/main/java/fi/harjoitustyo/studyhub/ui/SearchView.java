package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.service.AdvancedSearchService;
import fi.harjoitustyo.studyhub.service.SearchCriteria;
import jakarta.annotation.security.PermitAll;

import java.math.BigDecimal;

@Route(value = "search", layout = MainLayout.class)
@PageTitle("Advanced search")
@PermitAll
public class SearchView extends VerticalLayout {
    public SearchView(AdvancedSearchService searchService) {
        addClassName("search-view");
        setSizeFull();

        TextField keyword = new TextField("Name or email");
        TextField status = new TextField("Status");
        TextField city = new TextField("Profile city");
        TextField tag = new TextField("Tag");
        DatePicker from = new DatePicker("Registered from");
        DatePicker to = new DatePicker("Registered to");
        NumberField minTotal = new NumberField("Min order total");

        Grid<Customer> grid = new Grid<>(Customer.class, false);
        grid.addColumn(Customer::displayName).setHeader("Customer").setAutoWidth(true);
        grid.addColumn(Customer::getEmail).setHeader("Email");
        grid.addColumn(Customer::getStatus).setHeader("Status");
        grid.addColumn(c -> c.getProfile() == null ? "" : c.getProfile().summary()).setHeader("Profile");
        grid.addColumn(Customer::tagNames).setHeader("Tags");
        grid.setSizeFull();

        Button run = new Button("Search", event -> {
            SearchCriteria criteria = new SearchCriteria();
            criteria.setKeyword(keyword.getValue());
            criteria.setStatus(status.getValue());
            criteria.setCity(city.getValue());
            criteria.setTagName(tag.getValue());
            criteria.setRegisteredFrom(from.getValue());
            criteria.setRegisteredTo(to.getValue());
            if (minTotal.getValue() != null) {
                criteria.setMinOrderTotal(BigDecimal.valueOf(minTotal.getValue()));
            }
            grid.setItems(searchService.search(criteria));
        });
        run.addThemeName("primary");
        run.getStyle().set("min-width", "120px");

        HorizontalLayout filters = new HorizontalLayout(keyword, status, city, tag, from, to, minTotal, run);
        filters.setAlignItems(Alignment.END);
        filters.setWidthFull();
        filters.addClassName("toolbar");
        add(new H2("Criteria API search"), filters, grid);
        expand(grid);
        grid.setItems(searchService.search(new SearchCriteria()));
    }
}
