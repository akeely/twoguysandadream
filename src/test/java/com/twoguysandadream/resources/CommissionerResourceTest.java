package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.LeagueSettings;
import com.twoguysandadream.core.KeeperRepository;
import com.twoguysandadream.core.KeeperService;
import com.twoguysandadream.core.KeeperSettings;
import com.twoguysandadream.core.KeeperSlot;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The commissioner tools API")
public class CommissionerResourceTest {

    private static final long LEAGUE_ID = 1;
    private static final long USER_ID = 4;
    private static final long TEAM_ID = 2;
    private static final long OTHER_TEAM_ID = 3;

    @Mock private LeagueRepository leagueRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private AuctionUserRepository userRepository;
    @Mock private KeeperService keeperService;
    @Mock private KeeperRepository keeperRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(
                new CommissionerResource(leagueRepository, teamRepository, userRepository, keeperService,
                        keeperRepository));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    @Test
    @DisplayName("shows the draft settings and teams to the commissioner")
    void showsState() throws Exception {

        givenCommissioner(true);
        givenLeague(league(League.DraftStatus.PAUSED, 60, 30, 10));

        mockMvc.perform(get("/api/league/{leagueId}/commissioner", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.draftStatus").value("paused"))
                .andExpect(jsonPath("$.paused").value(true))
                .andExpect(jsonPath("$.auctionLength").value(60))
                .andExpect(jsonPath("$.bidTimeExtension").value(30))
                .andExpect(jsonPath("$.bidTimeBuffer").value(10))
                .andExpect(jsonPath("$.teams.length()").value(2))
                .andExpect(jsonPath("$.teams[0].name").value("Commissioner"))
                .andExpect(jsonPath("$.teams[0].adds").value(5));
    }

    @Test
    @DisplayName("is forbidden for another team")
    void forbiddenForOtherTeams() throws Exception {

        givenCommissioner(false);

        mockMvc.perform(get("/api/league/{leagueId}/commissioner", LEAGUE_ID))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("is forbidden for users without a team")
    void forbiddenWithoutTeam() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}/commissioner", LEAGUE_ID))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("is not found for a league that doesn't exist")
    void unknownLeague() throws Exception {

        givenCommissioner(true);
        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}/commissioner", LEAGUE_ID))
                .andExpect(status().isNotFound());
    }

    @Nested
    @DisplayName("changing the draft status")
    class ChangingDraftStatus {

        @Test
        @DisplayName("pauses the draft for the commissioner")
        void pauses() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10),
                    league(League.DraftStatus.PAUSED, 60, 30, 10));

            changeStatus("paused").andExpect(status().isOk())
                    .andExpect(jsonPath("$.paused").value(true));

