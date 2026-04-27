package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.CompletableFuture;

@Route(value = "", layout = MainLayout.class)
@PageTitle("harjoitustyö")
@AnonymousAllowed
public class HomeView extends VerticalLayout {
    private final H2 title = new H2();
    private final Paragraph subtitle = new Paragraph();
    private final Button search = new Button();
    private final Button customers = new Button();
    private final Span pushStatus = new Span("Server push waiting...");

    public HomeView() {
        addClassNames("bg-contrast-5", "text-primary", "p-l", "w-full");
        setSizeFull();

        VerticalLayout card = new VerticalLayout(title, subtitle, pushStatus);
        card.addClassNames("interactive-card", "bg-base", "p-l", "shadow-m", "rounded-m", "m-m");
        card.setMaxWidth("680px");

        search.addClickListener(event -> getUI().ifPresent(ui -> ui.navigate(SearchView.class)));
        customers.addClickListener(event -> getUI().ifPresent(ui -> ui.navigate(CustomerView.class)));
        search.addThemeName("primary");

        Button fi = new Button("FI", event -> setLanguage(Locale.forLanguageTag("fi")));
        Button en = new Button("EN", event -> setLanguage(Locale.ENGLISH));
        HorizontalLayout actions = new HorizontalLayout(search, customers, fi, en);
        actions.addClassNames("flex", "m-m");
        add(card, actions);
        addAttachListener(event -> {
            var ui = event.getUI();
            CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(1500);
                    ui.access(() -> pushStatus.setText("Server push updated this text from a background task."));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            });
        });
        setLanguage(Locale.forLanguageTag("fi"));
    }

    private void setLanguage(Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
        title.setText(bundle.getString("home.title"));
        subtitle.setText(bundle.getString("home.subtitle"));
        search.setText(bundle.getString("home.search"));
        customers.setText(bundle.getString("home.customers"));
    }
}
