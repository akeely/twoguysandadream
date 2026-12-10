package com.twoguysandadream.app;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.twoguysandadream.testsupport.MySqlTestContainer;

/**
 * Runs the whole application, including security, Flyway migrations, and the scheduled auction closing, against
 * MySQL. Tests that extend this share one application context.
 */
@SpringBootTest(classes = Application.class, properties = {
    "spring.security.oauth2.client.registration.google.client-id=test-client",
    "spring.security.oauth2.client.registration.google.client-secret=test-secret",
})
@AutoConfigureMockMvc
public abstract class AppTestSupport {

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {

        // A separate database from the DAO tests, since the application's scheduled jobs run in the background.
        registry.add("spring.datasource.url", () -> MySqlTestContainer.jdbcUrl("app"));
        registry.add("spring.datasource.username", MySqlTestContainer::username);
        registry.add("spring.datasource.password", MySqlTestContainer::password);
    }
}
