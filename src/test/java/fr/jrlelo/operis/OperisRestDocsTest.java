package fr.jrlelo.operis;

import fr.jrlelo.operis.dto.ApiDtos.LoginRequest;
import fr.jrlelo.operis.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.restdocs.RestDocumentationContextProvider;
import org.springframework.restdocs.RestDocumentationExtension;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.*;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "operis.demo.enabled=true")
@ActiveProfiles("test")
@ExtendWith(RestDocumentationExtension.class)
class OperisRestDocsTest {
    @Autowired AccountService accounts;
    private MockMvc mvc;
    private String admin;

    @BeforeEach
    void setup(@Autowired WebApplicationContext context, @Autowired FilterChainProxy security,
               RestDocumentationContextProvider docs) {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(security)
                .apply(configuration(docs))
                .build();
        admin = token("admin@operis.test", "AdminDemo2026!");
    }

    private org.springframework.restdocs.mockmvc.MockMvcRestDocumentationConfigurer configuration(RestDocumentationContextProvider docs) {
        var config = documentationConfiguration(docs);
        config.operationPreprocessors()
                        .withRequestDefaults(modifyHeaders().set("Authorization", "Bearer <JWT>"))
                        .withResponseDefaults(prettyPrint());
        return config;
    }

    private String token(String email, String password) {
        return "Bearer " + accounts.login(new LoginRequest(email, password)).accessToken();
    }

    @Test
    void authenticatedAccount() throws Exception {
        mvc.perform(get("/api/me").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andDo(document("account"));
    }

    @Test
    void demoProjects() throws Exception {
        mvc.perform(get("/api/projects").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Refonte portail client"))
                .andDo(document("projects"));
    }

    private long projectId() {
        return projects.list("admin@operis.test", false).getFirst().id();
    }

    @Autowired fr.jrlelo.operis.service.ProjectService projects;

    @Test
    void privateProject() throws Exception {
        mvc.perform(get("/api/projects/{id}", projectId())
                        .header("Authorization", token("peter@operis.test", "PeterDemo2026!")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_PROJECT_MEMBER"))
                .andDo(document("access"));
    }

    @Test
    void seededTasks() throws Exception {
        mvc.perform(get("/api/projects/{id}/tasks", projectId()).header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].status").value("DONE"))
                .andDo(document("tasks"));
    }

    @Test
    void premiumSubscription() throws Exception {
        mvc.perform(get("/api/me/subscription").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("PREMIUM"))
                .andExpect(jsonPath("$.csvExport").value(true))
                .andDo(document("subscription"));
    }

    @Test
    void exportCompletedTasks() throws Exception {
        mvc.perform(get("/api/projects/{id}/export/csv", projectId()).header("Authorization", admin)
                        .queryParam("status", "DONE").queryParam("startDate", "2024-01-01")
                        .queryParam("endDate", "2024-01-31"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Analyser les besoins")))
                .andDo(document("csv"));
    }
}
