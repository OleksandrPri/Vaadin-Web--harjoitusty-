package fi.harjoitustyo.studyhub.service;

import fi.harjoitustyo.studyhub.domain.Customer;
import fi.harjoitustyo.studyhub.domain.CustomerOrder;
import fi.harjoitustyo.studyhub.domain.CustomerProfile;
import fi.harjoitustyo.studyhub.domain.Tag;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class AdvancedSearchService {
    @PersistenceContext
    private EntityManager entityManager;

    public List<Customer> search(SearchCriteria filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Customer> query = cb.createQuery(Customer.class);
        Root<Customer> customer = query.from(Customer.class);
        Join<Customer, CustomerProfile> profile = customer.join("profile", JoinType.LEFT);
        Join<Customer, CustomerOrder> orders = customer.join("orders", JoinType.LEFT);
        Join<Customer, Tag> tags = customer.join("tags", JoinType.LEFT);

        List<Predicate> predicates = new ArrayList<>();

        if (hasText(filter.getKeyword())) {
            String like = "%" + filter.getKeyword().toLowerCase(Locale.ROOT) + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(customer.get("firstName")), like),
                    cb.like(cb.lower(customer.get("lastName")), like),
                    cb.like(cb.lower(customer.get("email")), like)
            ));
        }
        if (hasText(filter.getStatus())) {
            predicates.add(cb.equal(cb.lower(customer.get("status")), filter.getStatus().toLowerCase(Locale.ROOT)));
        }
        if (filter.getRegisteredFrom() != null) {
            predicates.add(cb.greaterThanOrEqualTo(customer.get("registeredAt"), filter.getRegisteredFrom()));
        }
        if (filter.getRegisteredTo() != null) {
            predicates.add(cb.lessThanOrEqualTo(customer.get("registeredAt"), filter.getRegisteredTo()));
        }
        if (hasText(filter.getCity())) {
            predicates.add(cb.like(cb.lower(profile.get("city")), "%" + filter.getCity().toLowerCase(Locale.ROOT) + "%"));
        }
        if (hasText(filter.getTagName())) {
            predicates.add(cb.like(cb.lower(tags.get("name")), "%" + filter.getTagName().toLowerCase(Locale.ROOT) + "%"));
        }
        if (filter.getMinOrderTotal() != null) {
            predicates.add(cb.greaterThanOrEqualTo(orders.get("totalAmount"), filter.getMinOrderTotal()));
        }

        query.select(customer).distinct(true);
        if (!predicates.isEmpty()) {
            query.where(cb.and(predicates.toArray(Predicate[]::new)));
        }
        query.orderBy(cb.asc(customer.get("lastName")), cb.asc(customer.get("firstName")));
        return entityManager.createQuery(query).getResultList();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
