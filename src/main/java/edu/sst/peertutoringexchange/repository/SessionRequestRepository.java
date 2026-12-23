package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.SessionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SessionRequestRepository extends JpaRepository<SessionRequest,Long> {
    List<SessionRequest> findByLearnerId(Long learnerId);
    List<SessionRequest> findBySlotId(Long slotId);
}
