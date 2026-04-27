package fi.harjoitustyo.studyhub.repository;

import fi.harjoitustyo.studyhub.domain.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
}
