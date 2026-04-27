package fi.harjoitustyo.studyhub.repository;

import fi.harjoitustyo.studyhub.domain.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
}
