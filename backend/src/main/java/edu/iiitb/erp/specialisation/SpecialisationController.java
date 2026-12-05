package edu.iiitb.erp.specialisation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/specialisations")
@CrossOrigin(origins = "http://localhost:5173")
public class SpecialisationController {
    private final SpecialisationService service;
    public SpecialisationController(SpecialisationService service) { this.service = service; }

    public record SpecialisationRequest(@NotBlank @Size(max=120) String name, @Size(max=1000) String description) {}
    public record CourseResponse(Long id, String code, String title) {}
    public record SpecialisationResponse(Long id, String name, String description, List<CourseResponse> courses) {}

    @GetMapping public List<SpecialisationResponse> list() { return service.list(); }
    @GetMapping("/{id}") public SpecialisationResponse get(@PathVariable Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SpecialisationResponse create(@Valid @RequestBody SpecialisationRequest request) {
        return service.create(request);
    }
    @PutMapping("/{id}")
    public SpecialisationResponse update(@PathVariable Long id, @Valid @RequestBody SpecialisationRequest request) {
        return service.update(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
