package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link ProjectAccess}. */
@AutoConfigureMockMvc
class ProjectAccessIT extends MockMvcIntegrationSupport {

    @Test
    void allowMember() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}", projectId())
                        .header(AUTHORIZATION, member()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.owner").value("admin@operis.test"));
    }

    @Test
    void denyNonMember() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}", projectId())
                        .header(AUTHORIZATION, token("peter@operis.test", "PeterDemo2026!")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_PROJECT_MEMBER"));
    }
}
