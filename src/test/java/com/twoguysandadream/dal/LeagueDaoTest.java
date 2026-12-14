package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Iterables;
import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueSettings;
import com.twoguysandadream.core.NewLeague;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.resources.MissingResourceException;

@DisplayName("Leagues")
public class LeagueDaoTest extends DaoTestSupport {

    private static final long AUCTION_LENGTH = 60;
    private static final long BID_TIME_EXTENSION = 30;
    private static final long BID_TIME_BUFFER = 10;

    @Autowired
    private LeagueDao leagueDao;

    @BeforeEach
    public void setUp() {

        insertLeague(AUCTION_LENGTH, BID_TIME_EXTENSION, BID_TIME_BUFFER);
    }

    @Test
    @DisplayName("are read with their teams, open auctions, budget, and draft status")
    void readLeague() {

        insertTeam(TEAM_ID, 1);
        insertPlayer(PLAYER_ID);
        insertAuction(PLAYER_ID, TEAM_ID, "2", secondsFromNow(30));

        League league = league();

        assertEquals("league" + LEAGUE_ID, league.getName());
        assertEquals(TEAM_ID, Iterables.getOnlyElement(league.getTeams()).id());
        assertEquals(PLAYER_ID, Iterables.getOnlyElement(league.getAuctionBoard()).player().id());
        assertEquals(0, new BigDecimal("100").compareTo(league.getSettings().getBudget()));
        assertEquals(League.DraftStatus.OPEN, league.getDraftStatus());
        assertEquals(League.DraftType.AUCTION, league.getDraftType());
    }

    @Test
    @DisplayName("have a roster size of the sport's base roster plus the league's extra positions")
    void rosterSize() {

        jdbcTemplate.update("INSERT INTO positions (leagueid, position) VALUES (?, 'UTIL'), (?, 'BN')", LEAGUE_ID,
            LEAGUE_ID);

        // Baseball rosters have 8 base positions.
        assertEquals(10, settings().getRosterSize());
    }

    @Test
    @DisplayName("that don't exist aren't found")
    void unknownLeague() {

        assertTrue(leagueDao.findOne(OTHER_LEAGUE_ID).isEmpty());
        assertFalse(leagueDao.existsByName("unknown"));
    }

    @Test
    @DisplayName("can be created with teams, a commissioner, and extra roster spots")
    void createLeague() {

        long otherOwnerId = OWNER_ID + 1;
        jdbcTemplate.update("INSERT INTO passwd (id, name, email) VALUES (?, 'Owner', 'owner@example.com'), "
                + "(?, 'Other Owner', 'other@example.com')", OWNER_ID, otherOwnerId);

        long leagueId = leagueDao.create(new NewLeague("New League", "football", League.DraftType.AUCTION,
                new BigDecimal("200"), 20, 5, 2, 8, OWNER_ID, List.of(
                        new NewLeague.NewTeam(OWNER_ID, "Owner's Team"),
                        new NewLeague.NewTeam(otherOwnerId, "Other Team"))));

        League league = leagueDao.findOne(leagueId).orElseThrow();
        assertEquals("New League", league.getName());
        assertEquals(new BigDecimal("200"), league.getSettings().getBudget());
        assertEquals(8, league.getSettings().getRosterSize(), "Football has 6 base spots plus 2 extra.");
        assertEquals(2, league.getTeams().size());
        assertEquals(1, league.getTeams().stream().filter(Team::commissioner).count());
        assertTrue(league.getTeams().stream()
                .filter(Team::commissioner)
                .anyMatch(team -> "Owner's Team".equals(team.name())));
        assertTrue(leagueDao.existsByName("New League"));
        assertFalse(leagueDao.existsByName("Unknown League"));
    }

    @Test
    @DisplayName("can have their draft timing changed")
    void updateSettings() throws Exception {

        leagueDao.updateSettings(LEAGUE_ID, 90, 45, 15);

        LeagueSettings settings = settings();
        assertEquals(90, settings.auctionLengthSeconds());
        assertEquals(45, settings.bidTimeExtensionSeconds());
        assertEquals(15, settings.bidTimeBufferSeconds());
    }

    @Test
    @DisplayName("can't have their draft timing changed if they don't exist")
    void updateSettingsUnknownLeague() {

        assertThrows(MissingResourceException.class,
            () -> leagueDao.updateSettings(OTHER_LEAGUE_ID, 90, 45, 15));
    }

