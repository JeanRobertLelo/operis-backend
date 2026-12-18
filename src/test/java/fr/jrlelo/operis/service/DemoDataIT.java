package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link DemoData}. */
@AutoConfigureMockMvc
class DemoDataIT extends MockMvcIntegrationSupport {
    @Autowired private DemoData demoData;

    @Test
    void rerunDoesNotDuplicateAccounts() throws Exception {
        demoData.run(null);
        restMockMvc.perform(get("/api/admin/accounts")
                        .header(AUTHORIZATION, admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void seedMemberProfile() throws Exception {
        restMockMvc.perform(get("/api/me/profile")
                        .header(AUTHORIZATION, member()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Thomas"));
    }
}
