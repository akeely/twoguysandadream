package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.twoguysandadream.core.Player;

@DisplayName("The players available in a league")
public class PlayerDaoTest extends DaoTestSupport {

    private static final long FUTURE = Long.MAX_VALUE / 2;

    @Autowired
    private PlayerDao playerDao;

    @BeforeEach
    public void setUp() {

        // Both leagues are baseball leagues, the default sport.
        insertLeague(60, 30, 10);
        insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);
        insertTeam(TEAM_ID, 1);
    }

    @Test
    @DisplayName("are the league's active players, best ranked first")
    void activePlayersByRank() {

        insertPlayer(1, "baseball", 3, true);
        insertPlayer(2, "baseball", 1, true);
        insertPlayer(3, "baseball", 2, true);

        assertEquals(List.of(2L, 3L, 1L), availablePlayerIds());
    }

    @Test
    @DisplayName("don't include players up for auction in the league")
    void notUpForAuction() {

        insertPlayer(1);
        insertPlayer(2);
        insertAuction(1, TEAM_ID, "1", FUTURE);

        assertEquals(List.of(2L), availablePlayerIds());
    }

    @Test
    @DisplayName("don't include players already won in the league")
    void notWon() {

        insertPlayer(1);
        insertPlayer(2);
        insertRosteredPlayer(LEAGUE_ID, TEAM_ID, 1, "5");

        assertEquals(List.of(2L), availablePlayerIds());
    }

    @Test
    @DisplayName("include players up for auction or won in other leagues")
    void otherLeaguesIgnored() {

        insertPlayer(1);
        insertPlayer(2);
        insertAuction(OTHER_LEAGUE_ID, 1, OTHER_TEAM_ID, "1", FUTURE);
        insertRosteredPlayer(OTHER_LEAGUE_ID, OTHER_TEAM_ID, 2, "5");

        assertEquals(List.of(1L, 2L), availablePlayerIds());
    }

    @Test
    @DisplayName("don't include inactive players or players from other sports")
    void activeAndSameSportOnly() {

        insertPlayer(1, "baseball", 1, true);
        insertPlayer(2, "baseball", 2, false);
        insertPlayer(3, "football", 3, true);

        assertEquals(List.of(1L), availablePlayerIds());
    }

    @Test
    @DisplayName("can be looked up by id, but only while active")
    void findOne() {

        insertPlayer(1, "baseball", 1, true);
        insertPlayer(2, "baseball", 2, false);

        assertEquals("player1", playerDao.findOne(1).map(Player::name).orElse(null));
        assertTrue(playerDao.findOne(2).isEmpty(), "Inactive players can't be nominated.");
        assertTrue(playerDao.findOne(3).isEmpty());
    }

    private List<Long> availablePlayerIds() {

        return playerDao.findAllAvailable(LEAGUE_ID).stream().map(Player::id).collect(Collectors.toList());
    }
}
