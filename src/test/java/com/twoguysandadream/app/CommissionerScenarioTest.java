package com.twoguysandadream.app;

import static org.hamcrest.Matchers.hasItem;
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

/**
 * Commissioners change their league's draft settings from the commissioner tools page, and other users cannot.
 */
@DisplayName("Commissioner tools")
public class CommissionerScenarioTest extends AppTestSupport {

    private static final long LEAGUE_ID = 1;
    private static final long ALICE_ID = 1;
    private static final long BOB_ID = 2;
    private static final long ALICES_TEAM = 11;
    private static final long BOBS_TEAM = 12;

    private static final String ALICE = "alice@example.com";
    private static final String BOB = "bob@example.com";
    private static final String CAROL = "carol@example.com";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    public void givenALeagueRunByAliceWithBobAsAnotherOwner() {

        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        List.of("leagues", "positions", "teams", "players", "auction_players", "players_won", "passwd")
                .forEach(table -> jdbc.execute("TRUNCATE TABLE " + table));

        jdbc.update("INSERT INTO passwd (id, name, email) VALUES (?, 'Alice', ?), (?, 'Bob', ?)",
                ALICE_ID, ALICE, BOB_ID, BOB);
        jdbc.update("INSERT INTO leagues (id, name, ownerid, salary_cap, auction_length, bid_time_ext, bid_time_buff) "
                + "VALUES (?, 'League', ?, '100', 60, 30, 10)", LEAGUE_ID, ALICE_ID);
        jdbc.update("INSERT INTO teams (id, ownerid, leagueid, name, num_adds) VALUES (?, ?, ?, 'Alice''s team', 2), "
                + "(?, ?, ?, 'Bob''s team', 3)", ALICES_TEAM, ALICE_ID, LEAGUE_ID, BOBS_TEAM, BOB_ID, LEAGUE_ID);
    }

    @Test
    @DisplayName("let the commissioner see and change the draft times and team adds")
    void changeSettingsAndAdds() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);

        alice.commissioner(LEAGUE_ID)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paused").value(false))
                .andExpect(jsonPath("$.auctionLength").value(60))
                .andExpect(jsonPath("$.bidTimeExtension").value(30))
                .andExpect(jsonPath("$.bidTimeBuffer").value(10))
                .andExpect(jsonPath("$.teams.length()").value(2));

        alice.changeCommissionerSettings(LEAGUE_ID, 120, 45, 12)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.auctionLength").value(120))
                .andExpect(jsonPath("$.bidTimeExtension").value(45))
                .andExpect(jsonPath("$.bidTimeBuffer").value(12));

        alice.changeTeamAdds(LEAGUE_ID, BOBS_TEAM, 7)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teams[?(@.id == " + BOBS_TEAM + ")].adds", hasItem(7)));

        Browser bob = Browser.logIn(mockMvc, BOB);
        bob.myTeam(LEAGUE_ID).andExpect(jsonPath("$.statistics.adds").value(7));
    }

    @Test
    @DisplayName("let the commissioner pause and resume the draft")
    void pauseAndResume() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);

        alice.changeCommissionerStatus(LEAGUE_ID, "paused")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paused").value(true));

        alice.league(LEAGUE_ID).andExpect(jsonPath("$.paused").value(true));

        alice.changeCommissionerStatus(LEAGUE_ID, "open")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paused").value(false));

        alice.league(LEAGUE_ID).andExpect(jsonPath("$.paused").value(false));
    }

    @Test
    @DisplayName("are forbidden for other users")
    void forbiddenForOtherUsers() throws Exception {

        Browser bob = Browser.logIn(mockMvc, BOB);

        bob.commissioner(LEAGUE_ID).andExpect(status().isForbidden());
        bob.changeCommissionerSettings(LEAGUE_ID, 120, 45, 12).andExpect(status().isForbidden());
        bob.changeTeamAdds(LEAGUE_ID, BOBS_TEAM, 7).andExpect(status().isForbidden());
        bob.changeCommissionerStatus(LEAGUE_ID, "paused").andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("are forbidden for users without a team in the league")
    void forbiddenWithoutTeam() throws Exception {

        Browser carol = Browser.logIn(mockMvc, CAROL);

        carol.commissioner(LEAGUE_ID).andExpect(status().isForbidden());
        carol.changeCommissionerSettings(LEAGUE_ID, 120, 45, 12).andExpect(status().isForbidden());
    }
}
