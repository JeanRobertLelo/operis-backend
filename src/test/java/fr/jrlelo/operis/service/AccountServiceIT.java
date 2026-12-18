package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link AccountService}. */
@AutoConfigureMockMvc
class AccountServiceIT extends MockMvcIntegrationSupport {

    @Test
    void updateProfile() throws Exception {
        restMockMvc.perform(put("/api/me/profile")
                        .header(AUTHORIZATION, admin())
                        .contentType(APPLICATION_JSON)
                        .content("{\"firstName\":\"Anne\",\"lastName\":\"Martin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Anne"));
    }

    @Test
    void rejectAnonymousProfile() throws Exception {
        restMockMvc.perform(get("/api/me/profile"))
                .andExpect(status().isUnauthorized());
    }
}
