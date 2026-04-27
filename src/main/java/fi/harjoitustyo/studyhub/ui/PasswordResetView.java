package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import fi.harjoitustyo.studyhub.service.UserService;

@Route("password-reset")
@PageTitle("Password reset")
@AnonymousAllowed
public class PasswordResetView extends VerticalLayout {
    public PasswordResetView(UserService users) {
        setMaxWidth("520px");
        setMargin(true);
        EmailField email = new EmailField("Email");
        Button send = new Button("Send reset email", event -> {
            try {
                users.createPasswordResetToken(email.getValue());
                Notification.show("Reset email sent");
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });

        TextField token = new TextField("Reset token");
        PasswordField password = new PasswordField("New password");
        Button reset = new Button("Change password", event -> {
            try {
                users.resetPassword(token.getValue(), password.getValue());
                Notification.show("Password changed");
                getUI().ifPresent(ui -> ui.navigate(LoginView.class));
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage());
            }
        });
        reset.addThemeName("primary");
        add(new H2("Password reset"), new HorizontalLayout(email, send), token, password, reset);
    }
}
