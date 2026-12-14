package com.twoguysandadream.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.twoguysandadream.resources.InvalidArgumentException;

@ExtendWith(MockitoExtension.class)
@DisplayName("The keeper service")
public class KeeperServiceTest {

    private static final long LEAGUE_ID = 1;
    private static final long TEAM_ID = 2;
    private static final long PLAYER_ID = 100;
    private static final long OTHER_PLAYER_ID = 101;

    @Mock private TeamRepository teamRepository;
    @Mock private KeeperRepository keeperRepository;

    private KeeperService keeperService;

    private final KeeperSettings settings = new KeeperSettings(new BigDecimal("1.1"), false,
            List.of(new KeeperSlot(1, 3, 1), new KeeperSlot(1, 2, 2)),
            Map.of("C", new BigDecimal("3")));

    @BeforeEach
    public void setUp() {

        keeperService = new KeeperService(teamRepository, keeperRepository);
    }

    @Test
    @DisplayName("is unavailable until the roster is finalized")
    void notFinalized() throws Exception {

        when(keeperRepository.isFinalized(LEAGUE_ID)).thenReturn(false);

        KeeperService.KeeperTeamView view = keeperService.getTeamView(LEAGUE_ID, TEAM_ID);

        assertFalse(view.available());
        assertTrue(view.players().isEmpty());
    }

    @Test
    @DisplayName("computes the current cost, escalation schedule, and tag prices for a finalized roster")
    void teamView() throws Exception {

        givenFinalized();
        when(teamRepository.findOne(LEAGUE_ID, TEAM_ID))
                .thenReturn(Optional.of(new Team(TEAM_ID, "Team", List.of(), BigDecimal.ZERO, 0, false)));
        when(keeperRepository.findFinalRoster(LEAGUE_ID, TEAM_ID)).thenReturn(List.of(player(PLAYER_ID, "6")));
        when(keeperRepository.findFinalRosters(LEAGUE_ID))
                .thenReturn(Map.of(TEAM_ID, List.of(player(PLAYER_ID, "6"))));

        KeeperService.KeeperTeamView view = keeperService.getTeamView(LEAGUE_ID, TEAM_ID);

        assertTrue(view.available());
        assertEquals("Team", view.teamName());
        KeeperService.KeeperPlayerView player = view.players().get(0);
        // 6.00 * 1.1 = 6.6 rounds up to 7, then 7 * 1.1 = 7.7 rounds up to 8.
        assertEquals(List.of(new BigDecimal("6"), new BigDecimal("7"), new BigDecimal("8")), player.yearCosts());
        // The league average is based on one player, 6 / 3 = 2 and 6 / 6 = 1, so the 20% raise wins.
        assertEquals(new BigDecimal("8"), player.tagCosts().get("F"));
        assertEquals(new BigDecimal("8"), player.tagCosts().get("T"));
        assertTrue(player.tagEligible());
    }

    @Test
    @DisplayName("uses the free agent price for players picked up during the season")
    void freeAgentPrice() throws Exception {

        givenFinalized();
        when(teamRepository.findOne(LEAGUE_ID, TEAM_ID))
                .thenReturn(Optional.of(new Team(TEAM_ID, "Team", List.of(), BigDecimal.ZERO, 0, false)));
        when(keeperRepository.findFinalRoster(LEAGUE_ID, TEAM_ID)).thenReturn(List.of(player(PLAYER_ID, "0")));
        when(keeperRepository.findFinalRosters(LEAGUE_ID))
                .thenReturn(Map.of(TEAM_ID, List.of(player(PLAYER_ID, "0"))));

        KeeperService.KeeperTeamView view = keeperService.getTeamView(LEAGUE_ID, TEAM_ID);

        assertEquals(new BigDecimal("3"), view.players().get(0).cost());
    }

    @Nested
    @DisplayName("saving contracts")
    class SavingContracts {

