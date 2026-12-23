package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class TutoringOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 4000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "tutoring_offer_tags", joinColumns = @JoinColumn(name = "offer_id"))
    @Column(name = "tag")
    private List<String> topicTags = new ArrayList<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private TutorProfile owner;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getTopicTags() { return topicTags; }
    public void setTopicTags(List<String> topicTags) { this.topicTags = topicTags; }
    public TutorProfile getOwner() { return owner; }
    public void setOwner(TutorProfile owner) { this.owner = owner; }
}
