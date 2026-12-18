package fr.jrlelo.operis.service;

import fr.jrlelo.operis.dto.ApiDtos.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "operis.demo.enabled=true")
@ActiveProfiles("test")
@Transactional
abstract class MockMvcIntegrationSupport {
    @Autowired protected MockMvc restMockMvc;
    @Autowired private AccountService accounts;
    @Autowired private ProjectService projects;

    protected String admin() {
        return token("admin@operis.test", "AdminDemo2026!");
    }

    protected String member() {
        return token("user@operis.test", "UserDemo2026!");
    }

    protected String token(String email, String password) {
        return "Bearer " + accounts.login(new LoginRequest(email, password)).accessToken();
    }

    protected long projectId() {
        return projects.list("admin@operis.test", false).getFirst().id();
    }
}
