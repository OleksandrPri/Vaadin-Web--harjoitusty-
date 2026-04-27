package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.spring.security.AuthenticationContext;
import fi.harjoitustyo.studyhub.repository.AppUserRepository;
import fi.harjoitustyo.studyhub.service.UserService;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Route(value = "account", layout = MainLayout.class)
@PageTitle("Account")
@PermitAll
public class AccountView extends VerticalLayout {
    public AccountView(AuthenticationContext auth,
                       AppUserRepository users,
                       UserService userService,
                       @Value("${app.upload-dir}") String uploadDir) {
        setPadding(true);
        String username = auth.getAuthenticatedUser(UserDetails.class).map(UserDetails::getUsername).orElse("");
        Image image = new Image();
        image.setMaxWidth("180px");
        users.findByUsername(username)
                .map(user -> user.getProfileImagePath())
                .filter(path -> path != null && !path.isBlank())
                .ifPresent(image::setSrc);

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp");
        upload.addSucceededListener(event -> {
            try (InputStream input = buffer.getInputStream()) {
                Files.createDirectories(Path.of(uploadDir));
                String filename = username + "-" + System.currentTimeMillis() + "-" + event.getFileName().replaceAll("[^a-zA-Z0-9._-]", "_");
                Path target = Path.of(uploadDir, filename);
                Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
                String publicPath = "/uploads/" + filename;
                userService.updateProfileImage(username, publicPath);
                image.setSrc(publicPath);
                Notification.show("Profile image saved");
            } catch (Exception ex) {
                Notification.show("Upload failed: " + ex.getMessage());
            }
        });
        add(new H2("Account image"), image, upload);
    }
}
