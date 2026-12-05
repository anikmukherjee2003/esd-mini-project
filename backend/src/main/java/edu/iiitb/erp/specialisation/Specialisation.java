package edu.iiitb.erp.specialisation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "course_specialisations", uniqueConstraints = @UniqueConstraint(name = "uk_specialisation_name", columnNames = "name"))
public class Specialisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "specialisation_id") private Long id;
    @NotBlank @Size(max = 120) @Column(nullable = false, length = 120) private String name;
    @Size(max = 1000) @Column(length = 1000) private String description;

    protected Specialisation() {}
    public Specialisation(String name, String description) { this.name = name; this.description = description; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
