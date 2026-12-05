package edu.iiitb.erp.specialisation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/specialisations")
@CrossOrigin(origins = "http://localhost:5173")
public class SpecialisationController {
    private final SpecialisationRepository specialisations;
    private final CourseRepository courses;
    public SpecialisationController(SpecialisationRepository specialisations, CourseRepository courses) { this.specialisations = specialisations; this.courses = courses; }

    public record SpecialisationRequest(@NotBlank @Size(max=120) String name, @Size(max=1000) String description) {}
    public record CourseResponse(Long id, String code, String title) {}
    public record SpecialisationResponse(Long id, String name, String description, List<CourseResponse> courses) {}
    private SpecialisationResponse response(Specialisation s) {
        var courseList = courses.findBySpecialisationIdOrderByCodeAsc(s.getId()).stream().map(c -> new CourseResponse(c.getId(), c.getCode(), c.getTitle())).toList();
        return new SpecialisationResponse(s.getId(), s.getName(), s.getDescription(), courseList);
    }
    @GetMapping @Transactional(readOnly=true)
    public List<SpecialisationResponse> list() { return specialisations.findAll().stream().sorted((a,b)->a.getName().compareToIgnoreCase(b.getName())).map(this::response).toList(); }
    @GetMapping("/{id}") @Transactional(readOnly=true)
    public SpecialisationResponse get(@PathVariable Long id) { return response(specialisations.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"))); }
    @PostMapping @Transactional
    public ResponseEntity<SpecialisationResponse> create(@Valid @RequestBody SpecialisationRequest request) {
        specialisations.findByNameIgnoreCase(request.name().trim()).ifPresent(s -> { throw new IllegalStateException("A specialisation with this name already exists."); });
        var saved = specialisations.save(new Specialisation(request.name().trim(), clean(request.description())));
        return ResponseEntity.status(HttpStatus.CREATED).body(response(saved));
    }
    @PutMapping("/{id}") @Transactional
    public SpecialisationResponse update(@PathVariable Long id, @Valid @RequestBody SpecialisationRequest request) {
        var s = specialisations.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"));
        specialisations.findByNameIgnoreCase(request.name().trim()).filter(other -> !other.getId().equals(id)).ifPresent(other -> { throw new IllegalStateException("A specialisation with this name already exists."); });
        s.setName(request.name().trim()); s.setDescription(clean(request.description())); return response(specialisations.save(s));
    }
    @DeleteMapping("/{id}") @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        var s = specialisations.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"));
        if (courses.existsBySpecialisationId(id)) throw new IllegalStateException("Move or remove its courses before deleting this specialisation.");
        specialisations.delete(s); return ResponseEntity.noContent().build();
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
