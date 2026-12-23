package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Entity
public class TutorProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 4000)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "tutor_profile_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag")
    private List<String> subjectTags = new ArrayList<>();

    @OneToMany(mappedBy = "owner")
    private List<TutoringOffer> offers = new ArrayList<>();

    @OneToOne
    @JoinColumn(name = "account_id", unique = true)
    private Account account;

    @ManyToMany
    @JoinTable(name="tutor_subjects",
            joinColumns=@JoinColumn(name="profile_id"),
            inverseJoinColumns=@JoinColumn(name="subject_id"))
    private Set<Subject> subjects = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public List<String> getSubjectTags() { return subjectTags; }
    public void setSubjectTags(List<String> subjectTags) { this.subjectTags = subjectTags; }
    public List<TutoringOffer> getOffers() { return offers; }
    public void setOffers(List<TutoringOffer> offers) { this.offers = offers; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
    public Set<Subject> getSubjects() { return subjects; }
    public void setSubjects(Set<Subject> subjects) { this.subjects = subjects; }
}
