package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class TimeSlot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="tutor_account_id")
    private Account tutor;
    @Column(nullable=false)
    private Instant startTime;
    @Column(nullable=false)
    private Instant endTime;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Account getTutor(){return tutor;} public void setTutor(Account tutor){this.tutor=tutor;}
    public Instant getStartTime(){return startTime;} public void setStartTime(Instant startTime){this.startTime=startTime;}
    public Instant getEndTime(){return endTime;} public void setEndTime(Instant endTime){this.endTime=endTime;}
}
