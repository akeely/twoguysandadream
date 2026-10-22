package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.OptionalLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.BidService;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.exception.NotFoundException;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
public class BidResourceTest {

    private static final long LEAGUE_ID = 1;
    private static final long TEAM_ID = 2;
    private static final long PLAYER_ID = 3;
    private static final long USER_ID = 4;

    @Mock private LeagueRepository leagueRepository;
    @Mock private AuctionUserRepository userRepository;
    @Mock private BidService bidService;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new BidResource(leagueRepository, userRepository, bidService));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
        lenient().when(userRepository.findTeamId(USER_ID, LEAGUE_ID)).thenReturn(OptionalLong.of(TEAM_ID));
    }

    @Test
    public void testUpdateBid_missingAmount() throws Exception {

        mockMvc.perform(put("/api/league/{leagueId}/bid/{playerId}", LEAGUE_ID, PLAYER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"amount\": null}"))
            .andExpect(status().isBadRequest());

        verify(bidService, never()).acceptBid(anyLong(), anyLong(), anyLong(), any());
    }

    @Test
    public void testUpdateBid_notFound() throws Exception {

        doThrow(new NotFoundException("No league with id " + LEAGUE_ID))
            .when(bidService).acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

        mockMvc.perform(put("/api/league/{leagueId}/bid/{playerId}", LEAGUE_ID, PLAYER_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"amount\": 10}"))
            .andExpect(status().isNotFound());
    }
}
