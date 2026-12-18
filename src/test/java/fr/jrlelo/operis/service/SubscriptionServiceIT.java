package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link SubscriptionService}. */
@AutoConfigureMockMvc
class SubscriptionServiceIT extends MockMvcIntegrationSupport {

    @Test
    void enablePremium() throws Exception {
        restMockMvc.perform(put("/api/me/subscription")
                        .header(AUTHORIZATION, member())
                        .contentType(APPLICATION_JSON)
                        .content("{\"plan\":\"PREMIUM\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.csvExport").value(true));
    }

    @Test
    void freePlanExcludesCsv() throws Exception {
        restMockMvc.perform(get("/api/me/subscription")
                        .header(AUTHORIZATION, member()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.csvExport").value(false));
    }
}
