package edu.iiitb.erp.specialisation;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import static edu.iiitb.erp.specialisation.SpecialisationController.*;

@Service
public class SpecialisationService {
    private final SpecialisationRepository specialisations;
    private final CourseRepository courses;

    public SpecialisationService(SpecialisationRepository specialisations, CourseRepository courses) {
        this.specialisations = specialisations;
        this.courses = courses;
    }

    private Specialisation require(Long id) {
        return specialisations.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation not found"));
    }

    private SpecialisationResponse response(Specialisation s) {
        var registered = courses.findBySpecialisationIdOrderByCodeAsc(s.getId()).stream()
            .map(c -> new CourseResponse(c.getId(), c.getCode(), c.getTitle())).toList();
        return new SpecialisationResponse(s.getId(), s.getName(), s.getDescription(), registered);
    }

    private void checkName(String name, Long id) {
        specialisations.findByNameIgnoreCase(name).filter(s -> !s.getId().equals(id))
            .ifPresent(s -> { throw new IllegalStateException("A specialisation with this name already exists."); });
    }

    @Transactional(readOnly = true)
    public List<SpecialisationResponse> list() {
        return specialisations.findAll().stream()
            .sorted((a,b) -> a.getName().compareToIgnoreCase(b.getName())).map(this::response).toList();
    }

    @Transactional(readOnly = true)
    public SpecialisationResponse get(Long id) { return response(require(id)); }

    @Transactional
    public SpecialisationResponse create(SpecialisationRequest request) {
        String name = request.name().trim();
        checkName(name, null);
        return response(specialisations.saveAndFlush(new Specialisation(name, clean(request.description()))));
    }

    @Transactional
    public SpecialisationResponse update(Long id, SpecialisationRequest request) {
        var s = require(id);
        String name = request.name().trim();
        checkName(name, id);
        s.setName(name);
        s.setDescription(clean(request.description()));
        return response(specialisations.saveAndFlush(s));
    }

    @Transactional
    public void delete(Long id) {
        var s = require(id);
        if (courses.existsBySpecialisationId(id))
            throw new IllegalStateException("Move or remove its courses before deleting this specialisation.");
        specialisations.delete(s);
        specialisations.flush();
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
