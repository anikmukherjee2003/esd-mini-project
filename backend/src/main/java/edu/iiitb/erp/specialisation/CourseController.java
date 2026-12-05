package edu.iiitb.erp.specialisation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/courses") @CrossOrigin(origins = "http://localhost:5173")
public class CourseController {
    private final CourseRepository courses; private final SpecialisationRepository specialisations;
    public CourseController(CourseRepository courses, SpecialisationRepository specialisations) { this.courses = courses; this.specialisations = specialisations; }
    public record CourseRequest(@NotBlank @Size(max=20) String code, @NotBlank @Size(max=160) String title, Long specialisationId) {}
    public record CourseResponse(Long id, String code, String title, Long specialisationId) {}
    private CourseResponse response(Course c) { return new CourseResponse(c.getId(), c.getCode(), c.getTitle(), c.getSpecialisation() == null ? null : c.getSpecialisation().getId()); }
    @GetMapping @Transactional(readOnly=true) public List<CourseResponse> list() { return courses.findAll().stream().map(this::response).toList(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
    public CourseResponse create(@Valid @RequestBody CourseRequest request) { var s = request.specialisationId() == null ? null : specialisations.findById(request.specialisationId()).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found")); return response(courses.save(new Course(request.code().trim().toUpperCase(), request.title().trim(), s))); }
}
