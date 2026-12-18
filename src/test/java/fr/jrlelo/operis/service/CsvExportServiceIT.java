package fr.jrlelo.operis.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests HTTP de {@link CsvExportService}. */
@AutoConfigureMockMvc
class CsvExportServiceIT extends MockMvcIntegrationSupport {

    @Test
    void rejectFreeMember() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}/export/csv", projectId())
                        .param("status", "DONE").param("startDate", "2024-01-01").param("endDate", "2024-01-31")
                        .header(AUTHORIZATION, member()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("PREMIUM_REQUIRED"));
    }

    @Test
    void rejectInvertedDates() throws Exception {
        restMockMvc.perform(get("/api/projects/{id}/export/csv", projectId())
                        .param("status", "DONE").param("startDate", "2024-02-01").param("endDate", "2024-01-31")
                        .header(AUTHORIZATION, admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PERIOD"));
    }
}
