package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="recipient_id")
    private Account recipient;
    @Column(nullable=false,length=2000)
    private String message;
    @Column(nullable=false)
    private Instant createdAt = Instant.now();
    private boolean readFlag;

    public Notification() {}
    public Notification(Account recipient,String message){this.recipient=recipient;this.message=message;}
    public Long getId(){return id;}
    public Account getRecipient(){return recipient;} public void setRecipient(Account recipient){this.recipient=recipient;}
    public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
    public Instant getCreatedAt(){return createdAt;} public boolean isReadFlag(){return readFlag;} public void setReadFlag(boolean readFlag){this.readFlag=readFlag;}
}
