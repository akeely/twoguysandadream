package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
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
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The leagues API")
public class LeagueResourceTest {

    private static final long LEAGUE_ID = 1;
    private static final long USER_ID = 4;

    @Mock private LeagueRepository leagueRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private AuctionUserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new LeagueResource(leagueRepository, teamRepository, userRepository));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    @Test
    @DisplayName("shows a league")
    void showsLeague() throws Exception {

        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.of(new League(LEAGUE_ID, "League",
            new LeagueSettings(10, BigDecimal.TEN, 60, 30, 10), Collections.emptyList(), Collections.emptyList(),
            League.DraftStatus.PAUSED, League.DraftType.AUCTION)));

        mockMvc.perform(get("/api/league/{leagueId}", LEAGUE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("League"))
            .andExpect(jsonPath("$.paused").value(true));
    }

    @Test
    @DisplayName("is not found for a league that doesn't exist")
    void unknownLeague() throws Exception {

        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}", LEAGUE_ID)).andExpect(status().isNotFound());
    }

    @Nested
    @DisplayName("changing the draft status")
    class ChangingDraftStatus {

        @Test
        @DisplayName("pauses the draft for the commissioner")
        void pausesForCommissioner() throws Exception {

            givenUsersTeamIsCommissioner(true);

            changeDraftStatus("paused").andExpect(status().isOk());

            verify(leagueRepository).updateDraftStatus(LEAGUE_ID, League.DraftStatus.PAUSED);
        }

        @Test
        @DisplayName("resumes the draft for the commissioner")
        void resumesForCommissioner() throws Exception {

            givenUsersTeamIsCommissioner(true);

            changeDraftStatus("open").andExpect(status().isOk());

            verify(leagueRepository).updateDraftStatus(LEAGUE_ID, League.DraftStatus.OPEN);
        }

        /**
         * Previously an unknown status was treated as open, so a typo while pausing would resume the draft.
         */
        @Test
        @DisplayName("is a bad request, without changing the draft, for a status that doesn't exist")
        void unknownStatus() throws Exception {

            givenUsersTeamIsCommissioner(true);

            changeDraftStatus("pause").andExpect(status().isBadRequest());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        @Test
        @DisplayName("is a bad request, without changing the draft, without a status")
        void missingStatus() throws Exception {

            givenUsersTeamIsCommissioner(true);

            mockMvc.perform(put("/api/league/{leagueId}/draftstatus", LEAGUE_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                .andExpect(status().isBadRequest());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        /**
         * The user is logged in, but not allowed to change the draft status, so this is forbidden, not unauthorized.
         */
        @Test
        @DisplayName("is forbidden for other teams")
        void forbiddenForOtherTeams() throws Exception {

            givenUsersTeamIsCommissioner(false);

            changeDraftStatus("paused").andExpect(status().isForbidden());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        @Test
        @DisplayName("is forbidden for users with no team in the league")
        void forbiddenWithoutTeam() throws Exception {

            when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.empty());

            changeDraftStatus("paused").andExpect(status().isForbidden());

            verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
        }

        private void givenUsersTeamIsCommissioner(boolean isCommissioner) {

            when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(
                new Team(2, "team", Collections.emptyList(), BigDecimal.ZERO, 0, isCommissioner)));
        }

        private ResultActions changeDraftStatus(String status) throws Exception {

            return mockMvc.perform(put("/api/league/{leagueId}/draftstatus", LEAGUE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"" + status + "\"}"));
        }
    }
}
