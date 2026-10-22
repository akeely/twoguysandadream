package com.twoguysandadream.app;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End to end scenarios: real users' browsers, through security and the REST API, with auctions closed by the
 * application's scheduled job.
 */
@DisplayName("Running an auction")
public class AuctionScenarioTest extends AppTestSupport {

    private static final long LEAGUE_ID = 1;
    private static final long ALICE_ID = 1;
    private static final long BOB_ID = 2;
    private static final long ALICES_TEAM = 11;
    private static final long BOBS_TEAM = 12;
    private static final int PLAYER = 100;
    private static final int OTHER_PLAYER = 101;

    private static final String ALICE = "alice@example.com";
    private static final String BOB = "bob@example.com";
    private static final String CAROL = "carol@example.com";

    /**
     * Short enough for auctions to end during the test.
     */
    private static final int AUCTION_LENGTH_SECONDS = 2;
    private static final Duration AUCTION_CLOSED_TIMEOUT = Duration.ofSeconds(10);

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
            + "VALUES (?, 'League', ?, '100', ?, 2, 1)", LEAGUE_ID, ALICE_ID, AUCTION_LENGTH_SECONDS);
        jdbc.update("INSERT INTO teams (id, ownerid, leagueid, name, num_adds) VALUES (?, ?, ?, 'Alice''s team', 2), "
            + "(?, ?, ?, 'Bob''s team', 2)", ALICES_TEAM, ALICE_ID, LEAGUE_ID, BOBS_TEAM, BOB_ID, LEAGUE_ID);
        jdbc.update("INSERT INTO players (playerid, name, sport, position, team, `rank`, active, yahooid) VALUES "
            + "(?, 'Player', 'baseball', 'C', 'BOS', 1, 1, 0), (?, 'Other Player', 'baseball', 'SS', 'NYY', 2, 1, 0)",
            PLAYER, OTHER_PLAYER);
    }

    @Test
    @DisplayName("a nominated player goes to the highest bidder when the auction ends")
    void highestBidderWins() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);
        Browser bob = Browser.logIn(mockMvc, BOB);

        // When Alice nominates a player
        alice.nominate(LEAGUE_ID, PLAYER).andExpect(status().isOk());

        // Then the player is up for auction at $0.50, led by Alice, and she has used one of her adds
        alice.openBids(LEAGUE_ID)
            .andExpect(jsonPath("$[*].player.id").value(contains(PLAYER)))
            .andExpect(jsonPath("$[0].teamId").value((int) ALICES_TEAM))
            .andExpect(jsonPath("$[0].amount", closeTo(0.5, 0.001), Double.class));
        alice.myTeam(LEAGUE_ID).andExpect(jsonPath("$.statistics.adds").value(1));
        alice.availablePlayers(LEAGUE_ID).andExpect(jsonPath("$[*].id").value(contains(OTHER_PLAYER)));

        // When Bob bids, and Alice outbids him
        bob.bid(LEAGUE_ID, PLAYER, "5").andExpect(status().isOk());
        alice.bid(LEAGUE_ID, PLAYER, "6").andExpect(status().isOk());

        // Then when the auction ends, Alice wins the player for $6 and gets her add back
        await().atMost(AUCTION_CLOSED_TIMEOUT).untilAsserted(() -> alice.myTeam(LEAGUE_ID)
            .andExpect(jsonPath("$.roster[*].player.id").value(contains(PLAYER))));
        alice.myTeam(LEAGUE_ID)
            .andExpect(jsonPath("$.roster[0].cost", closeTo(6, 0.001), Double.class))
            .andExpect(jsonPath("$.statistics.adds").value(2));
        bob.myTeam(LEAGUE_ID).andExpect(jsonPath("$.roster").value(empty()));
        alice.openBids(LEAGUE_ID).andExpect(jsonPath("$").value(empty()));
        alice.availablePlayers(LEAGUE_ID).andExpect(jsonPath("$[*].id").value(not(hasItem(PLAYER))));
    }

    @Test
    @DisplayName("a bid that doesn't beat the current bid is rejected and the leader is unchanged")
    void lowBidRejected() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);
        Browser bob = Browser.logIn(mockMvc, BOB);
        alice.nominate(LEAGUE_ID, PLAYER).andExpect(status().isOk());
        alice.bid(LEAGUE_ID, PLAYER, "5").andExpect(status().isOk());

        bob.bid(LEAGUE_ID, PLAYER, "5").andExpect(status().isBadRequest());

        alice.openBids(LEAGUE_ID)
            .andExpect(jsonPath("$[0].teamId").value((int) ALICES_TEAM))
            .andExpect(jsonPath("$[0].amount", closeTo(5, 0.001), Double.class));
    }

    @Test
    @DisplayName("pausing the draft keeps auctions open, and resuming it restarts them")
    void pauseAndResume() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);
        Browser bob = Browser.logIn(mockMvc, BOB);
        alice.nominate(LEAGUE_ID, PLAYER).andExpect(status().isOk());

        // When Alice, the commissioner, pauses the draft
        alice.changeDraftStatus(LEAGUE_ID, "paused").andExpect(status().isOk());

        // Then the auction stays open past when it would have ended
        await().during(Duration.ofSeconds(AUCTION_LENGTH_SECONDS + 1)).atMost(Duration.ofSeconds(5))
            .untilAsserted(() -> alice.openBids(LEAGUE_ID)
                .andExpect(jsonPath("$[*].player.id").value(contains(PLAYER))));

        // And bids are still accepted
        bob.bid(LEAGUE_ID, PLAYER, "1").andExpect(status().isOk());

        // When she resumes the draft, the auction restarts and ends, and Bob wins the player
        alice.changeDraftStatus(LEAGUE_ID, "open").andExpect(status().isOk());
        await().atMost(AUCTION_CLOSED_TIMEOUT).untilAsserted(() -> bob.myTeam(LEAGUE_ID)
            .andExpect(jsonPath("$.roster[*].player.id").value(contains(PLAYER))));
    }

    @Test
    @DisplayName("the commissioner can put a player up for auction without bidding on them")
    void commissionerNomination() throws Exception {

        Browser alice = Browser.logIn(mockMvc, ALICE);
        Browser bob = Browser.logIn(mockMvc, BOB);

        alice.nominateAsCommissioner(LEAGUE_ID, PLAYER).andExpect(status().isOk());

        // Then the player is up for auction with no leading team, and Alice hasn't used an add
        alice.openBids(LEAGUE_ID)
            .andExpect(jsonPath("$[*].player.id").value(contains(PLAYER)))
            .andExpect(jsonPath("$[0].teamId").doesNotExist());
        alice.myTeam(LEAGUE_ID).andExpect(jsonPath("$.statistics.adds").value(2));

        // And anyone can make the first bid, and win the player
        bob.bid(LEAGUE_ID, PLAYER, "0.5").andExpect(status().isOk());
        await().atMost(AUCTION_CLOSED_TIMEOUT).untilAsserted(() -> bob.myTeam(LEAGUE_ID)
            .andExpect(jsonPath("$.roster[*].player.id").value(contains(PLAYER))));
    }

    @Nested
    @DisplayName("only lets users")
    class Permissions {

        @Test
        @DisplayName("bid and nominate in leagues they have a team in")
        void ownLeagueOnly() throws Exception {

            Browser alice = Browser.logIn(mockMvc, ALICE);
            Browser carol = Browser.logIn(mockMvc, CAROL);
            alice.nominate(LEAGUE_ID, PLAYER).andExpect(status().isOk());

            carol.bid(LEAGUE_ID, PLAYER, "5").andExpect(status().isNotFound());
            carol.nominate(LEAGUE_ID, OTHER_PLAYER).andExpect(status().isNotFound());

            alice.openBids(LEAGUE_ID)
                .andExpect(jsonPath("$[*].player.id").value(contains(PLAYER)))
                .andExpect(jsonPath("$[0].teamId").value((int) ALICES_TEAM));
        }

        @Test
        @DisplayName("pause the draft or nominate as the commissioner if they are the commissioner")
        void commissionerOnly() throws Exception {

            Browser bob = Browser.logIn(mockMvc, BOB);

            bob.changeDraftStatus(LEAGUE_ID, "paused").andExpect(status().isForbidden());
            bob.nominateAsCommissioner(LEAGUE_ID, PLAYER).andExpect(status().isForbidden());

            bob.openBids(LEAGUE_ID).andExpect(jsonPath("$").value(empty()));
        }

        @Test
        @DisplayName("make changes from the auction's own page")
        void csrfProtected() throws Exception {

            Browser alice = Browser.logIn(mockMvc, ALICE);
            alice.nominate(LEAGUE_ID, PLAYER).andExpect(status().isOk());

            alice.bidWithoutCsrfToken(LEAGUE_ID, PLAYER, "5").andExpect(status().isForbidden());

            alice.openBids(LEAGUE_ID).andExpect(jsonPath("$[0].amount", closeTo(0.5, 0.001), Double.class));
        }
    }
}
