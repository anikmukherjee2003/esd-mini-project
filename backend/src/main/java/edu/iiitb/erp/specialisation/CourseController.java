package edu.iiitb.erp.specialisation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseRepository courses;
    private final SpecialisationRepository specialisations;

    public CourseController(CourseRepository courses, SpecialisationRepository specialisations) {
        this.courses = courses;
        this.specialisations = specialisations;
    }

    public record CourseRequest(@NotBlank @Size(max = 20) String code,
                                @NotBlank @Size(max = 160) String title,
                                Long specialisationId) {}
    public record CourseResponse(Long id, String code, String title, Long specialisationId) {}
    public record AssignmentRequest(Long specialisationId) {}

    private CourseResponse response(Course course) {
        Long specialisationId = course.getSpecialisations().stream()
            .findFirst().map(Specialisation::getId).orElse(null);
        return new CourseResponse(course.getId(), course.getCode(), course.getTitle(), specialisationId);
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<CourseResponse> list() {
        return courses.findAll().stream().map(this::response).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public CourseResponse create(@Valid @RequestBody CourseRequest request) {
        var specialisation = request.specialisationId() == null ? null :
            specialisations.findById(request.specialisationId()).orElseThrow(() ->
                new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"));
        var course = new Course(request.code().trim().toUpperCase(), request.title().trim(), specialisation);
        return response(courses.save(course));
    }

    @PutMapping("/{id}/specialisation")
    @Transactional
    public CourseResponse assign(@PathVariable Long id, @RequestBody AssignmentRequest request) {
        var course = courses.findById(id).orElseThrow(() ->
            new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        var specialisation = request.specialisationId() == null ? null :
            specialisations.findById(request.specialisationId()).orElseThrow(() ->
                new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"));
        course.setSpecialisation(specialisation);
        return response(courses.saveAndFlush(course));
    }
}
