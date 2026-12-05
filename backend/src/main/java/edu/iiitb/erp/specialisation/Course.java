package edu.iiitb.erp.specialisation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max = 20) @Column(nullable = false, unique = true, length = 20) private String code;
    @NotBlank @Size(max = 160) @Column(nullable = false, length = 160) private String title;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "specialisation_id") private Specialisation specialisation;
    protected Course() {}
    public Course(String code, String title, Specialisation specialisation) { this.code = code; this.title = title; this.specialisation = specialisation; }
    public void setSpecialisation(Specialisation specialisation) { this.specialisation = specialisation; }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Specialisation getSpecialisation() { return specialisation; }
}
