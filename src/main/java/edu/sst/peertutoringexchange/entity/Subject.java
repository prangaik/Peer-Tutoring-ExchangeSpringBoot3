package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Subject {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(unique=true, nullable=false)
    private String name;
    @ManyToMany(mappedBy="subjects")
    private Set<TutorProfile> tutors = new HashSet<>();

    public Subject() {}
    public Subject(String name){this.name=name;}
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getName(){return name;} public void setName(String name){this.name=name;}
    public Set<TutorProfile> getTutors(){return tutors;} public void setTutors(Set<TutorProfile> tutors){this.tutors=tutors;}
}
