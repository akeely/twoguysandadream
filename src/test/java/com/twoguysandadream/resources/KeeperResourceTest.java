package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.KeeperContractType;
import com.twoguysandadream.core.KeeperService;
import com.twoguysandadream.core.KeeperSettings;
import com.twoguysandadream.core.KeeperSlot;
import com.twoguysandadream.core.Player;
import com.twoguysandadream.core.Position;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The keeper API")
public class KeeperResourceTest {

    private static final long LEAGUE_ID = 1;
    private static final long USER_ID = 4;
    private static final long TEAM_ID = 2;
    private static final long PLAYER_ID = 100;

    @Mock private KeeperService keeperService;
    @Mock private TeamRepository teamRepository;
    @Mock private AuctionUserRepository userRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new KeeperResource(keeperService, teamRepository, userRepository));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
        lenient().when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.of(
                new Team(TEAM_ID, "Team", Collections.emptyList(), BigDecimal.ZERO, 0, false)));
    }

    @Test
    @DisplayName("shows the owner's keeper page")
    void showsTeamView() throws Exception {

        when(keeperService.getTeamView(LEAGUE_ID, TEAM_ID)).thenReturn(view());

        mockMvc.perform(get("/api/league/{leagueId}/keeper", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.teamName").value("Team"))
                .andExpect(jsonPath("$.contractTypes[0].type").value("A"))
                .andExpect(jsonPath("$.players[0].player.name").value("Player"))
                .andExpect(jsonPath("$.players[0].yearCosts[1]").value(7));
    }

    @Test
    @DisplayName("saves contracts and the keeper lock")
    void savesContracts() throws Exception {

        when(keeperService.saveContracts(eq(LEAGUE_ID), eq(TEAM_ID), anyList(), eq(true))).thenReturn(view());

        mockMvc.perform(put("/api/league/{leagueId}/keeper/contracts", LEAGUE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contracts\":[{\"playerId\":100,\"type\":\"A\",\"years\":3}],\"lock\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true));

        verify(keeperService).saveContracts(eq(LEAGUE_ID), eq(TEAM_ID), anyList(), eq(true));
    }

    @Test
    @DisplayName("saves a franchise or transition tag")
    void savesTag() throws Exception {

        when(keeperService.saveTag(eq(LEAGUE_ID), eq(TEAM_ID), any(), eq(false))).thenReturn(view());

        mockMvc.perform(put("/api/league/{leagueId}/keeper/tag", LEAGUE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerId\":100,\"type\":\"F\",\"lock\":false}"))
                .andExpect(status().isOk());

        verify(keeperService).saveTag(eq(LEAGUE_ID), eq(TEAM_ID), any(), eq(false));
    }

    @Test
    @DisplayName("shows the league-wide contracts")
    void showsLeagueView() throws Exception {

        when(keeperService.getLeagueView(LEAGUE_ID)).thenReturn(new KeeperService.KeeperLeagueView(true,
                List.of(new KeeperService.KeeperLeagueTeam(TEAM_ID, "Team",
                        List.of(new KeeperService.KeeperLeaguePlayer(player(), BigDecimal.valueOf(6), null, null)))),
                Collections.emptyMap()));

        mockMvc.perform(get("/api/league/{leagueId}/keeper/league", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.teams[0].teamName").value("Team"))
                .andExpect(jsonPath("$.teams[0].players[0].player.name").value("Player"));
    }

    @Test
    @DisplayName("is forbidden without a team")
    void forbiddenWithoutTeam() throws Exception {

        when(teamRepository.findByOwner(LEAGUE_ID, USER_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/league/{leagueId}/keeper", LEAGUE_ID))
                .andExpect(status().isForbidden());

        verify(keeperService, never()).getTeamView(anyLong(), anyLong());
    }

    private static KeeperService.KeeperTeamView view() {

        KeeperSettings settings = new KeeperSettings(new BigDecimal("1.1"), false,
                List.of(new KeeperSlot(1, 3, 1)), Collections.singletonMap("C", BigDecimal.valueOf(3)));
        KeeperService.KeeperPlayerView player = new KeeperService.KeeperPlayerView(player(),
                BigDecimal.valueOf(6), BigDecimal.valueOf(6), null, null,
                List.of(BigDecimal.valueOf(6), BigDecimal.valueOf(7), BigDecimal.valueOf(8)),
                Collections.singletonMap("F", BigDecimal.valueOf(8)), true);

        return new KeeperService.KeeperTeamView(true, TEAM_ID, "Team", false, settings,
                List.of(new KeeperContractType("A", 1, 3, 1)), List.of(player));
    }

    private static Player player() {

        return new Player(PLAYER_ID, "Player", Collections.singletonList(new Position("C")), "BOS", 7);
    }
}
