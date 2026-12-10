package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.twoguysandadream.core.LeagueSummary;
import com.twoguysandadream.core.RosteredPlayer;
import com.twoguysandadream.core.Team;

@DisplayName("Teams")
public class TeamDaoTest extends DaoTestSupport {

    @Autowired
    private TeamDao teamDao;

    @Autowired
    private RosteredPlayerDao rosteredPlayerDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, 30, 10);
        insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);
    }

    @Test
    @DisplayName("are listed for their league only")
    void listedByLeague() {

        insertTeam(LEAGUE_ID, TEAM_ID, TEAM_ID, 1);
        insertTeam(LEAGUE_ID, OTHER_TEAM_ID, OTHER_TEAM_ID, 1);
        insertTeam(OTHER_LEAGUE_ID, 200, 200, 1);

        assertEquals(Set.of(TEAM_ID, OTHER_TEAM_ID),
            teamDao.findAll(LEAGUE_ID).stream().map(Team::id).collect(Collectors.toSet()));
    }

    @Test
    @DisplayName("belong to the commissioner when owned by the league's owner")
    void commissioner() {

        insertTeam(LEAGUE_ID, TEAM_ID, OWNER_ID, 1);
        insertTeam(LEAGUE_ID, OTHER_TEAM_ID, OTHER_TEAM_ID, 1);

        assertTrue(team(TEAM_ID).commissioner());
        assertFalse(team(OTHER_TEAM_ID).commissioner());
    }

    @Test
    @DisplayName("can be found by their owner")
    void findByOwner() {

        insertTeam(LEAGUE_ID, TEAM_ID, OWNER_ID, 1);
        insertTeam(OTHER_LEAGUE_ID, OTHER_TEAM_ID, OWNER_ID, 1);

        assertEquals(TEAM_ID, teamDao.findByOwner(LEAGUE_ID, OWNER_ID).map(Team::id).orElse(null));
        assertTrue(teamDao.findByOwner(LEAGUE_ID, 999).isEmpty());
    }

    @Test
    @DisplayName("list the leagues an owner belongs to, newest first")
    void leaguesByOwner() {

        insertTeam(LEAGUE_ID, TEAM_ID, OWNER_ID, 1);
        insertTeam(OTHER_LEAGUE_ID, OTHER_TEAM_ID, OWNER_ID, 1);

        assertEquals(List.of(new LeagueSummary(OTHER_LEAGUE_ID, "league" + OTHER_LEAGUE_ID),
                new LeagueSummary(LEAGUE_ID, "league" + LEAGUE_ID)),
            teamDao.findLeaguesByOwner(OWNER_ID));
    }

    @Nested
    @DisplayName("have a roster")
    class Rosters {

        @Test
        @DisplayName("with each player they won, at the winning price")
        void wonPlayers() {

            insertTeam(TEAM_ID, 1);
            insertPlayer(PLAYER_ID);

            rosteredPlayerDao.save(LEAGUE_ID, TEAM_ID, new RosteredPlayer(player(PLAYER_ID), new BigDecimal("12.5")));

            List<RosteredPlayer> roster = List.copyOf(team(TEAM_ID).roster());
            assertEquals(1, roster.size());
            assertEquals(PLAYER_ID, roster.get(0).player().id());
            assertEquals("player" + PLAYER_ID, roster.get(0).player().name());
            assertEquals(0, new BigDecimal("12.5").compareTo(roster.get(0).cost()));
        }

        @Test
        @DisplayName("of only the players they won in that league")
        void onlyThisLeague() {

            insertTeam(TEAM_ID, 1);
            insertTeam(OTHER_TEAM_ID, 1);
            insertPlayer(PLAYER_ID);
            insertPlayer(PLAYER_ID + 1);
            insertRosteredPlayer(LEAGUE_ID, OTHER_TEAM_ID, PLAYER_ID, "3");
            insertRosteredPlayer(OTHER_LEAGUE_ID, TEAM_ID, PLAYER_ID + 1, "3");

            assertTrue(team(TEAM_ID).roster().isEmpty());
            assertEquals(1, team(OTHER_TEAM_ID).roster().size());
        }
    }

    @Nested
    @DisplayName("have adds")
    class Adds {

        @Test
        @DisplayName("that go up by one when the team wins a player")
        void incremented() {

            insertTeam(TEAM_ID, 1);

            teamDao.incrementAdds(LEAGUE_ID, TEAM_ID);

            assertEquals(2, team(TEAM_ID).adds());
        }

        @Test
        @DisplayName("that go down by one when the team nominates a player")
        void decremented() {

            insertTeam(TEAM_ID, 1);

            assertTrue(teamDao.decrementAdds(LEAGUE_ID, TEAM_ID), "Decrement should succeed.");

            assertEquals(0, team(TEAM_ID).adds());
        }

        @Test
        @DisplayName("that can't go below zero")
        void notBelowZero() {

            insertTeam(TEAM_ID, 0);

            assertFalse(teamDao.decrementAdds(LEAGUE_ID, TEAM_ID), "Decrement should fail.");

            assertEquals(0, team(TEAM_ID).adds(), "Adds should not go negative.");
        }

        @Test
        @DisplayName("that can be set by the commissioner")
        void setDirectly() {

            insertTeam(TEAM_ID, 1);

            assertTrue(teamDao.updateAdds(LEAGUE_ID, TEAM_ID, 9), "Update should succeed.");

            assertEquals(9, team(TEAM_ID).adds());
        }

        @Test
        @DisplayName("that can only be set for a team in the league")
        void onlyInLeague() {

            insertTeam(OTHER_LEAGUE_ID, TEAM_ID, TEAM_ID, 1);

            assertFalse(teamDao.updateAdds(LEAGUE_ID, TEAM_ID, 9), "Update should fail.");

            assertEquals(1, teamDao.findOne(OTHER_LEAGUE_ID, TEAM_ID).orElseThrow().adds());
        }
    }

    private Team team(long teamId) {

        return teamDao.findOne(LEAGUE_ID, teamId).orElseThrow(AssertionError::new);
    }
}
