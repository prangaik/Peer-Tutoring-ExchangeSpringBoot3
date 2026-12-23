package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames="slot_id"))
public class ConfirmedSession {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional=false) @JoinColumn(name="slot_id", unique=true)
    private TimeSlot slot;
    @OneToOne(optional=false) @JoinColumn(name="request_id", unique=true)
    private SessionRequest request;

    public ConfirmedSession() {}
    public ConfirmedSession(TimeSlot slot, SessionRequest request){this.slot=slot;this.request=request;}
    public Long getId(){return id;}
    public TimeSlot getSlot(){return slot;} public void setSlot(TimeSlot slot){this.slot=slot;}
    public SessionRequest getRequest(){return request;} public void setRequest(SessionRequest request){this.request=request;}
}
