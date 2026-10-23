package com.twoguysandadream.app;

import static org.hamcrest.Matchers.endsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Smoke test that the full application context starts against MySQL, including running the Flyway migrations.
 */
@DisplayName("The application")
public class ApplicationTest extends AppTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private Flyway flyway;

    @Test
    @DisplayName("migrates the database to the latest schema on startup")
    public void testMigrations_applied() {

        MigrationInfo[] migrations = flyway.info().all();
        assertEquals(migrations[migrations.length - 1].getVersion(), flyway.info().current().getVersion(),
            "The latest migration should be applied.");
        assertEquals(0, flyway.info().pending().length, "All migrations should be applied.");
    }

    @Test
    @DisplayName("sends users who aren't logged in to log in with Google")
    public void testApi_requiresLogin() throws Exception {

        mockMvc.perform(get("/api/league/1"))
            .andExpect(status().is3xxRedirection())
            .andExpect(header().string("Location", endsWith("/oauth2/authorization/google")));
    }
}
