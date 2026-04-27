package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class MainLayout extends AppLayout {
    public MainLayout(AuthenticationContext authenticationContext) {
        addClassName("main-layout");
        createHeader(authenticationContext);
        createDrawer();
    }

    private void createHeader(AuthenticationContext authenticationContext) {
        H1 title = new H1("harjoitustyö");
        title.getStyle().set("font-size", "var(--lumo-font-size-xl)").set("margin", "0");

        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        String user = current == null || !current.isAuthenticated() || "anonymousUser".equals(current.getName())
                ? "guest"
                : current.getName();
        Span userInfo = new Span(user);
        userInfo.addClassName("user-chip");

        Button logout = new Button("Logout", new Icon(VaadinIcon.SIGN_OUT), event -> authenticationContext.logout());
        logout.addThemeName("tertiary");
        logout.setVisible(!"guest".equals(user));

        HorizontalLayout bar = new HorizontalLayout(new DrawerToggle(), title, userInfo, logout);
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.expand(title);
        bar.addClassName("app-header");
        addToNavbar(new Header(bar));
    }

    private void createDrawer() {
        Nav nav = new Nav();
        nav.addClassName("drawer-nav");
        nav.add(link("Home", VaadinIcon.HOME, HomeView.class));
        nav.add(link("Customers", VaadinIcon.USERS, CustomerView.class));
        nav.add(link("Profiles", VaadinIcon.USER, ProfileView.class));
        nav.add(link("Orders", VaadinIcon.CART, OrderView.class));
        nav.add(link("Tags", VaadinIcon.TAG, TagView.class));
        nav.add(link("Search", VaadinIcon.SEARCH, SearchView.class));
        nav.add(link("Files & CSV", VaadinIcon.FILE_TEXT, DataToolsView.class));
        nav.add(link("History", VaadinIcon.CLOCK, HistoryView.class));
        nav.add(link("Account", VaadinIcon.USER, AccountView.class));
        nav.add(link("Admin", VaadinIcon.LOCK, AdminView.class));

        Footer footer = new Footer(
                new Span("Oleksandr Priadko"),
                new Span("© 2026 harjoitustyö"),
                new Anchor("https://vaadin.com", "Vaadin"));
        footer.addClassName("drawer-footer");

        VerticalLayout drawer = new VerticalLayout(nav, footer);
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.setSizeFull();
        drawer.expand(nav);
        addToDrawer(drawer);
    }

    private RouterLink link(String text, VaadinIcon icon, Class<? extends com.vaadin.flow.component.Component> view) {
        RouterLink link = new RouterLink();
        link.add(icon.create(), new Span(text));
        link.setRoute(view);
        link.addClassName("nav-link");
        link.setHighlightCondition(HighlightConditions.sameLocation());
        return link;
    }
}