            verify(leagueRepository).updateDraftStatus(LEAGUE_ID, League.DraftStatus.PAUSED);
        }

        @Test
        @DisplayName("resumes the draft for the commissioner")
        void resumes() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.PAUSED, 60, 30, 10),
                    league(League.DraftStatus.OPEN, 60, 30, 10));

            changeStatus("open").andExpect(status().isOk())
                    .andExpect(jsonPath("$.paused").value(false));

            verify(leagueRepository).updateDraftStatus(LEAGUE_ID, League.DraftStatus.OPEN);
        }

        @Test
        @DisplayName("rejects an unknown status without changing the draft")
        void unknownStatus() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10));

            changeStatus("pause").andExpect(status().isBadRequest());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        @Test
        @DisplayName("rejects a missing status without changing the draft")
        void missingStatus() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/status", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        private ResultActions changeStatus(String status) throws Exception {

            return mockMvc.perform(put("/api/league/{leagueId}/commissioner/status", LEAGUE_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"status\": \"" + status + "\"}"));
        }
    }

    @Nested
    @DisplayName("changing the draft times")
    class ChangingSettings {

        @Test
        @DisplayName("saves the new times for the commissioner")
        void saves() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10),
                    league(League.DraftStatus.OPEN, 90, 45, 15));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/settings", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"auctionLength\": 90, \"bidTimeExtension\": 45, \"bidTimeBuffer\": 15}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.auctionLength").value(90))
                    .andExpect(jsonPath("$.bidTimeExtension").value(45))
                    .andExpect(jsonPath("$.bidTimeBuffer").value(15));

            verify(leagueRepository).updateSettings(LEAGUE_ID, 90, 45, 15);
        }

        @Test
        @DisplayName("accepts a zero buffer")
        void zeroBuffer() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10),
                    league(League.DraftStatus.OPEN, 60, 30, 0));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/settings", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"auctionLength\": 60, \"bidTimeExtension\": 30, \"bidTimeBuffer\": 0}"))
                    .andExpect(status().isOk());

            verify(leagueRepository).updateSettings(LEAGUE_ID, 60, 30, 0);
        }

        @Test
        @DisplayName("rejects times that aren't allowed")
        void invalidTimes() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/settings", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"auctionLength\": 0, \"bidTimeExtension\": 30, \"bidTimeBuffer\": 10}"))
                    .andExpect(status().isBadRequest());

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/settings", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"auctionLength\": 60, \"bidTimeExtension\": 30, \"bidTimeBuffer\": -1}"))
                    .andExpect(status().isBadRequest());

            verify(leagueRepository, never()).updateSettings(anyLong(), anyLong(), anyLong(), anyLong());
        }

        @Test
        @DisplayName("is forbidden for another team")
        void forbidden() throws Exception {

            givenCommissioner(false);

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/settings", LEAGUE_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"auctionLength\": 90, \"bidTimeExtension\": 45, \"bidTimeBuffer\": 15}"))
                    .andExpect(status().isForbidden());

            verify(leagueRepository, never()).updateSettings(anyLong(), anyLong(), anyLong(), anyLong());
        }
    }

    @Nested
    @DisplayName("changing a team's adds")
    class ChangingAdds {

        @Test
        @DisplayName("saves the new count for the commissioner")
        void saves() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10),
                    league(League.DraftStatus.OPEN, 60, 30, 10));
            when(teamRepository.updateAdds(LEAGUE_ID, TEAM_ID, 9)).thenReturn(true);

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/teams/{teamId}/adds", LEAGUE_ID, TEAM_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"adds\": 9}"))
                    .andExpect(status().isOk());

            verify(teamRepository).updateAdds(LEAGUE_ID, TEAM_ID, 9);
        }

        @Test
        @DisplayName("rejects a negative count without changing the team")
        void negative() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/teams/{teamId}/adds", LEAGUE_ID, TEAM_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"adds\": -1}"))
                    .andExpect(status().isBadRequest());

            verify(teamRepository, never()).updateAdds(anyLong(), anyLong(), anyInt());
        }

        @Test
        @DisplayName("is not found for a team outside the league")
        void unknownTeam() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.OPEN, 60, 30, 10));

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/teams/{teamId}/adds", LEAGUE_ID, 999)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"adds\": 9}"))
                    .andExpect(status().isNotFound());

            verify(teamRepository, never()).updateAdds(anyLong(), anyLong(), anyInt());
        }

        @Test
        @DisplayName("is forbidden for another team")
        void forbidden() throws Exception {

            givenCommissioner(false);

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/teams/{teamId}/adds", LEAGUE_ID, TEAM_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"adds\": 9}"))
                    .andExpect(status().isForbidden());

            verify(teamRepository, never()).updateAdds(anyLong(), anyLong(), anyInt());
        }
    }

    @Nested
    @DisplayName("keeper settings")
    class KeeperSettingsTests {

        @Test
        @DisplayName("shows the keeper rules and whether keeper selection is available")
        void showsKeeperSettings() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.CLOSED, 60, 30, 10));
            KeeperSettings settings = keeperSettings();
            when(keeperRepository.isFinalized(LEAGUE_ID)).thenReturn(true);
            when(keeperService.getSettings(LEAGUE_ID)).thenReturn(settings);

            mockMvc.perform(get("/api/league/{leagueId}/commissioner/keepers", LEAGUE_ID))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.finalized").value(true))
                    .andExpect(jsonPath("$.settings.increase").value(1.1))
                    .andExpect(jsonPath("$.settings.locked").value(false))
                    .andExpect(jsonPath("$.settings.slots[0].minYears").value(1))
                    .andExpect(jsonPath("$.settings.slots[0].maxYears").value(3))
                    .andExpect(jsonPath("$.settings.slots[0].contracts").value(1))
                    .andExpect(jsonPath("$.settings.faPrices.C").value(3))
                    .andExpect(jsonPath("$.contractTypes[0].type").value("A"));
        }

        @Test
        @DisplayName("is forbidden for other teams")
        void keeperSettingsForbidden() throws Exception {

            givenCommissioner(false);

            mockMvc.perform(get("/api/league/{leagueId}/commissioner/keepers", LEAGUE_ID))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("saves the keeper rules for the commissioner")
        void savesKeeperSettings() throws Exception {

            givenCommissioner(true);
            givenLeague(league(League.DraftStatus.CLOSED, 60, 30, 10));
            when(keeperService.updateSettings(anyLong(), any())).thenReturn(keeperSettings());
            when(keeperService.getSettings(LEAGUE_ID)).thenReturn(keeperSettings());

            mockMvc.perform(put("/api/league/{leagueId}/commissioner/keepers", LEAGUE_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"increase\":1.1,\"locked\":false,"
                            + "\"slots\":[{\"minYears\":1,\"maxYears\":3,\"contracts\":1}],"
                            + "\"faPrices\":{\"C\":3}}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.settings.increase").value(1.1));

            verify(keeperService).updateSettings(anyLong(), any());
        }

        private KeeperSettings keeperSettings() {
            return new KeeperSettings(new BigDecimal("1.1"), false, List.of(new KeeperSlot(1, 3, 1)),
                    Collections.singletonMap("C", BigDecimal.valueOf(3)));
        }
    }

    private void givenCommissioner(boolean commissioner) {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(
                new Team(TEAM_ID, "Users team", Collections.emptyList(), BigDecimal.ZERO, 0, commissioner)));
    }

    private void givenLeague(League league) {

        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.of(league));
    }

    private void givenLeague(League beforeUpdate, League afterUpdate) {

        when(leagueRepository.findOne(LEAGUE_ID))
                .thenReturn(Optional.of(beforeUpdate), Optional.of(afterUpdate));
    }

    private static League league(League.DraftStatus status, long auctionLength, long bidTimeExtension,
            long bidTimeBuffer) {

        Team commissionersTeam = new Team(TEAM_ID, "Commissioner", Collections.emptyList(), BigDecimal.ZERO, 5, true);
        Team otherTeam = new Team(OTHER_TEAM_ID, "Other", Collections.emptyList(), BigDecimal.ZERO, 2, false);

        return new League(LEAGUE_ID, "League",
                new LeagueSettings(10, new BigDecimal("100"), auctionLength, bidTimeExtension, bidTimeBuffer),
                Collections.emptyList(), List.of(commissionersTeam, otherTeam), status, League.DraftType.AUCTION);
    }
}