        @Test
        @DisplayName("rejects changes before the roster is finalized")
        void requiresFinalized() {

            when(keeperRepository.isFinalized(LEAGUE_ID)).thenReturn(false);

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), false));
            verify(keeperRepository, never()).replaceTeamContracts(anyLong(), anyLong(), any());
        }

        @Test
        @DisplayName("rejects changes when the commissioner has locked keepers")
        void requiresUnlockedLeague() {

            when(keeperRepository.isFinalized(LEAGUE_ID)).thenReturn(true);
            when(keeperRepository.findSettings(LEAGUE_ID))
                    .thenReturn(Optional.of(new KeeperSettings(new BigDecimal("1.1"), true, settings.slots(),
                            settings.faPrices())));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), false));
        }

        @Test
        @DisplayName("saves a valid contract with the starting cost and the keeper lock")
        void saves() throws Exception {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));

            keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), true);

            @SuppressWarnings("unchecked")
            ArgumentCaptor<Collection<KeeperContract>> captor = ArgumentCaptor.forClass(Collection.class);
            verify(keeperRepository).replaceTeamContracts(eq(LEAGUE_ID), eq(TEAM_ID), captor.capture());

            KeeperContract contract = captor.getValue().iterator().next();
            assertEquals(PLAYER_ID, contract.playerId());
            assertEquals("A", contract.type());
            assertEquals(3, contract.totalYears());
            assertEquals(3, contract.yearsLeft());
            assertEquals(0, new BigDecimal("6").compareTo(contract.currentCost()));
            assertTrue(contract.locked());
        }

        @Test
        @DisplayName("rejects more contracts than a type allows")
        void tooManyContracts() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"), player(OTHER_PLAYER_ID, "7"));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3),
                            new KeeperService.ContractSelection(OTHER_PLAYER_ID, "A", 2)),
                    false));
        }

        @Test
        @DisplayName("rejects a contract length outside the type's range")
        void outsideRange() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "B", 3)), false));
        }

        @Test
        @DisplayName("rejects a player who is not on the finalized roster")
        void unknownPlayer() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(OTHER_PLAYER_ID, "A", 3)), false));
        }

        @Test
        @DisplayName("rejects a contract for a tagged player")
        void taggedPlayer() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));
            when(keeperRepository.findTags(LEAGUE_ID)).thenReturn(List.of(new KeeperTag(PLAYER_ID, TEAM_ID, "F",
                    new BigDecimal("8"), false, true)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), false));
        }

        @Test
        @DisplayName("rejects changing a locked contract")
        void lockedContract() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));
            when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of(new KeeperContract(PLAYER_ID, TEAM_ID,
                    "A", 3, 3, new BigDecimal("6"), false, null, true)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), false));
        }

        @Test
        @DisplayName("counts a shortened contract toward its type's limit")
        void shortenedContractCounts() {

            givenFinalized();
            givenFinalRoster(player(OTHER_PLAYER_ID, "7"));
            when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of(new KeeperContract(PLAYER_ID, TEAM_ID,
                    "A", 3, 2, new BigDecimal("6"), false, null, false)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(OTHER_PLAYER_ID, "A", 3)), false));
        }

        @Test
        @DisplayName("treats a shortened contract as locked")
        void shortenedContractIsLocked() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));
            when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of(new KeeperContract(PLAYER_ID, TEAM_ID,
                    "A", 3, 2, new BigDecimal("6"), false, null, false)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveContracts(LEAGUE_ID, TEAM_ID,
                    List.of(new KeeperService.ContractSelection(PLAYER_ID, "A", 3)), false));
        }
    }

    @Nested
    @DisplayName("saving a tag")
    class SavingTags {

        @Test
        @DisplayName("uses the league-wide position average when it beats the twenty percent raise")
        void usesPositionAverage() throws Exception {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"), player(OTHER_PLAYER_ID, "30"));

            keeperService.saveTag(LEAGUE_ID, TEAM_ID, new KeeperService.TagSelection(PLAYER_ID, "F"), false);

            ArgumentCaptor<KeeperTag> captor = ArgumentCaptor.forClass(KeeperTag.class);
            verify(keeperRepository).replaceTeamTag(eq(LEAGUE_ID), eq(TEAM_ID), captor.capture());

            // The top three salaries (6 + 30) average 12, which is more than the 8 from a 20% raise.
            assertEquals(0, new BigDecimal("12").compareTo(captor.getValue().cost()));
            assertEquals("F", captor.getValue().type());
            assertTrue(captor.getValue().active());
        }

        @Test
        @DisplayName("replaces an unlocked contract when the player is tagged")
        void replacesUnlockedContract() throws Exception {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));
            when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of(new KeeperContract(PLAYER_ID, TEAM_ID,
                    "A", 3, 3, new BigDecimal("6"), false, null, false)));

            keeperService.saveTag(LEAGUE_ID, TEAM_ID, new KeeperService.TagSelection(PLAYER_ID, "F"), false);

            verify(keeperRepository).deleteUnlockedContract(LEAGUE_ID, PLAYER_ID);
            verify(keeperRepository).replaceTeamTag(eq(LEAGUE_ID), eq(TEAM_ID), any());
        }

        @Test
        @DisplayName("rejects a player who is still under a locked contract")
        void lockedContract() {

            givenFinalized();
            givenFinalRoster(player(PLAYER_ID, "6"));
            when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of(new KeeperContract(PLAYER_ID, TEAM_ID,
                    "A", 3, 3, new BigDecimal("6"), false, null, true)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveTag(LEAGUE_ID, TEAM_ID,
                    new KeeperService.TagSelection(PLAYER_ID, "F"), false));
        }

        @Test
        @DisplayName("rejects changing a locked tag")
        void lockedTag() {

            givenFinalized();
            when(keeperRepository.findTags(LEAGUE_ID)).thenReturn(List.of(new KeeperTag(PLAYER_ID, TEAM_ID, "F",
                    BigDecimal.TEN, true, true)));

            assertThrows(InvalidArgumentException.class, () -> keeperService.saveTag(LEAGUE_ID, TEAM_ID,
                    new KeeperService.TagSelection(PLAYER_ID, "T"), false));
        }

        @Test
        @DisplayName("clears the tag when no player is selected")
        void clears() throws Exception {

            givenFinalized();

            keeperService.saveTag(LEAGUE_ID, TEAM_ID, new KeeperService.TagSelection(null, null), false);

            verify(keeperRepository).replaceTeamTag(LEAGUE_ID, TEAM_ID, null);
        }
    }

    @Nested
    @DisplayName("settings")
    class Settings {

        @Test
        @DisplayName("creates defaults when the league has none")
        void createsDefaults() {

            when(keeperRepository.findSettings(LEAGUE_ID)).thenReturn(Optional.empty(), Optional.of(settings));

            assertEquals(settings, keeperService.getSettings(LEAGUE_ID));
            verify(keeperRepository).createDefaultSettings(LEAGUE_ID);
        }

        @Test
        @DisplayName("validates a new increase")
        void validatesIncrease() {

            assertThrows(InvalidArgumentException.class, () -> keeperService.updateSettings(LEAGUE_ID,
                    new KeeperSettings(BigDecimal.ZERO, false, settings.slots(), settings.faPrices())));
        }

        @Test
        @DisplayName("saves valid settings")
        void saves() throws Exception {

            when(keeperRepository.findSettings(LEAGUE_ID)).thenReturn(Optional.of(settings));

            assertEquals(settings, keeperService.updateSettings(LEAGUE_ID, settings));
            verify(keeperRepository).saveSettings(LEAGUE_ID, settings);
        }
    }

    private void givenFinalized() {

        lenient().when(keeperRepository.isFinalized(LEAGUE_ID)).thenReturn(true);
        lenient().when(keeperRepository.findSettings(LEAGUE_ID)).thenReturn(Optional.of(settings));
        lenient().when(keeperRepository.findContracts(LEAGUE_ID)).thenReturn(List.of());
        lenient().when(keeperRepository.findTags(LEAGUE_ID)).thenReturn(List.of());
        lenient().when(teamRepository.findOne(LEAGUE_ID, TEAM_ID))
                .thenReturn(Optional.of(new Team(TEAM_ID, "Team", List.of(), BigDecimal.ZERO, 0, false)));
    }

    private void givenFinalRoster(RosteredPlayer... players) {

        List<RosteredPlayer> roster = List.of(players);
        lenient().when(keeperRepository.findFinalRoster(LEAGUE_ID, TEAM_ID)).thenReturn(roster);
        lenient().when(keeperRepository.findFinalRosters(LEAGUE_ID)).thenReturn(Map.of(TEAM_ID, roster));
    }

    private static RosteredPlayer player(long playerId, String price) {

        return new RosteredPlayer(new Player(playerId, "player" + playerId,
                List.of(new Position("C")), "BOS", 0), new BigDecimal(price));
    }
}
