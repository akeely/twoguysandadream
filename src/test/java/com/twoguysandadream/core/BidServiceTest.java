package com.twoguysandadream.core;


import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.twoguysandadream.core.exception.AuctionExpiredException;
import com.twoguysandadream.core.exception.BidConflictException;
import com.twoguysandadream.core.exception.InsufficientBidException;
import com.twoguysandadream.core.exception.InsufficientFundsException;
import com.twoguysandadream.core.exception.NoAddsRemainingException;
import com.twoguysandadream.core.exception.NotFoundException;
import com.twoguysandadream.core.exception.RosterFullException;
import com.twoguysandadream.resources.AuthorizationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * The rules of the auction: bidding, nominating players, and closing auctions.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("The auction")
public class BidServiceTest {

    private static final long LEAGUE_ID = 123;
    private static final long OTHER_LEAGUE_ID = 456;
    private static final long TEAM_ID = 111;
    private static final long OTHER_TEAM_ID = 1;
    private static final long PLAYER_ID = 321;

    private static final int ROSTER_SIZE = 10;
    private static final BigDecimal BUDGET = new BigDecimal("100");
    private static final BigDecimal MIN_BID = new BigDecimal("0.5");

    private static final int AUCTION_LENGTH_SECONDS = 120;
    private static final int BID_EXTENSION_SECONDS = 60;
    // Deliberately different from the extension, so that the two can't be confused.
    private static final int BID_BUFFER_SECONDS = 30;

    @Mock LeagueRepository leagueRepository;
    @Mock BidRepository bidRepository;
    @Mock PlayerRepository playerRepository;
    @Mock TeamRepository teamRepository;
    @Mock RosteredPlayerRepository rosteredPlayerRepository;

    private BidService bidService;

    @BeforeEach
    public void setUp() {

        bidService = new BidService(leagueRepository, bidRepository, playerRepository, teamRepository,
            rosteredPlayerRepository, TransactionOperations.withoutTransaction());
    }

    @Nested
    @DisplayName("Placing a bid")
    class PlacingABid {

        @Test
        @DisplayName("makes the bidding team the leader at the new amount")
        void makesTheBiddingTeamTheLeader() throws Exception {

            createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

            bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

            Bid saved = savedBid();
            assertEquals(PLAYER_ID, saved.player().id(), "Unexpected player bid on.");
            assertEquals((Long) TEAM_ID, saved.teamId(), "Unexpected team making bid.");
            assertEquals(BigDecimal.TEN, saved.amount(), "Unexpected bid amount.");
        }

        @Test
        @DisplayName("is rejected for a league that doesn't exist")
        void rejectedForUnknownLeague() {

            when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class,
                () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
        }

        @Test
        @DisplayName("is rejected for a team that isn't in the league")
        void rejectedForUnknownTeam() {

            createLeague(Collections.emptyList(), Collections.emptyList());

            assertThrows(NotFoundException.class,
                () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID + 1, PLAYER_ID, BigDecimal.TEN));
        }

        @Test
        @DisplayName("is rejected for a player who isn't up for auction")
        void rejectedForPlayerNotUpForAuction() {

            createLeague(Collections.emptyList(), Collections.emptyList());

            assertThrows(AuctionExpiredException.class,
                () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
        }

        /**
         * If another bid is accepted between reading the auction and saving this bid, this bid must be rejected
         * rather than overwriting the other one.
         */
        @Test
        @DisplayName("is rejected if another bid was accepted while it was being processed")
        void rejectedIfOutbidConcurrently() {

            Bid bid = otherTeamsBid(BigDecimal.ONE);
            createLeague(Collections.emptyList(), Collections.singletonList(bid));
            when(bidRepository.replace(eq(LEAGUE_ID), eq(bid), any(Bid.class))).thenReturn(false);

            assertThrows(BidConflictException.class,
                () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
        }

        @Nested
        @DisplayName("must beat the current bid by the minimum increment")
        class MinimumIncrement {

            @Test
            @DisplayName("of $0.50 when the current bid is under $10")
            void fiftyCentsUnderTenDollars() throws Exception {

                createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("1.5"));

                assertEquals(new BigDecimal("1.5"), savedBid().amount(), "Unexpected bid amount.");
            }

            @Test
            @DisplayName("so less than $0.50 more than a bid under $10 is rejected")
            void lessThanFiftyCentsUnderTenDollarsRejected() {

                createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

                assertThrows(InsufficientBidException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("1.1")));
            }

            @Test
            @DisplayName("so matching the current bid is rejected")
            void matchingRejected() {

                createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

                assertThrows(InsufficientBidException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.ONE));
            }