    @Nested
    @DisplayName("time their auctions with the stored bid extension and buffer")
    class Timing {

        @Test
        @DisplayName("so a bid with more time left than the buffer doesn't change the expiration")
        void outsideBuffer() {

            long existingExpiration = secondsFromNow(BID_TIME_BUFFER + 10);

            assertEquals(existingExpiration, settings().getExpirationTime(existingExpiration),
                "Expiration should not be extended.");
        }

        @Test
        @DisplayName("so a bid with less time left than the buffer extends the auction")
        void insideBuffer() {

            long expiration = settings().getExpirationTime(secondsFromNow(BID_TIME_BUFFER - 5));

            assertAboutSecondsFromNow(BID_TIME_EXTENSION, expiration);
        }
    }

    @Nested
    @DisplayName("can have their draft")
    class DraftStatus {

        @BeforeEach
        public void setUp() {

            insertTeam(TEAM_ID, 1);
            insertPlayer(PLAYER_ID);
        }

        @Test
        @DisplayName("paused, which stops open auctions from expiring")
        void pause() throws Exception {

            insertAuction(PLAYER_ID, TEAM_ID, "2", secondsFromNow(5));

            leagueDao.updateDraftStatus(LEAGUE_ID, League.DraftStatus.PAUSED);

            League league = league();
            assertEquals(League.DraftStatus.PAUSED, league.getDraftStatus());
            long expiration = Iterables.getOnlyElement(league.getAuctionBoard()).expirationTime();
            assertTrue(expiration > System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1),
                "Open auctions should not expire while the draft is paused.");
        }

        @Test
        @DisplayName("resumed, which restarts open auctions with the full auction length")
        void resume() throws Exception {

            jdbcTemplate.update("UPDATE leagues SET draft_status = 'paused' WHERE id = ?", LEAGUE_ID);
            insertAuction(PLAYER_ID, TEAM_ID, "2", secondsFromNow(-600));

            leagueDao.updateDraftStatus(LEAGUE_ID, League.DraftStatus.OPEN);

            League league = league();
            assertEquals(League.DraftStatus.OPEN, league.getDraftStatus());
            assertAboutSecondsFromNow(AUCTION_LENGTH,
                Iterables.getOnlyElement(league.getAuctionBoard()).expirationTime());
        }

        @Test
        @DisplayName("closed, without changing open auctions")
        void close() throws Exception {

            long expiration = secondsFromNow(30);
            insertAuction(PLAYER_ID, TEAM_ID, "2", expiration);

            leagueDao.updateDraftStatus(LEAGUE_ID, League.DraftStatus.CLOSED);

            League league = league();
            assertEquals(League.DraftStatus.CLOSED, league.getDraftStatus());
            assertEquals(expiration, Iterables.getOnlyElement(league.getAuctionBoard()).expirationTime());
        }

        @Test
        @DisplayName("changed only if the league exists")
        void unknownLeague() {

            assertThrows(MissingResourceException.class,
                () -> leagueDao.updateDraftStatus(OTHER_LEAGUE_ID, League.DraftStatus.PAUSED));
        }

        @Test
        @DisplayName("closed, which finalizes the drafted roster")
        void closeFinalizesRoster() throws Exception {

            insertRosteredPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID, "5");

            leagueDao.updateDraftStatus(LEAGUE_ID, League.DraftStatus.CLOSED);

            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM final_rosters "
                    + "WHERE leagueid = ? AND teamid = ? AND playerid = ?", Integer.class,
                LEAGUE_ID, TEAM_ID, PLAYER_ID);
            assertEquals(1, count);
        }
    }

    private League league() {

        return leagueDao.findOne(LEAGUE_ID).orElseThrow(AssertionError::new);
    }

    private LeagueSettings settings() {

        return league().getSettings();
    }

    private static long secondsFromNow(long seconds) {

        return System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(seconds);
    }

    private static void assertAboutSecondsFromNow(long seconds, long actualMillis) {

        long expected = secondsFromNow(seconds);
        assertTrue(Math.abs(expected - actualMillis) < 2000,
            "Expected about " + seconds + "s from now, but was " + (actualMillis - expected) + "ms off.");
    }
}
