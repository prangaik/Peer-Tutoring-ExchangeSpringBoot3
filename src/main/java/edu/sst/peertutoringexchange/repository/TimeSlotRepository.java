package edu.sst.peertutoringexchange.repository;

import edu.sst.peertutoringexchange.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface TimeSlotRepository extends JpaRepository<TimeSlot,Long> {
    List<TimeSlot> findByTutorId(Long tutorId);
    @Query("select s from TimeSlot s where s.tutor.id=:tutorId and s.startTime < :end and s.endTime > :start")
    List<TimeSlot> overlapping(@Param("tutorId") Long tutorId,@Param("start") Instant start,@Param("end") Instant end);
}
