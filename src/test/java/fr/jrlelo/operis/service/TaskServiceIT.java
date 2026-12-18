package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link TaskService}. */
@AutoConfigureMockMvc
class TaskServiceIT extends MockMvcIntegrationSupport {

    @Test
    void createTaskAsMember() throws Exception {
        restMockMvc.perform(post("/api/projects/{id}/tasks", projectId())
                        .header(AUTHORIZATION, member())
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":\"Analyser le devis\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void rejectMissingTask() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}/tasks/{task}", projectId(), 999999999L)
                        .header(AUTHORIZATION, member()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("TASK_NOT_FOUND"));
    }
}
