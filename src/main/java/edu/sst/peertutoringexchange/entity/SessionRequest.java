package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;

@Entity
public class SessionRequest {
    public enum Status { PENDING, CONFIRMED, DECLINED, CANCELLED, COMPLETED }

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="learner_id")
    private Account learner;
    @ManyToOne(optional=false) @JoinColumn(name="slot_id")
    private TimeSlot slot;
    @Column(length=2000)
    private String topic;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private Status status = Status.PENDING;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Account getLearner(){return learner;} public void setLearner(Account learner){this.learner=learner;}
    public TimeSlot getSlot(){return slot;} public void setSlot(TimeSlot slot){this.slot=slot;}
    public String getTopic(){return topic;} public void setTopic(String topic){this.topic=topic;}
    public Status getStatus(){return status;} public void setStatus(Status status){this.status=status;}
}
