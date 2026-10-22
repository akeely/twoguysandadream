package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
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
        when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    /**
     * The user is logged in, but not allowed to change the draft status, so this is forbidden, not unauthorized.
     */
    @Test
    public void testUpdateDraftStatus_notCommissioner() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(team(false)));

        mockMvc.perform(put("/api/league/{leagueId}/draftstatus", LEAGUE_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\": \"paused\"}"))
            .andExpect(status().isForbidden());

        verify(leagueRepository, never()).updateDraftStatus(anyLong(), any());
    }

    @Test
    public void testUpdateDraftStatus_commissioner() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(team(true)));

        mockMvc.perform(put("/api/league/{leagueId}/draftstatus", LEAGUE_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"status\": \"paused\"}"))
            .andExpect(status().isOk());

        verify(leagueRepository).updateDraftStatus(LEAGUE_ID, League.DraftStatus.PAUSED);
    }

    private Team team(boolean isCommissioner) {

        return new Team(2, "team", Collections.emptyList(), BigDecimal.ZERO, 0, isCommissioner);
    }
}
