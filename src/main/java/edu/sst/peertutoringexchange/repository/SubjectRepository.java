package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject,Long> {
    Optional<Subject> findByNameIgnoreCase(String name);
}
