package com.twoguysandadream.app;

import static org.hamcrest.Matchers.endsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.testsupport.MySqlTestContainer;

/**
 * Smoke test that the full application context starts against MySQL, including running the Flyway migrations.
 */
@SpringBootTest(classes = Application.class, properties = {
    "spring.security.oauth2.client.registration.google.client-id=test-client",
    "spring.security.oauth2.client.registration.google.client-secret=test-secret",
})
@AutoConfigureMockMvc
public class ApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Flyway flyway;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {

        // A separate database from the DAO tests, since the application's scheduled jobs run in the background.
        registry.add("spring.datasource.url", () -> MySqlTestContainer.jdbcUrl("app"));
        registry.add("spring.datasource.username", MySqlTestContainer::username);
        registry.add("spring.datasource.password", MySqlTestContainer::password);
    }

    @Test
    public void testMigrations_applied() {

        assertEquals("1.4", flyway.info().current().getVersion().getVersion(), "Unexpected schema version.");
        assertEquals(0, flyway.info().pending().length, "All migrations should be applied.");
    }

    @Test
    public void testApi_requiresLogin() throws Exception {

        mockMvc.perform(get("/api/league/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(header().string("Location", endsWith("/oauth2/authorization/google")));
    }
}
