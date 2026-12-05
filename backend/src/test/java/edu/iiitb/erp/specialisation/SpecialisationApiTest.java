package edu.iiitb.erp.specialisation;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = AcademicErpApplication.class, properties = {
    "spring.datasource.url=jdbc:h2:mem:erp-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "app.seed.enabled=false",
    "spring.security.oauth2.client.registration.google.client-id=test-client",
    "spring.security.oauth2.client.registration.google.client-secret=test-secret"
})
@AutoConfigureMockMvc
class SpecialisationApiTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private long createSpecialisation(String name) throws Exception {
        var result = mvc.perform(post("/api/specialisations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("name", name))))
            .andExpect(status().isCreated())
            .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void validatesAndHandlesSpecialisationLifecycle() throws Exception {
        mvc.perform(post("/api/specialisations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\" \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").exists());

        long id = createSpecialisation("Theory & Systems");

        mvc.perform(post("/api/specialisations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"theory & systems\"}"))
            .andExpect(status().isConflict());

        mvc.perform(get("/api/specialisations/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Theory & Systems"));

        mvc.perform(put("/api/specialisations/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Systems\",\"description\":\"Updated\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Systems"));

        mvc.perform(get("/api/specialisations/999999"))
            .andExpect(status().isNotFound());

        mvc.perform(delete("/api/specialisations/" + id))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void courseAssignmentProtectsDeleteAndSupportsReassignment() throws Exception {
        long theoryId = createSpecialisation("Theory");
        long dataId = createSpecialisation("Data Science");
        String code = "CS" + Long.toUnsignedString(System.nanoTime(), 36).toUpperCase();

        var result = mvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of(
                    "code", code,
                    "title", "Algorithms",
                    "specialisationId", theoryId))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.specialisationId").value(theoryId))
            .andReturn();
        long courseId = json.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mvc.perform(delete("/api/specialisations/" + theoryId))
            .andExpect(status().isConflict());

        mvc.perform(put("/api/courses/" + courseId + "/specialisation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("specialisationId", dataId))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.specialisationId").value(dataId));

        mvc.perform(put("/api/courses/" + courseId + "/specialisation")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"specialisationId\":null}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.specialisationId").doesNotExist());

        mvc.perform(delete("/api/specialisations/" + theoryId))
            .andExpect(status().isNoContent());

        mvc.perform(put("/api/courses/" + courseId + "/specialisation")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"specialisationId\":999999}"))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void normalUsersCanReadButCannotWrite() throws Exception {
        mvc.perform(get("/api/specialisations")).andExpect(status().isOk());

        mvc.perform(post("/api/specialisations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Restricted\"}"))
            .andExpect(status().isForbidden());
    }
}
