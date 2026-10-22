package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.LeagueSettings;
import com.twoguysandadream.core.Player;
import com.twoguysandadream.core.RosteredPlayer;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The teams API")
public class TeamResourceTest {

    private static final long LEAGUE_ID = 1;
    private static final long USER_ID = 4;

    @Mock private LeagueRepository leagueRepository;
    @Mock private TeamRepository teamRepository;
    @Mock private AuctionUserRepository userRepository;

    private final Team commissionersTeam = new Team(2, "Commissioner", List.of(new RosteredPlayer(
        new Player(7, "Player", Collections.emptyList(), "BOS", 1), new BigDecimal("12"))), BigDecimal.ZERO, 3, true);
    private final Team otherTeam = new Team(3, "Other", Collections.emptyList(), BigDecimal.ZERO, 1, false);

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new TeamResource(leagueRepository, teamRepository, userRepository));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    @Test
    @DisplayName("lists every team in the league with its roster, budget, and whether it is the commissioner")
    void listsTeams() throws Exception {

        League league = new League(LEAGUE_ID, "league", new LeagueSettings(10, new BigDecimal("100"), 60, 30, 10),
            Collections.emptyList(), List.of(commissionersTeam, otherTeam), League.DraftStatus.OPEN,
            League.DraftType.AUCTION);
        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.of(league));

        mockMvc.perform(get("/api/league/{leagueId}/team", LEAGUE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].name").value("Commissioner"))
            .andExpect(jsonPath("$[0].commissioner").value(true))
            .andExpect(jsonPath("$[0].roster[0].player.id").value(7))
            .andExpect(jsonPath("$[0].roster[0].cost").value(12))
            .andExpect(jsonPath("$[0].statistics.availableBudget").value(88))
            .andExpect(jsonPath("$[0].statistics.openRosterSpots").value(9))
            .andExpect(jsonPath("$[0].statistics.adds").value(3))
            .andExpect(jsonPath("$[1].name").value("Other"))
            .andExpect(jsonPath("$[1].commissioner").value(false))
            .andExpect(jsonPath("$[1].statistics.availableBudget").value(100));
    }

    @Test
    @DisplayName("is not found for a league that doesn't exist")
    void unknownLeague() throws Exception {

        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}/team", LEAGUE_ID)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("shows the user their own team and its adds")
    void showsUsersTeam() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(commissionersTeam));

        mockMvc.perform(get("/api/league/{leagueId}/team/me", LEAGUE_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(2))
            .andExpect(jsonPath("$.commissioner").value(true))
            .andExpect(jsonPath("$.statistics.adds").value(3));
    }

    @Test
    @DisplayName("is not found when the user has no team in the league")
    void userWithoutTeam() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}/team/me", LEAGUE_ID)).andExpect(status().isNotFound());
    }
}
