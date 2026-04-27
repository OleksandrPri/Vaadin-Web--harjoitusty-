package fi.harjoitustyo.studyhub.config;

import fi.harjoitustyo.studyhub.domain.AppUser;
import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.domain.CustomerOrder;
import fi.harjoitustyo.studyhub.domain.CustomerProfile;
import fi.harjoitustyo.studyhub.domain.Tag;
import fi.harjoitustyo.studyhub.repository.AppUserRepository;
import fi.harjoitustyo.studyhub.repository.CustomerOrderRepository;
import fi.harjoitustyo.studyhub.repository.CustomerProfileRepository;
import fi.harjoitustyo.studyhub.repository.CustomerRepository;
import fi.harjoitustyo.studyhub.repository.TagRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedData(AppUserRepository users,
                               CustomerRepository customers,
                               CustomerProfileRepository profiles,
                               CustomerOrderRepository orders,
                               TagRepository tags,
                               PasswordEncoder encoder) {
        return args -> {
            createUser(users, encoder, "admin", "admin@example.com", "Admin User", "admin123", Set.of("ADMIN", "SUPER", "USER"));
            createUser(users, encoder, "user", "user@example.com", "Regular User", "user123", Set.of("USER"));
            createUser(users, encoder, "super", "super@example.com", "Super User", "super123", Set.of("SUPER", "USER"));

            if (customers.count() > 0) {
                return;
            }

            Customer anna = customer("Anna", "Korhonen", "anna@example.com", "+358 401234567", "ACTIVE", LocalDate.now().minusDays(50));
            Customer leo = customer("Leo", "Virtanen", "leo@example.com", "+358 449876543", "LEAD", LocalDate.now().minusDays(15));
            customers.save(anna);
            customers.save(leo);

            profiles.save(profile(anna, "Kauppakatu 1", "Helsinki", "00100", "Finland", "GOLD", 91));
            profiles.save(profile(leo, "Satamakatu 4", "Turku", "20100", "Finland", "SILVER", 74));

            orders.save(order(anna, "ORD-1001", "Vaadin training", new BigDecimal("1290.00"), "OPEN"));
            orders.save(order(anna, "ORD-1002", "Support package", new BigDecimal("490.00"), "PAID"));
            orders.save(order(leo, "ORD-1003", "Prototype workshop", new BigDecimal("850.00"), "OPEN"));

            Tag enterprise = tag("Enterprise", "#256f7a", "Large customer segment", 8);
            enterprise.getCustomers().add(anna);
            Tag education = tag("Education", "#c05621", "Schools and training clients", 6);
            education.getCustomers().add(anna);
            education.getCustomers().add(leo);
            tags.save(enterprise);
            tags.save(education);
        };
    }

    private void createUser(AppUserRepository users, PasswordEncoder encoder, String username, String email,
                            String displayName, String password, Set<String> roles) {
        if (users.existsByUsername(username)) {
            return;
        }
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(email);
        user.setDisplayName(displayName);
        user.setPasswordHash(encoder.encode(password));
        user.setRoles(roles);
        users.save(user);
    }

    private Customer customer(String firstName, String lastName, String email, String phone, String status, LocalDate registeredAt) {
        Customer customer = new Customer();
        customer.setFirstName(firstName);
        customer.setLastName(lastName);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setStatus(status);
        customer.setRegisteredAt(registeredAt);
        return customer;
    }

    private CustomerProfile profile(Customer customer, String street, String city, String postalCode,
                                    String country, String loyalty, int score) {
        CustomerProfile profile = new CustomerProfile();
        profile.setCustomer(customer);
        profile.setStreet(street);
        profile.setCity(city);
        profile.setPostalCode(postalCode);
        profile.setCountry(country);
        profile.setLoyaltyLevel(loyalty);
        profile.setSatisfactionScore(score);
        return profile;
    }

    private CustomerOrder order(Customer customer, String number, String title, BigDecimal amount, String status) {
        CustomerOrder order = new CustomerOrder();
        order.setCustomer(customer);
        order.setOrderNumber(number);
        order.setTitle(title);
        order.setTotalAmount(amount);
        order.setOrderedAt(LocalDate.now().minusDays(5));
        order.setDeliveryDate(LocalDate.now().plusDays(10));
        order.setStatus(status);
        return order;
    }

    private Tag tag(String name, String color, String description, int priority) {
        Tag tag = new Tag();
        tag.setName(name);
        tag.setColor(color);
        tag.setDescription(description);
        tag.setPriority(priority);
        tag.setCreatedOn(LocalDate.now().minusDays(20));
        tag.setActive(true);
        return tag;
    }
}
