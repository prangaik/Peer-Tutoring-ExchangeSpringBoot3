package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.ConfirmedSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfirmedSessionRepository extends JpaRepository<ConfirmedSession,Long> {}
