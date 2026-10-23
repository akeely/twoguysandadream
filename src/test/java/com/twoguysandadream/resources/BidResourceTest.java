package com.twoguysandadream.resources;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.twoguysandadream.core.Bid;
import com.twoguysandadream.core.BidService;
import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.LeagueSettings;
import com.twoguysandadream.core.Player;
import com.twoguysandadream.core.exception.AuctionExpiredException;
import com.twoguysandadream.core.exception.BidConflictException;
import com.twoguysandadream.core.exception.InsufficientBidException;
import com.twoguysandadream.core.exception.InsufficientFundsException;
import com.twoguysandadream.core.exception.NoAddsRemainingException;
import com.twoguysandadream.core.exception.NotFoundException;
import com.twoguysandadream.core.exception.RosterFullException;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The bids API")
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

    @Nested
    @DisplayName("listing open bids")
    class ListingOpenBids {

        @Test
        @DisplayName("shows the auctions that still have time left")
        void showsOpenAuctions() throws Exception {

            givenLeague(League.DraftStatus.OPEN, auction(PLAYER_ID, 60), auction(PLAYER_ID + 1, -5));

            mockMvc.perform(get("/api/league/{leagueId}/bid", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].player.id").value(contains((int) PLAYER_ID)));
        }

        /**
         * Bids are still accepted in the final second, so the auction must still be shown.
         */
        @Test
        @DisplayName("shows an auction in its final second")
        void showsAuctionInFinalSecond() throws Exception {

            givenLeague(League.DraftStatus.OPEN, auctionEndingInMillis(PLAYER_ID, 500));

            mockMvc.perform(get("/api/league/{leagueId}/bid", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].player.id").value(contains((int) PLAYER_ID)));
        }

        @Test
        @DisplayName("shows expired auctions while the draft is paused")
        void showsExpiredAuctionsWhilePaused() throws Exception {

            givenLeague(League.DraftStatus.PAUSED, auction(PLAYER_ID, 60), auction(PLAYER_ID + 1, -5));

            mockMvc.perform(get("/api/league/{leagueId}/bid", LEAGUE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].player.id").value(contains((int) PLAYER_ID, (int) PLAYER_ID + 1)));
        }

        @Test
        @DisplayName("is not found for a league that doesn't exist")
        void unknownLeague() throws Exception {

            when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/league/{leagueId}/bid", LEAGUE_ID)).andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("placing a bid")
    class PlacingABid {

        @Test
        @DisplayName("bids for the user's own team in the league")
        void bidsForUsersTeam() throws Exception {

            placeBid("{\"amount\": 10}").andExpect(status().isOk());

            verify(bidService).acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);
        }

        @Test
        @DisplayName("is not found when the user has no team in the league")
        void userWithoutTeam() throws Exception {

            when(userRepository.findTeamId(USER_ID, LEAGUE_ID)).thenReturn(OptionalLong.empty());

            placeBid("{\"amount\": 10}").andExpect(status().isNotFound());

            verifyNoInteractions(bidService);
        }

        @Test
        @DisplayName("is a bad request without an amount")
        void missingAmount() throws Exception {

            placeBid("{\"amount\": null}").andExpect(status().isBadRequest());

            verify(bidService, never()).acceptBid(anyLong(), anyLong(), anyLong(), any());
        }

        @ParameterizedTest(name = "{0} is {1}")
        @MethodSource("com.twoguysandadream.resources.BidResourceTest#rejectedBids")
        @DisplayName("reports why it was rejected with the HTTP status")
        void rejections(Exception rejection, HttpStatus expectedStatus) throws Exception {

            doThrow(rejection).when(bidService).acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

            placeBid("{\"amount\": 10}").andExpect(status().is(expectedStatus.value()));
        }

        private ResultActions placeBid(String body) throws Exception {

            return mockMvc.perform(put("/api/league/{leagueId}/bid/{playerId}", LEAGUE_ID, PLAYER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
        }
    }

    @Nested
    @DisplayName("nominating a player")
    class NominatingAPlayer {

        @Test
        @DisplayName("nominates for the user's own team in the league")
        void nominatesForUsersTeam() throws Exception {

            nominate("").andExpect(status().isOk());

            verify(bidService).addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);
            verify(bidService, never()).addPlayerAsCommisioner(anyLong(), anyLong(), anyLong());
        }

        @Test
        @DisplayName("nominates as the commissioner when asked to")
        void nominatesAsCommissioner() throws Exception {

            nominate("?commissioner=true").andExpect(status().isOk());

            verify(bidService).addPlayerAsCommisioner(LEAGUE_ID, TEAM_ID, PLAYER_ID);
            verify(bidService, never()).addPlayer(anyLong(), anyLong(), anyLong());
        }

        @Test
        @DisplayName("is not found when the user has no team in the league")
        void userWithoutTeam() throws Exception {

            when(userRepository.findTeamId(USER_ID, LEAGUE_ID)).thenReturn(OptionalLong.empty());

            nominate("").andExpect(status().isNotFound());

            verifyNoInteractions(bidService);
        }

        @Test
        @DisplayName("is a bad request when the team has no adds left")
        void noAddsLeft() throws Exception {

            doThrow(new NoAddsRemainingException("team")).when(bidService).addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            nominate("").andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("as the commissioner is forbidden for other teams")
        void commissionerOnly() throws Exception {

            doThrow(new AuthorizationException("Must be commissioner."))
                .when(bidService).addPlayerAsCommisioner(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            nominate("?commissioner=true").andExpect(status().isForbidden());
        }

        private ResultActions nominate(String query) throws Exception {

            return mockMvc.perform(post("/api/league/{leagueId}/bid" + query, LEAGUE_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"playerId\": " + PLAYER_ID + "}"));
        }
    }

    static Stream<Arguments> rejectedBids() {

        return Stream.of(
            Arguments.of(new InsufficientBidException(BigDecimal.ONE, BigDecimal.TEN), HttpStatus.BAD_REQUEST),
            Arguments.of(new InsufficientFundsException(BigDecimal.TEN, BigDecimal.ONE), HttpStatus.BAD_REQUEST),
            Arguments.of(new RosterFullException(), HttpStatus.BAD_REQUEST),
            Arguments.of(new AuctionExpiredException(PLAYER_ID), HttpStatus.GONE),
            Arguments.of(new BidConflictException(PLAYER_ID), HttpStatus.CONFLICT),
            Arguments.of(new NotFoundException("No league"), HttpStatus.NOT_FOUND));
    }

    private void givenLeague(League.DraftStatus status, Bid... auctions) {

        League league = new League(LEAGUE_ID, "league", new LeagueSettings(10, BigDecimal.TEN, 60, 30, 10),
            List.of(auctions), Collections.emptyList(), status, League.DraftType.AUCTION);
        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.of(league));
    }

    private static Bid auction(long playerId, int secondsRemaining) {

        return auctionEndingInMillis(playerId, secondsRemaining * 1000L);
    }

    private static Bid auctionEndingInMillis(long playerId, long millisRemaining) {

        return new Bid(TEAM_ID, "team", new Player(playerId, "player", Collections.emptyList(), "BOS", 1),
            BigDecimal.ONE, System.currentTimeMillis() + millisRemaining);
    }
}
