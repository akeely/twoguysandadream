package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.twoguysandadream.core.KeeperContract;
import com.twoguysandadream.core.KeeperSettings;
import com.twoguysandadream.core.KeeperSlot;
import com.twoguysandadream.core.KeeperTag;
import com.twoguysandadream.core.RosteredPlayer;

@DisplayName("Keepers")
public class KeeperDaoTest extends DaoTestSupport {

    @Autowired
    private KeeperDao keeperDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, 30, 10);
    }

    @Test
    @DisplayName("are only available once the draft is closed and the roster is finalized")
    void finalized() {

        insertFinalRoster(LEAGUE_ID, TEAM_ID, PLAYER_ID, "5");
        assertFalse(keeperDao.isFinalized(LEAGUE_ID), "The draft is still open.");

        jdbcTemplate.update("UPDATE leagues SET draft_status = 'closed' WHERE id = ?", LEAGUE_ID);
        assertTrue(keeperDao.isFinalized(LEAGUE_ID));

        jdbcTemplate.update("DELETE FROM final_rosters WHERE leagueid = ?", LEAGUE_ID);
        assertFalse(keeperDao.isFinalized(LEAGUE_ID), "A closed draft with no roster is not finalized.");
    }

    @Test
    @DisplayName("create default settings for a league")
    void defaultSettings() {

        keeperDao.createDefaultSettings(LEAGUE_ID);

        KeeperSettings settings = keeperDao.findSettings(LEAGUE_ID).orElseThrow();

        assertEquals(0, new BigDecimal("1.100").compareTo(settings.increase()));
        assertFalse(settings.locked());
        assertEquals(List.of(new KeeperSlot(1, 3, 1), new KeeperSlot(1, 2, 2)), settings.slots());
        assertEquals(0, BigDecimal.valueOf(3).compareTo(settings.faPrices().get("C")));
        assertEquals(0, BigDecimal.valueOf(5).compareTo(settings.faPrices().get("OF")));
    }

    @Test
    @DisplayName("save settings, replacing the contract types and prices")
    void saveSettings() {

        keeperDao.saveSettings(LEAGUE_ID, new KeeperSettings(new BigDecimal("1.25"), true,
                List.of(new KeeperSlot(2, 4, 3)), Map.of("OF", new BigDecimal("7"))));

        KeeperSettings settings = keeperDao.findSettings(LEAGUE_ID).orElseThrow();

        assertEquals(0, new BigDecimal("1.25").compareTo(settings.increase()));
        assertTrue(settings.locked());
        assertEquals(List.of(new KeeperSlot(2, 4, 3)), settings.slots());
        assertEquals(Map.of("OF", new BigDecimal("7.00")), settings.faPrices());
    }

    @Nested
    @DisplayName("contracts")
    class Contracts {

        @Test
        @DisplayName("are saved and locked contracts are kept")
        void replaceUnlocked() {

            long otherPlayerId = PLAYER_ID + 1;
            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID, List.of(
                    contract(PLAYER_ID, "A", 3, 3, "5", true),
                    contract(otherPlayerId, "B", 2, 2, "8", false)));

            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID, List.of(
                    contract(PLAYER_ID + 2, "B", 2, 2, "9", false)));

            List<KeeperContract> contracts = keeperDao.findContracts(LEAGUE_ID);

            assertEquals(2, contracts.size(), "The locked contract and the new one should remain.");
            KeeperContract locked = contracts.stream().filter(c -> c.playerId() == PLAYER_ID).findFirst().orElseThrow();
            assertTrue(locked.locked());
            assertEquals("A", locked.type());
            assertTrue(contracts.stream().anyMatch(c -> c.playerId() == PLAYER_ID + 2));
            assertFalse(contracts.stream().anyMatch(c -> c.playerId() == otherPlayerId));
        }

        @Test
        @DisplayName("keep shortened contracts even when they were not saved as locked")
        void keepsShortenedContracts() {

            long newPlayerId = PLAYER_ID + 2;
            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID,
                    List.of(contract(PLAYER_ID, "A", 3, 2, "5", false)));

            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID,
                    List.of(contract(newPlayerId, "B", 2, 2, "9", false)));

            List<KeeperContract> contracts = keeperDao.findContracts(LEAGUE_ID);

            assertEquals(2, contracts.size());
            assertTrue(contracts.stream().anyMatch(c -> c.playerId() == PLAYER_ID));
            assertTrue(contracts.stream().anyMatch(c -> c.playerId() == newPlayerId));
        }

        @Test
        @DisplayName("delete an editable contract for a player who is tagged instead")
        void deletesUnlockedPlayerContract() {

            long lockedPlayerId = PLAYER_ID + 1;
            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID, List.of(
                    contract(PLAYER_ID, "A", 3, 3, "5", false),
                    contract(lockedPlayerId, "B", 2, 1, "8", false)));

            keeperDao.deleteUnlockedContract(LEAGUE_ID, PLAYER_ID);
            keeperDao.deleteUnlockedContract(LEAGUE_ID, lockedPlayerId);

            List<KeeperContract> contracts = keeperDao.findContracts(LEAGUE_ID);
            assertEquals(1, contracts.size());
            assertEquals(lockedPlayerId, contracts.get(0).playerId());
        }

        @Test
        @DisplayName("stay in their own league")
        void leagueScoped() {

            insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);

            keeperDao.replaceTeamContracts(LEAGUE_ID, TEAM_ID, List.of(contract(PLAYER_ID, "A", 2, 2, "5", false)));

            assertTrue(keeperDao.findContracts(OTHER_LEAGUE_ID).isEmpty());
            assertEquals(1, keeperDao.findContracts(LEAGUE_ID).size());
        }
    }

    @Nested
    @DisplayName("tags")
    class Tags {

        @Test
        @DisplayName("are saved and cleared")
        void replaceTag() {

            keeperDao.replaceTeamTag(LEAGUE_ID, TEAM_ID,
                    new KeeperTag(PLAYER_ID, TEAM_ID, "F", new BigDecimal("12"), false, true));

            KeeperTag tag = keeperDao.findTags(LEAGUE_ID).get(0);
            assertEquals("F", tag.type());
            assertTrue(tag.active());

            keeperDao.replaceTeamTag(LEAGUE_ID, TEAM_ID, null);

            assertTrue(keeperDao.findTags(LEAGUE_ID).isEmpty());
        }

        @Test
        @DisplayName("keep inactive tag history when the current tag is cleared")
        void keepsInactiveHistory() {

            keeperDao.replaceTeamTag(LEAGUE_ID, TEAM_ID,
                    new KeeperTag(PLAYER_ID, TEAM_ID, "F", new BigDecimal("12"), false, true));
            jdbcTemplate.update("UPDATE keeper_tags SET active = FALSE WHERE leagueid = ? AND playerid = ?",
                    LEAGUE_ID, PLAYER_ID);

            keeperDao.replaceTeamTag(LEAGUE_ID, TEAM_ID, null);

            List<KeeperTag> tags = keeperDao.findTags(LEAGUE_ID);
            assertEquals(1, tags.size());
            assertFalse(tags.get(0).active());
        }
    }

    @Test
    @DisplayName("read the finalized roster by team and league")
    void finalRoster() {

        insertTeam(TEAM_ID, 1);
        insertTeam(OTHER_TEAM_ID, 1);
        insertPlayer(PLAYER_ID);
        insertPlayer(PLAYER_ID + 1);
        insertFinalRoster(LEAGUE_ID, TEAM_ID, PLAYER_ID, "5");
        insertFinalRoster(LEAGUE_ID, OTHER_TEAM_ID, PLAYER_ID + 1, "7");

        List<RosteredPlayer> roster = keeperDao.findFinalRoster(LEAGUE_ID, TEAM_ID);
        assertEquals(1, roster.size());
        assertEquals(PLAYER_ID, roster.get(0).player().id());
        assertEquals(0, new BigDecimal("5").compareTo(roster.get(0).cost()));

        Map<Long, List<RosteredPlayer>> rosters = keeperDao.findFinalRosters(LEAGUE_ID);
        assertEquals(2, rosters.size());
        assertEquals(1, rosters.get(TEAM_ID).size());
        assertEquals(1, rosters.get(OTHER_TEAM_ID).size());
    }

    private static KeeperContract contract(long playerId, String type, int totalYears, int yearsLeft, String cost,
            boolean locked) {

        return new KeeperContract(playerId, TEAM_ID, type, totalYears, yearsLeft, new BigDecimal(cost), false, null,
                locked);
    }
}
