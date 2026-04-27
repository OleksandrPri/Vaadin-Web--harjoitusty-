package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import fi.harjoitustyo.studyhub.service.UserService;

@Route("register")
@PageTitle("Register")
@AnonymousAllowed
public class RegisterView extends VerticalLayout {
    public RegisterView(UserService users) {
        setMaxWidth("420px");
        setMargin(true);
        TextField username = new TextField("Username");
        EmailField email = new EmailField("Email");
        TextField displayName = new TextField("Display name");
        PasswordField password = new PasswordField("Password");
        Button register = new Button("Register", event -> {
            try {
                users.register(username.getValue(), email.getValue(), displayName.getValue(), password.getValue());
                Notification.show("Account created. You can log in now.");
                getUI().ifPresent(ui -> ui.navigate(LoginView.class));
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });
        register.addThemeName("primary");
        add(new H2("Create account"), username, email, displayName, password, register);
    }
}
