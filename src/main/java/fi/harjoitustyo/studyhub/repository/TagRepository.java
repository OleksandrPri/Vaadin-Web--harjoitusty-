package fi.harjoitustyo.studyhub.repository;

import fi.harjoitustyo.studyhub.domain.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
