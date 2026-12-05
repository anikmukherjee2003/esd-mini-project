package edu.iiitb.erp.specialisation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max = 20) @Column(nullable = false, unique = true, length = 20) private String code;
    @NotBlank @Size(max = 160) @Column(nullable = false, length = 160) private String title;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "specialisation_course",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "specialisation_id"))
    private Set<Specialisation> specialisations = new LinkedHashSet<>();

    protected Course() {}

    public Course(String code, String title, Specialisation specialisation) {
        this.code = code;
        this.title = title;
        setSpecialisation(specialisation);
    }

    public Course(String code, String title, Set<Specialisation> specialisations) {
        this.code = code;
        this.title = title;
        if (specialisations != null) this.specialisations.addAll(specialisations);
    }

    public void setSpecialisation(Specialisation specialisation) {
        this.specialisations.clear();
        if (specialisation != null) this.specialisations.add(specialisation);
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Set<Specialisation> getSpecialisations() { return specialisations; }
}
