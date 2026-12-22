package edu.sst.peertutoringexchange.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "tutor_profiles")
public class TutorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, length = 1000)
    private String bio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tutor_profile_tags", joinColumns = @JoinColumn(name = "tutor_profile_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> subjectTags = new LinkedHashSet<>();

    public TutorProfile() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getSubjectTags() {
        return subjectTags;
    }

    public void setSubjectTags(Set<String> subjectTags) {
        this.subjectTags = subjectTags != null ? new LinkedHashSet<>(subjectTags) : new LinkedHashSet<>();
    }
}
