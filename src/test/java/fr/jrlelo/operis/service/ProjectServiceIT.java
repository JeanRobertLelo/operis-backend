package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link ProjectService}. */
@AutoConfigureMockMvc
class ProjectServiceIT extends MockMvcIntegrationSupport {

    @Test
    void createProject() throws Exception {
        restMockMvc.perform(post("/api/projects")
                        .header(AUTHORIZATION, admin())
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Projet test\",\"description\":\"Description du projet\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Projet test"));
    }

    @Test
    void rejectUnknownProject() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}", 999999999L)
                        .header(AUTHORIZATION, admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PROJECT_NOT_FOUND"));
    }
}
