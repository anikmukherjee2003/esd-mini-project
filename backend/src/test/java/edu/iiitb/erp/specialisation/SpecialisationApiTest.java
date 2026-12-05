package edu.iiitb.erp.specialisation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:erp-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop", "app.seed.enabled=false"
})
@AutoConfigureMockMvc
class SpecialisationApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private long createSpec(String name) throws Exception {
        var result = mvc.perform(post("/api/specialisations").contentType("application/json")
            .content(json.writeValueAsString(Map.of("name", name))))
            .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void lifecycleAndValidation() throws Exception {
        long id = createSpec("Test Systems");
        mvc.perform(get("/api/specialisations/" + id))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Test Systems"));
        mvc.perform(get("/api/specialisations")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(post("/api/specialisations").contentType("application/json").content("{\"name\":\"test systems\"}"))
            .andExpect(status().isConflict());
        mvc.perform(post("/api/specialisations").contentType("application/json").content("{\"name\":\" \"}"))
            .andExpect(status().isBadRequest());
        mvc.perform(put("/api/specialisations/" + id).contentType("application/json")
            .content("{\"name\":\"Updated Systems\",\"description\":\"New description\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Systems"));
        mvc.perform(delete("/api/specialisations/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/specialisations/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void assignedCourseProtectsSpecialisationUntilUnassigned() throws Exception {
        long id = createSpec("Test Data");
        var result = mvc.perform(post("/api/courses").contentType("application/json")
            .content(json.writeValueAsString(Map.of("code", "TEST101", "title", "Testing", "specialisationId", id))))
            .andExpect(status().isCreated()).andReturn();
        long courseId = json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(get("/api/specialisations/" + id))
            .andExpect(status().isOk()).andExpect(jsonPath("$.courses[0].code").value("TEST101"));
        mvc.perform(delete("/api/specialisations/" + id)).andExpect(status().isConflict());
        mvc.perform(put("/api/courses/" + courseId + "/specialisation").contentType("application/json")
            .content("{\"specialisationId\":null}")).andExpect(status().isOk());
        mvc.perform(delete("/api/specialisations/" + id)).andExpect(status().isNoContent());
    }
}
