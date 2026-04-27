package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.service.HistoryService;
import jakarta.annotation.security.PermitAll;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.beans.factory.annotation.Value;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Route(value = "data-tools", layout = MainLayout.class)
@PageTitle("Files and CSV")
@PermitAll
public class DataToolsView extends VerticalLayout {
    public DataToolsView(CustomerRepository customers, HistoryService history, @Value("${app.upload-dir}") String uploadDir) {
        setPadding(true);
        Anchor export = new Anchor(new StreamResource("customers.csv", () -> new ByteArrayInputStream(exportCsv(customers).getBytes(StandardCharsets.UTF_8))), "Export customers CSV");
        export.getElement().setAttribute("download", true);

        MemoryBuffer csvBuffer = new MemoryBuffer();
        Upload csvUpload = new Upload(csvBuffer);
        csvUpload.setAcceptedFileTypes(".csv", "text/csv");
        csvUpload.addSucceededListener(event -> {
            try (CSVParser parser = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .build()
                    .parse(new InputStreamReader(csvBuffer.getInputStream(), StandardCharsets.UTF_8))) {
                for (CSVRecord record : parser) {
                    Customer customer = new Customer();
                    customer.setFirstName(record.get("firstName"));
                    customer.setLastName(record.get("lastName"));
                    customer.setEmail(record.get("email"));
                    customer.setPhone(record.get("phone"));
                    customer.setStatus(record.get("status"));
                    Customer saved = customers.save(customer);
                    history.created(saved, saved.displayName());
                }
                Notification.show("CSV imported");
            } catch (Exception ex) {
                Notification.show("CSV import failed: " + ex.getMessage());
            }
        });

        MemoryBuffer fileBuffer = new MemoryBuffer();
        Upload fileUpload = new Upload(fileBuffer);
        fileUpload.addSucceededListener(event -> {
            try {
                Files.createDirectories(Path.of(uploadDir));
                Path target = Path.of(uploadDir, event.getFileName().replaceAll("[^a-zA-Z0-9._-]", "_"));
                Files.copy(fileBuffer.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
                Notification.show("File saved to " + target);
            } catch (Exception ex) {
                Notification.show("File upload failed: " + ex.getMessage());
            }
        });

        Button refresh = new Button("Refresh page", event -> getUI().ifPresent(ui -> ui.getPage().reload()));
        add(new H2("CSV import/export and file upload"), export, csvUpload, fileUpload, refresh);
    }

    private String exportCsv(CustomerRepository customers) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (CSVPrinter printer = new CSVPrinter(new OutputStreamWriter(output, StandardCharsets.UTF_8),
                    CSVFormat.DEFAULT.builder().setHeader("firstName", "lastName", "email", "phone", "status").build())) {
                for (Customer customer : customers.findAll()) {
                    printer.printRecord(customer.getFirstName(), customer.getLastName(), customer.getEmail(), customer.getPhone(), customer.getStatus());
                }
            }
            return output.toString(StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return "error\n" + ex.getMessage();
        }
    }
}
