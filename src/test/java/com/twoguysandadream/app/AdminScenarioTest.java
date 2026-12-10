package com.twoguysandadream.app;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

/**
 * Administrators create leagues through the admin tools, and other users cannot.
 */
@DisplayName("Admin tools")
public class AdminScenarioTest extends AppTestSupport {

    private static final long ADMIN_ID = 1;
    private static final long USER_ID = 2;

    private static final String ADMIN = "admin@example.com";
    private static final String USER = "user@example.com";

    private static final String NEW_LEAGUE = """
            {
              "name": "New League",
              "sport": "football",
              "draftType": "auction",
              "salaryCap": 200,
              "auctionLength": 15,
              "bidTimeExtension": 10,
              "bidTimeBuffer": 5,
              "rosterSize": 8,
              "ownerId": 1,
              "teams": [
                { "userId": 1, "name": "Admin Team" },
                { "userId": 2, "name": "User Team" }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSource dataSource;

    private JdbcTemplate jdbc;

    @BeforeEach
    public void givenAnAdminAndAnotherUser() {

        jdbc = new JdbcTemplate(dataSource);
        List.of("leagues", "positions", "teams", "players", "auction_players", "players_won", "passwd")
                .forEach(table -> jdbc.execute("TRUNCATE TABLE " + table));

        jdbc.update("INSERT INTO passwd (id, name, email, is_admin) VALUES (?, 'Admin', ?, TRUE), "
                + "(?, 'User', ?, FALSE)", ADMIN_ID, ADMIN, USER_ID, USER);
    }

    @Test
    @DisplayName("let an administrator create a league for selected users")
    void createLeague() throws Exception {

        Browser admin = Browser.logIn(mockMvc, ADMIN);

        admin.adminUsers()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].username").value(hasItem(USER)));

        MvcResult created = admin.createLeague(NEW_LEAGUE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New League"))
                .andReturn();

        Number leagueId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        Browser user = Browser.logIn(mockMvc, USER);
        user.league(leagueId.longValue())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New League"))
                .andExpect(jsonPath("$.teams.length()").value(2))
                .andExpect(jsonPath("$.teams[*].commissioner").value(hasItem(true)));
    }

    @Test
    @DisplayName("are forbidden for other users")
    void forbiddenForOtherUsers() throws Exception {

        Browser user = Browser.logIn(mockMvc, USER);

        user.adminUsers().andExpect(status().isForbidden());
        user.createLeague(NEW_LEAGUE).andExpect(status().isForbidden());

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM leagues", Integer.class),
                "A non-admin should not be able to create a league.");
    }
}