            @Test
            @DisplayName("of $1 when the current bid is $10 or more")
            void oneDollarFromTenDollars() throws Exception {

                createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.TEN)));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("11"));

                assertEquals(new BigDecimal("11"), savedBid().amount(), "Unexpected bid amount.");
            }

            @Test
            @DisplayName("so less than $1 more than a bid of $10 or more is rejected")
            void lessThanOneDollarFromTenDollarsRejected() {

                createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.TEN)));

                assertThrows(InsufficientBidException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("10.5")));
            }
        }

        @Nested
        @DisplayName("needs space on the bidding team's roster")
        class RosterSpace {

            @Test
            @DisplayName("so it is rejected when the roster is full")
            void rejectedWhenRosterFull() {

                createLeague(fullRoster(ROSTER_SIZE), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

                assertThrows(RosterFullException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
            }

            @Test
            @DisplayName("so it is rejected when the team's other leading bids would fill the roster")
            void rejectedWhenLeadingBidsFillRoster() {

                Bid teamsBid = createBid(PLAYER_ID + 1, TEAM_ID, BigDecimal.TEN, future(60));
                createLeague(fullRoster(ROSTER_SIZE - 1), ImmutableList.of(otherTeamsBid(BigDecimal.ONE), teamsBid));

                assertThrows(RosterFullException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
            }

            @Test
            @DisplayName("ignoring other teams' leading bids")
            void otherTeamsLeadingBidsIgnored() throws Exception {

                Bid otherTeamsLead = createBid(PLAYER_ID + 1, OTHER_TEAM_ID, BigDecimal.ONE, future(60));
                createLeague(fullRoster(ROSTER_SIZE - 1),
                    ImmutableList.of(otherTeamsBid(BigDecimal.ONE), otherTeamsLead));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

                assertEquals(BigDecimal.TEN, savedBid().amount(), "Unexpected bid amount.");
            }

            @Test
            @DisplayName("but a team can always raise its own leading bid")
            void ownLeadingBidCanBeRaised() throws Exception {

                Bid otherBid = createBid(PLAYER_ID + 1, OTHER_TEAM_ID, BigDecimal.ONE, future(60));
                Bid teamsBid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, future(60));
                createLeague(fullRoster(ROSTER_SIZE - 1), ImmutableList.of(otherBid, teamsBid));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

                assertEquals(BigDecimal.TEN, savedBid().amount(), "Unexpected bid amount.");
            }
        }

        @Nested
        @DisplayName("must be affordable")
        class Budget {

            @Test
            @DisplayName("so a bid over the team's budget is rejected")
            void overBudgetRejected() {

                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE)));

                assertThrows(InsufficientFundsException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BUDGET.add(BigDecimal.ONE)));
            }

            @Test
            @DisplayName("leaving the minimum bid for each other open roster spot")
            void reservesMinimumBidForOpenSpots() throws Exception {

                BigDecimal maxBid = BUDGET.subtract(MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 1)));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE)));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBid);

                assertEquals(maxBid, savedBid().amount(), "A bid of exactly the max bid should be accepted.");
            }

            @Test
            @DisplayName("so a bid that doesn't leave the minimum bid for each other open roster spot is rejected")
            void notReservingMinimumBidRejected() {

                BigDecimal maxBid = BUDGET.subtract(MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 1)));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE)));

                assertThrows(InsufficientFundsException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBid.add(MIN_BID)));
            }

            @Test
            @DisplayName("after the team's other leading bids")
            void otherLeadingBidsCountAgainstBudget() {

                BigDecimal halfBudget = BUDGET.divide(BigDecimal.valueOf(2));
                Bid teamsBid = createBid(PLAYER_ID + 1, TEAM_ID, halfBudget, future(60));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE), teamsBid));

                assertThrows(InsufficientFundsException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, halfBudget.add(BigDecimal.ONE)));
            }

            /**
             * A roster spot that will be filled by another leading bid is already paid for by that bid, so no minimum
             * bid should be reserved for it.
             */
            @Test
            @DisplayName("without reserving the minimum bid for spots the team's other leading bids will fill")
            void noReserveForSpotsFilledByLeadingBids() throws Exception {

                Bid teamsBid = createBid(PLAYER_ID + 1, TEAM_ID, BigDecimal.TEN, future(60));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE), teamsBid));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBidWithOtherLeadingBid(BigDecimal.TEN));

                assertEquals(maxBidWithOtherLeadingBid(BigDecimal.TEN), savedBid().amount(),
                    "A bid of exactly the max bid should be accepted.");
            }

            @Test
            @DisplayName("so more than that is rejected")
            void moreThanMaxWithLeadingBidsRejected() {

                Bid teamsBid = createBid(PLAYER_ID + 1, TEAM_ID, BigDecimal.TEN, future(60));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE), teamsBid));

                assertThrows(InsufficientFundsException.class, () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID,
                    PLAYER_ID, maxBidWithOtherLeadingBid(BigDecimal.TEN).add(MIN_BID)));
            }

            /**
             * One spot for the player being bid on, one for the other leading bid, and the minimum bid for each
             * remaining spot.
             */
            private BigDecimal maxBidWithOtherLeadingBid(BigDecimal otherAmount) {

                return BUDGET.subtract(otherAmount).subtract(MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 2)));
            }

            @Test
            @DisplayName("ignoring other teams' leading bids")
            void otherTeamsLeadingBidsIgnored() throws Exception {

                BigDecimal maxBid = BUDGET.subtract(MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 1)));
                Bid otherTeamsLead = createBid(PLAYER_ID + 1, OTHER_TEAM_ID, BigDecimal.TEN, future(60));
                createLeague(Collections.emptyList(), ImmutableList.of(otherTeamsBid(BigDecimal.ONE), otherTeamsLead));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBid);

                assertEquals(maxBid, savedBid().amount(), "A bid of exactly the max bid should be accepted.");
            }

            @Test
            @DisplayName("without counting the team's own leading bid on the same player twice")
            void ownLeadingBidNotCountedTwice() throws Exception {

                BigDecimal halfBudget = BUDGET.divide(BigDecimal.valueOf(2));
                createLeague(Collections.emptyList(),
                    ImmutableList.of(createBid(PLAYER_ID, TEAM_ID, halfBudget, future(60))));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, halfBudget.add(BigDecimal.ONE));

                assertEquals(halfBudget.add(BigDecimal.ONE), savedBid().amount(), "Unexpected bid amount.");
            }
        }

        @Nested
        @DisplayName("before the auction expires")
        class Timing {

            @Test
            @DisplayName("leaves the expiration alone when there is more time left than the bid buffer")
            void outsideBufferUnchanged() throws Exception {

                long expirationTime = future(BID_BUFFER_SECONDS + 10);
                createLeague(Collections.emptyList(),
                    Collections.singletonList(createBid(PLAYER_ID, OTHER_TEAM_ID, BigDecimal.ONE, expirationTime)));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("1.5"));

                assertEquals(expirationTime, savedBid().expirationTime(), "Unexpected expiration time.");
            }

            @Test
            @DisplayName("extends the auction by the bid extension when there is less time left than the bid buffer")
            void insideBufferExtended() throws Exception {

                createLeague(Collections.emptyList(), Collections.singletonList(
                    createBid(PLAYER_ID, OTHER_TEAM_ID, BigDecimal.ONE, future(BID_BUFFER_SECONDS - 10))));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, new BigDecimal("1.5"));

                assertAboutNow(BID_EXTENSION_SECONDS, savedBid().expirationTime());
            }

            @Test
            @DisplayName("so a bid on an expired auction is rejected")
            void expiredRejected() {

                createLeague(Collections.emptyList(),
                    ImmutableList.of(createBid(PLAYER_ID, OTHER_TEAM_ID, BigDecimal.ONE, past(1))));

                assertThrows(AuctionExpiredException.class,
                    () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
            }

            @Test
            @DisplayName("unless the draft is paused")
            void expiredAcceptedWhilePaused() throws Exception {

                createLeague(Collections.emptyList(),
                    ImmutableList.of(createBid(PLAYER_ID, OTHER_TEAM_ID, BigDecimal.ONE, past(1))),
                    League.DraftStatus.PAUSED);

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

                assertEquals(BigDecimal.TEN, savedBid().amount(), "Unexpected bid amount.");
            }
        }

        @Nested
        @DisplayName("on a player the commissioner put up for auction")
        class NoLeadingTeam {

            @Test
            @DisplayName("can be the first bid, from any team")
            void anyTeamCanMakeFirstBid() throws Exception {

                Bid bid = new Bid(null, null, createPlayer(PLAYER_ID), BigDecimal.ZERO, future(60));
                createLeague(Collections.emptyList(), Collections.singletonList(bid));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, MIN_BID);

                ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
                verify(bidRepository).replace(eq(LEAGUE_ID), eq(bid), captor.capture());
                assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team making bid.");
                assertEquals(MIN_BID, captor.getValue().amount(), "Unexpected bid amount.");
            }

            @Test
            @DisplayName("doesn't count against any team's roster or budget")
            void notCountedForAnyTeam() throws Exception {

                Bid bid = otherTeamsBid(BigDecimal.ONE);
                Bid nomination = new Bid(null, null, createPlayer(PLAYER_ID + 1), BigDecimal.ZERO, future(60));
                createLeague(Collections.emptyList(), ImmutableList.of(bid, nomination));

                bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

                verify(bidRepository).replace(eq(LEAGUE_ID), eq(bid), any(Bid.class));
            }
        }
    }

    @Nested
    @DisplayName("Nominating a player")
    class NominatingAPlayer {

        @Test
        @DisplayName("puts the player up for auction at $0.50, led by the nominating team, for the auction length")
        void putsPlayerUpForAuction() throws Exception {

            createLeague(Collections.emptyList(), Collections.emptyList());
            givenPlayerExists();
            when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(true);

            bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
            verify(bidRepository).create(eq(LEAGUE_ID), captor.capture());
            assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player added.");
            assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team adding player.");
            assertEquals(MIN_BID, captor.getValue().amount(), "Unexpected initial bid.");
            assertAboutNow(AUCTION_LENGTH_SECONDS, captor.getValue().expirationTime());
        }

        @Test
        @DisplayName("is allowed while other players are up for auction")
        void allowedWhileOtherAuctionsOpen() throws Exception {

            createLeague(Collections.emptyList(),
                Collections.singletonList(createBid(PLAYER_ID + 1, OTHER_TEAM_ID, BigDecimal.ONE, future(60))));
            givenPlayerExists();
            when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(true);

            bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            verify(bidRepository).create(eq(LEAGUE_ID), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected for a team that isn't in the league")
        void rejectedForUnknownTeam() {

            createLeague(Collections.emptyList(), Collections.emptyList());
            // So that the team is the only thing missing.
            lenient().when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.of(createPlayer(PLAYER_ID)));
            lenient().when(teamRepository.decrementAdds(anyLong(), anyLong())).thenReturn(true);

            assertThrows(NotFoundException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID + 1, PLAYER_ID));

            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("uses one of the team's adds")
        void usesAnAdd() throws Exception {

            createLeague(Collections.emptyList(), Collections.emptyList());
            givenPlayerExists();
            when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(true);

            bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            verify(teamRepository).decrementAdds(LEAGUE_ID, TEAM_ID);
        }

        /**
         * The team's adds can be used up by a concurrent request after the league was read, so the add is claimed
         * atomically before the player is put up for auction.
         */
        @Test
        @DisplayName("is rejected when the team has no adds left")
        void rejectedWithoutAdds() {

            createLeague(Collections.emptyList(), Collections.emptyList());
            givenPlayerExists();
            when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(false);

            assertThrows(NoAddsRemainingException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected, without using an add, when the player is already up for auction")
        void rejectedWhenAlreadyUpForAuction() {

            createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));

            assertThrows(AuctionExpiredException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(teamRepository, never()).decrementAdds(anyLong(), anyLong());
            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected, without using an add, when the player is already on a roster")
        void rejectedWhenAlreadyRostered() {

            createLeague(Collections.singletonList(new RosteredPlayer(createPlayer(PLAYER_ID), BigDecimal.ONE)),
                Collections.emptyList());

            assertThrows(AuctionExpiredException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(teamRepository, never()).decrementAdds(anyLong(), anyLong());
            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected, without using an add, when the team has no roster space")
        void rejectedWhenRosterFull() {

            createLeague(fullRoster(ROSTER_SIZE), Collections.emptyList());

            assertThrows(RosterFullException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(teamRepository, never()).decrementAdds(anyLong(), anyLong());
            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected, without using an add, for a player who doesn't exist")
        void rejectedForUnknownPlayer() {

            createLeague(Collections.emptyList(), Collections.emptyList());
            when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(teamRepository, never()).decrementAdds(anyLong(), anyLong());
        }
    }

    @Nested
    @DisplayName("Nominating a player as the commissioner")
    class NominatingAsCommissioner {

        @Test
        @DisplayName("puts the player up for auction with no bids, without using an add")
        void putsPlayerUpWithNoBids() throws Exception {

            createLeague(Collections.emptyList(), Collections.emptyList());
            givenTeamIsCommissioner(true);
            givenPlayerExists();

            bidService.addPlayerAsCommisioner(LEAGUE_ID, TEAM_ID, PLAYER_ID);

            ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
            verify(bidRepository).create(eq(LEAGUE_ID), captor.capture());
            assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player added.");
            assertNull(captor.getValue().teamId(), "There should be no leading team.");
            assertEquals(BigDecimal.ZERO, captor.getValue().amount(), "There should be no bid yet.");
            assertAboutNow(AUCTION_LENGTH_SECONDS, captor.getValue().expirationTime());
            verify(teamRepository, never()).decrementAdds(anyLong(), anyLong());
        }

        @Test
        @DisplayName("is forbidden for other teams")
        void forbiddenForOtherTeams() {

            givenTeamIsCommissioner(false);

            assertThrows(AuthorizationException.class,
                () -> bidService.addPlayerAsCommisioner(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("is rejected when the player is already up for auction")
        void rejectedWhenAlreadyUpForAuction() {

            createLeague(Collections.emptyList(), Collections.singletonList(otherTeamsBid(BigDecimal.ONE)));
            givenTeamIsCommissioner(true);

            assertThrows(AuctionExpiredException.class,
                () -> bidService.addPlayerAsCommisioner(LEAGUE_ID, TEAM_ID, PLAYER_ID));

            verify(bidRepository, never()).create(anyLong(), any(Bid.class));
        }
    }

    @Nested
    @DisplayName("Closing expired auctions")
    class ClosingExpiredAuctions {

        @Test
        @DisplayName("awards the player to the leading team at the winning bid, and gives the team back an add")
        void awardsPlayerToLeadingTeam() {

            Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            createLeague(Collections.emptyList(), Collections.singletonList(bid));
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
            when(bidRepository.remove(LEAGUE_ID, bid)).thenReturn(true);

            bidService.clearExpired();

            ArgumentCaptor<RosteredPlayer> captor = ArgumentCaptor.forClass(RosteredPlayer.class);
            verify(rosteredPlayerRepository).save(eq(LEAGUE_ID), eq(TEAM_ID), captor.capture());
            assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player won.");
            assertEquals(BigDecimal.TEN, captor.getValue().cost(), "Unexpected price.");
            verify(teamRepository).incrementAdds(LEAGUE_ID, TEAM_ID);
        }

        @Test
        @DisplayName("closes every expired auction in the league")
        void closesEveryExpiredAuction() {

            Bid first = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            Bid second = createBid(PLAYER_ID + 1, TEAM_ID, BigDecimal.ONE, past(2));
            createLeague(Collections.emptyList(), ImmutableList.of(first, second));
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, ImmutableList.of(first, second)));
            when(bidRepository.remove(LEAGUE_ID, first)).thenReturn(true);
            when(bidRepository.remove(LEAGUE_ID, second)).thenReturn(true);

            bidService.clearExpired();

            verify(rosteredPlayerRepository, times(2)).save(eq(LEAGUE_ID), eq(TEAM_ID), any(RosteredPlayer.class));
            verify(teamRepository, times(2)).incrementAdds(LEAGUE_ID, TEAM_ID);
        }

        @Test
        @DisplayName("leaves auctions that haven't expired")
        void leavesOpenAuctions() {

            Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, future(60));
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));

            bidService.clearExpired();

            verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
            verifyNoInteractions(rosteredPlayerRepository);
        }

        @Test
        @DisplayName("removes an auction that expired with no bids, without awarding the player")
        void removesAuctionWithNoBids() {

            Bid bid = new Bid(null, null, createPlayer(PLAYER_ID), BigDecimal.ZERO, past(1));
            createLeague(Collections.emptyList(), Collections.singletonList(bid));
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
            when(bidRepository.remove(LEAGUE_ID, bid)).thenReturn(true);

            bidService.clearExpired();

            verify(bidRepository).remove(LEAGUE_ID, bid);
            verifyNoInteractions(rosteredPlayerRepository);
            verify(teamRepository, never()).incrementAdds(anyLong(), anyLong());
        }

        /**
         * If the bid changed after it was read (e.g. a last second bid was accepted), the auction must not be awarded
         * using the stale bid.
         */
        @Test
        @DisplayName("doesn't award the player if a bid was accepted while the auction was being closed")
        void doesNotAwardStaleBid() {

            Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            League league = createLeague(Collections.emptyList(), Collections.singletonList(bid));
            lenient().when(teamRepository.findOne(LEAGUE_ID, TEAM_ID))
                .thenReturn(Optional.of(league.getTeams().get(0)));
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
            when(bidRepository.remove(LEAGUE_ID, bid)).thenReturn(false);

            bidService.clearExpired();

            verifyNoInteractions(rosteredPlayerRepository);
            verify(teamRepository, never()).incrementAdds(anyLong(), anyLong());
        }

        @Test
        @DisplayName("keeps closing other auctions when one fails")
        void continuesAfterFailure() {

            Bid failing = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, past(1));
            Bid other = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            createLeague(LEAGUE_ID, Collections.emptyList(), Collections.singletonList(failing),
                League.DraftStatus.OPEN, League.DraftType.AUCTION);
            createLeague(OTHER_LEAGUE_ID, Collections.emptyList(), Collections.singletonList(other),
                League.DraftStatus.OPEN, League.DraftType.AUCTION);
            givenOpenBids(ImmutableMap.of(
                LEAGUE_ID, Collections.singletonList(failing),
                OTHER_LEAGUE_ID, Collections.singletonList(other)));
            when(bidRepository.remove(LEAGUE_ID, failing)).thenThrow(new RuntimeException("database failure"));
            when(bidRepository.remove(OTHER_LEAGUE_ID, other)).thenReturn(true);

            bidService.clearExpired();

            verify(rosteredPlayerRepository).save(eq(OTHER_LEAGUE_ID), eq(TEAM_ID), any(RosteredPlayer.class));
        }

        @Test
        @DisplayName("doesn't close auctions while the draft is paused")
        void notWhilePaused() {

            givenExpiredAuctionInLeague(League.DraftStatus.PAUSED, League.DraftType.AUCTION);

            bidService.clearExpired();

            verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("doesn't close auctions once the draft is closed")
        void notOnceClosed() {

            givenExpiredAuctionInLeague(League.DraftStatus.CLOSED, League.DraftType.AUCTION);

            bidService.clearExpired();

            verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
        }

        @Test
        @DisplayName("doesn't close auctions in an RFA draft")
        void notInRfaDraft() {

            givenExpiredAuctionInLeague(League.DraftStatus.OPEN, League.DraftType.RFA);

            bidService.clearExpired();

            verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
        }

        /**
         * The expiration job runs every 100ms, so it should only load the leagues that have an expired auction.
         */
        @Test
        @DisplayName("only loads leagues that have an expired auction")
        void onlyLoadsLeaguesWithExpiredAuctions() {

            Bid open = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, future(60));
            Bid expired = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            createLeague(OTHER_LEAGUE_ID, Collections.emptyList(), Collections.singletonList(expired),
                League.DraftStatus.OPEN, League.DraftType.AUCTION);
            givenOpenBids(ImmutableMap.of(
                LEAGUE_ID, Collections.singletonList(open),
                OTHER_LEAGUE_ID, Collections.singletonList(expired)));
            when(bidRepository.remove(OTHER_LEAGUE_ID, expired)).thenReturn(true);

            bidService.clearExpired();

            verify(leagueRepository, never()).findOne(LEAGUE_ID);
            verify(rosteredPlayerRepository).save(eq(OTHER_LEAGUE_ID), eq(TEAM_ID), any(RosteredPlayer.class));
        }

        private void givenExpiredAuctionInLeague(League.DraftStatus status, League.DraftType type) {

            Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
            createLeague(LEAGUE_ID, Collections.emptyList(), Collections.singletonList(bid), status, type);
            givenOpenBids(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
        }

        private void givenOpenBids(ImmutableMap<Long, Collection<Bid>> bids) {

            when(bidRepository.findAll()).thenReturn(bids);
        }
    }

    private League createLeague(Collection<RosteredPlayer> roster, List<Bid> openBids) {

        return createLeague(roster, openBids, League.DraftStatus.OPEN);
    }

    private League createLeague(Collection<RosteredPlayer> roster, List<Bid> openBids, League.DraftStatus status) {

        return createLeague(LEAGUE_ID, roster, openBids, status, League.DraftType.AUCTION);
    }

    private League createLeague(long leagueId, Collection<RosteredPlayer> roster, List<Bid> openBids,
        League.DraftStatus status, League.DraftType type) {

        LeagueSettings settings = new LeagueSettings(ROSTER_SIZE, BUDGET, AUCTION_LENGTH_SECONDS,
            BID_EXTENSION_SECONDS, BID_BUFFER_SECONDS);
        Team team = new Team(TEAM_ID, "teamName", roster, BigDecimal.ZERO, 3, false);
        League league = new League(leagueId, "leagueName", settings, openBids, Collections.singletonList(team), status,
            type);
        when(leagueRepository.findOne(leagueId)).thenReturn(Optional.of(league));
        // Not every test reaches the point of saving the bid.
        lenient().when(bidRepository.replace(eq(leagueId), any(Bid.class), any(Bid.class))).thenReturn(true);
        return league;
    }

    private void givenPlayerExists() {

        when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.of(createPlayer(PLAYER_ID)));
    }

    private void givenTeamIsCommissioner(boolean isCommissioner) {

        when(teamRepository.findOne(LEAGUE_ID, TEAM_ID)).thenReturn(Optional.of(
            new Team(TEAM_ID, "teamName", Collections.emptyList(), BigDecimal.ZERO, 3, isCommissioner)));
    }

    /**
     * The bid that was saved by accepting a bid.
     */
    private Bid savedBid() {

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository, atLeastOnce()).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());
        return captor.getAllValues().get(0);
    }

    private Bid otherTeamsBid(BigDecimal amount) {

        return createBid(PLAYER_ID, OTHER_TEAM_ID, amount, future(60));
    }

    private List<RosteredPlayer> fullRoster(int size) {

        return IntStream.range(0, size)
            .mapToObj(this::createPlayer)
            .map((p) -> new RosteredPlayer(p, BigDecimal.ONE))
            .collect(Collectors.toList());
    }

    private Bid createBid(long playerId, long teamId, BigDecimal amount, long time) {

        return new Bid(teamId, "teamName", createPlayer(playerId), amount, time);
    }

    private Player createPlayer(long id) {

        return new Player(id, "playerName", Collections.emptyList(), "realTeam", 1);
    }

    private static void assertAboutNow(int secondsFromNow, long actualMillis) {

        long expected = future(secondsFromNow);
        assertTrue(Math.abs(expected - actualMillis) < 1000,
            "Expected about " + secondsFromNow + "s from now, but was " + (actualMillis - expected) + "ms off.");
    }

    private static long future(int seconds) {

        return System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(seconds, TimeUnit.SECONDS);
    }

    private static long past(int seconds) {

        return System.currentTimeMillis() - TimeUnit.MILLISECONDS.convert(seconds, TimeUnit.SECONDS);
    }
}
