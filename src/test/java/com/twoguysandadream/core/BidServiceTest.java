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

import org.junit.jupiter.api.BeforeEach;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BidServiceTest {

    private static final long LEAGUE_ID = 123;
    private static final long OTHER_LEAGUE_ID = 456;
    private static final long TEAM_ID = 111;
    private static final long PLAYER_ID = 321;

    private static final int ROSTER_SIZE = 10;
    private static final BigDecimal BUDGET = new BigDecimal("100");
    private static final BigDecimal MIN_BID = new BigDecimal("0.5");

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

    /**
     * A player nominated by the commissioner has no leading team. Any team should be able to bid on them.
     */
    @Test
    public void testAcceptBid_noLeadingTeam() throws Exception {

        Bid bid = new Bid(null, null, createPlayer(PLAYER_ID), BigDecimal.ZERO, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, MIN_BID);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), eq(bid), captor.capture());

        assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team making bid.");
        assertEquals(MIN_BID, captor.getValue().amount(), "Unexpected bid amount.");
    }

    /**
     * Another team's open bid with no leading team must not break the roster and funds checks.
     */
    @Test
    public void testAcceptBid_otherBidWithNoLeadingTeam() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));
        Bid nomination = new Bid(null, null, createPlayer(PLAYER_ID + 1), BigDecimal.ZERO, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid, nomination));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

        verify(bidRepository).replace(eq(LEAGUE_ID), eq(bid), any(Bid.class));
    }

    /**
     * If another bid is accepted between reading the auction and saving this bid, this bid must be rejected rather
     * than overwriting the other one.
     */
    @Test
    public void testAcceptBid_concurrentBid() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));
        when(bidRepository.replace(eq(LEAGUE_ID), eq(bid), any(Bid.class))).thenReturn(false);

        assertThrows(BidConflictException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    @Test
    public void testAddPlayer() throws Exception {

        createLeague(Collections.emptyList(), Collections.emptyList());
        when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.of(createPlayer(PLAYER_ID)));
        when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(true);

        bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);

        verify(teamRepository).decrementAdds(LEAGUE_ID, TEAM_ID);
        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).create(eq(LEAGUE_ID), captor.capture());
        assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player added.");
        assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team adding player.");
        assertEquals(MIN_BID, captor.getValue().amount(), "Unexpected initial bid.");
    }

    /**
     * The team's adds can be used up by a concurrent request after the league was read. The add must be claimed
     * atomically before the player is put up for auction.
     */
    @Test
    public void testAddPlayer_addsUsedConcurrently() throws Exception {

        createLeague(Collections.emptyList(), Collections.emptyList());
        when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.of(createPlayer(PLAYER_ID)));
        when(teamRepository.decrementAdds(LEAGUE_ID, TEAM_ID)).thenReturn(false);

        try {
            bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID);
            fail("Expected the add to be rejected.");
        } catch (NoAddsRemainingException e) {
            // expected
        }

        verify(bidRepository, never()).create(anyLong(), any(Bid.class));
    }

    @Test
    public void testAddPlayer_unknownPlayer() throws Exception {

        createLeague(Collections.emptyList(), Collections.emptyList());
        when(playerRepository.findOne(PLAYER_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bidService.addPlayer(LEAGUE_ID, TEAM_ID, PLAYER_ID));
    }

    @Test
    public void testAcceptBid_unknownLeague() throws Exception {

        when(leagueRepository.findOne(LEAGUE_ID)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    @Test
    public void testAcceptBid_unknownTeam() throws Exception {

        createLeague(Collections.emptyList(), Collections.emptyList());

        assertThrows(NotFoundException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID + 1, PLAYER_ID, BigDecimal.TEN));
    }

    @Test
    public void testClearExpired() {

        Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
        createLeague(Collections.emptyList(), Collections.singletonList(bid));
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
        when(bidRepository.remove(LEAGUE_ID, bid)).thenReturn(true);

        bidService.clearExpired();

        ArgumentCaptor<RosteredPlayer> captor = ArgumentCaptor.forClass(RosteredPlayer.class);
        verify(rosteredPlayerRepository).save(eq(LEAGUE_ID), eq(TEAM_ID), captor.capture());
        assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player won.");
        assertEquals(BigDecimal.TEN, captor.getValue().cost(), "Unexpected price.");
        verify(teamRepository).incrementAdds(LEAGUE_ID, TEAM_ID);
    }

    @Test
    public void testClearExpired_notExpired() {

        Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, future(60));
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));

        bidService.clearExpired();

        verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
        verifyNoInteractions(rosteredPlayerRepository);
    }

    /**
     * The expiration job runs every 100ms, so it should only load the leagues that have an expired auction.
     */
    @Test
    public void testClearExpired_onlyLoadsLeaguesWithExpiredAuctions() {

        Bid open = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, future(60));
        Bid expired = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
        createLeague(OTHER_LEAGUE_ID, Collections.emptyList(), Collections.singletonList(expired),
            League.DraftStatus.OPEN);
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(
            LEAGUE_ID, Collections.singletonList(open),
            OTHER_LEAGUE_ID, Collections.singletonList(expired)));
        when(bidRepository.remove(OTHER_LEAGUE_ID, expired)).thenReturn(true);

        bidService.clearExpired();

        verify(leagueRepository, never()).findOne(LEAGUE_ID);
        verify(rosteredPlayerRepository).save(eq(OTHER_LEAGUE_ID), eq(TEAM_ID), any(RosteredPlayer.class));
    }

    /**
     * An auction that expires with no leading team is removed without awarding the player to anyone.
     */
    @Test
    public void testClearExpired_noLeadingTeam() {

        Bid bid = new Bid(null, null, createPlayer(PLAYER_ID), BigDecimal.ZERO, past(1));
        createLeague(Collections.emptyList(), Collections.singletonList(bid));
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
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
    public void testClearExpired_bidChanged() {

        Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
        League league = createLeague(Collections.emptyList(), Collections.singletonList(bid));
        lenient().when(teamRepository.findOne(LEAGUE_ID, TEAM_ID)).thenReturn(Optional.of(league.getTeams().get(0)));
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));
        when(bidRepository.remove(LEAGUE_ID, bid)).thenReturn(false);

        bidService.clearExpired();

        verifyNoInteractions(rosteredPlayerRepository);
        verify(teamRepository, never()).incrementAdds(anyLong(), anyLong());
    }

    /**
     * A failure closing one auction must not prevent other auctions from being closed.
     */
    @Test
    public void testClearExpired_failureDoesNotBlockOtherLeagues() {

        Bid failing = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, past(1));
        Bid other = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
        createLeague(LEAGUE_ID, Collections.emptyList(), Collections.singletonList(failing), League.DraftStatus.OPEN);
        createLeague(OTHER_LEAGUE_ID, Collections.emptyList(), Collections.singletonList(other),
            League.DraftStatus.OPEN);
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(
            LEAGUE_ID, Collections.singletonList(failing),
            OTHER_LEAGUE_ID, Collections.singletonList(other)));
        when(bidRepository.remove(LEAGUE_ID, failing)).thenThrow(new RuntimeException("database failure"));
        when(bidRepository.remove(OTHER_LEAGUE_ID, other)).thenReturn(true);

        bidService.clearExpired();

        verify(rosteredPlayerRepository).save(eq(OTHER_LEAGUE_ID), eq(TEAM_ID), any(RosteredPlayer.class));
    }

    @Test
    public void testClearExpired_paused() {

        Bid bid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.TEN, past(1));
        createLeague(Collections.emptyList(), Collections.singletonList(bid), League.DraftStatus.PAUSED);
        when(bidRepository.findAll()).thenReturn(ImmutableMap.of(LEAGUE_ID, Collections.singletonList(bid)));

        bidService.clearExpired();

        verify(bidRepository, never()).remove(anyLong(), any(Bid.class));
    }

    @Test
    public void testAcceptBid() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = BigDecimal.TEN;

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());

        assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player bid on.");
        assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team making bid.");
        assertEquals(amount, captor.getValue().amount(), "Unexpected bid amount.");
    }

    @Test
    public void testAcceptBid_under10Min() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("1.5");

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());

        assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player bid on.");
        assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team making bid.");
        assertEquals(amount, captor.getValue().amount(), "Unexpected bid amount.");
    }

    @Test
    public void testAcceptBid_over10Min() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.TEN, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("11");

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());

        assertEquals(PLAYER_ID, captor.getValue().player().id(), "Unexpected player bid on.");
        assertEquals((Long) TEAM_ID, captor.getValue().teamId(), "Unexpected team making bid.");
        assertEquals(amount, captor.getValue().amount(), "Unexpected bid amount.");
    }

    @Test
    public void testAcceptBid_insufficient() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = BigDecimal.ONE;

        assertThrows(InsufficientBidException.class, () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount));
    }

    @Test
    public void testAcceptBid_under10Insufficient() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("1.1");

        assertThrows(InsufficientBidException.class, () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount));
    }

    @Test
    public void testAcceptBid_over10Insufficient() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.TEN, future(60));

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("10.5");

        assertThrows(InsufficientBidException.class, () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount));
    }

    @Test
    public void testAcceptBid_rosterFull() throws Exception {

        List<RosteredPlayer> roster = IntStream.range(0, ROSTER_SIZE)
            .mapToObj(this::createPlayer)
            .map((p) -> new RosteredPlayer(p, BigDecimal.ONE))
            .collect(Collectors.toList());

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(roster, Collections.singletonList(bid));

        assertThrows(RosterFullException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    /**
     * Verify that if the current leading bids for a team would fill the roster, then the team cannot bid on another
     * player.
     */
    @Test
    public void testAcceptBid_rosterFullWithOpenBids() throws Exception {

        List<RosteredPlayer> roster = IntStream.range(0, ROSTER_SIZE - 1)
            .mapToObj(this::createPlayer)
            .map((p) -> new RosteredPlayer(p, BigDecimal.ONE))
            .collect(Collectors.toList());

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));
        Bid teamsBid = createBid(PLAYER_ID + 1, TEAM_ID, BigDecimal.TEN, future(60));

        createLeague(roster, ImmutableList.of(bid, teamsBid));

        assertThrows(RosterFullException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    /**
     * Verify that if a current bid would fill a team's roster, that team can still increase the bid on a player that
     * player.
     */
    @Test
    public void testAcceptBid_rosterFullWithOpenBidsUpdateBid() throws Exception {

        List<RosteredPlayer> roster = IntStream.range(0, ROSTER_SIZE - 1)
            .mapToObj(this::createPlayer)
            .map((p) -> new RosteredPlayer(p, BigDecimal.ONE))
            .collect(Collectors.toList());

        Bid bid = createBid(PLAYER_ID + 1, 1, BigDecimal.ONE, future(60));
        Bid teamsBid = createBid(PLAYER_ID, TEAM_ID, BigDecimal.ONE, future(60));

        createLeague(roster, ImmutableList.of(bid, teamsBid));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);
    }

    @Test
    public void testAcceptBid_insufficientFunds() throws Exception {

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid));

        assertThrows(InsufficientFundsException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BUDGET.add(BigDecimal.ONE)));
    }

    /**
     * Ensure that a team must reserve enough funds for all open roster spots.
     */
    @Test
    public void testAcceptBid_insufficientFundsOpenRosterSpots() throws Exception {

        BigDecimal reservedBudget = MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 1));

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid));

        assertThrows(InsufficientFundsException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BUDGET.subtract(reservedBudget).add(MIN_BID)));
    }

    /**
     * Verify the reserved funds for open roster spots is not too large.
     * @see #testAcceptBid_insufficientFundsOpenRosterSpots()
     */
    @Test
    public void testAcceptBid_sufficientFundsOpenRosterSpots() throws Exception {

        BigDecimal reservedBudget = MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 1));

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BUDGET.subtract(reservedBudget));
    }

    /**
     * Test that a bid cannot be made if the budget is used on other open bids.
     */
    @Test
    public void testAcceptBid_insufficientFundsOtherBids() throws Exception {

        BigDecimal halfBudget = BUDGET.divide(BigDecimal.valueOf(2));

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));
        Bid otherBid = createBid(PLAYER_ID + 1, TEAM_ID, halfBudget, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid, otherBid));

        assertThrows(InsufficientFundsException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, halfBudget.add(BigDecimal.ONE)));
    }

    /**
     * A roster spot that will be filled by another open bid is already paid for by that bid, so no minimum bid
     * should be reserved for it.
     */
    @Test
    public void testAcceptBid_sufficientFundsOtherBidsOpenRosterSpots() throws Exception {

        BigDecimal otherAmount = BigDecimal.TEN;
        // One spot for this player, one for the other bid, and the minimum bid for each remaining spot.
        BigDecimal reservedBudget = MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 2));
        BigDecimal maxBid = BUDGET.subtract(otherAmount).subtract(reservedBudget);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));
        Bid otherBid = createBid(PLAYER_ID + 1, TEAM_ID, otherAmount, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid, otherBid));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBid);
    }

    /**
     * @see #testAcceptBid_sufficientFundsOtherBidsOpenRosterSpots()
     */
    @Test
    public void testAcceptBid_insufficientFundsOtherBidsOpenRosterSpots() throws Exception {

        BigDecimal otherAmount = BigDecimal.TEN;
        BigDecimal reservedBudget = MIN_BID.multiply(new BigDecimal(ROSTER_SIZE - 2));
        BigDecimal maxBid = BUDGET.subtract(otherAmount).subtract(reservedBudget);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, future(60));
        Bid otherBid = createBid(PLAYER_ID + 1, TEAM_ID, otherAmount, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid, otherBid));

        assertThrows(InsufficientFundsException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, maxBid.add(MIN_BID)));
    }

    /**
     * Test that increasing an existing bid does not cause insufficient funds.
     */
    @Test
    public void testAcceptBid_updateBid() throws Exception {

        BigDecimal halfBudget = BUDGET.divide(BigDecimal.valueOf(2));

        Bid bid = createBid(PLAYER_ID, TEAM_ID, halfBudget, future(60));

        createLeague(Collections.emptyList(), ImmutableList.of(bid));

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, halfBudget.add(BigDecimal.ONE));
    }

    @Test
    public void testAcceptBid_noExtension() throws Exception {

        long expirationTime = future(70);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, expirationTime);

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("1.5");

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());

        assertEquals(expirationTime, captor.getValue().expirationTime(), "Unexpected expiration time.");
    }

    @Test
    public void testAcceptBid_extendTime() throws Exception {

        long expirationTime = future(50);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, expirationTime);

        createLeague(Collections.emptyList(), Collections.singletonList(bid));

        BigDecimal amount = new BigDecimal("1.5");

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, amount);

        ArgumentCaptor<Bid> captor = ArgumentCaptor.forClass(Bid.class);
        verify(bidRepository).replace(eq(LEAGUE_ID), any(Bid.class), captor.capture());

        assertTrue((captor.getValue().expirationTime() - future(60)) < 100,
            "Expiration time should have been extended.");
    }

    @Test
    public void testAcceptBid_expired() throws Exception {

        long expirationTime = past(1);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, expirationTime);

        createLeague(Collections.emptyList(), ImmutableList.of(bid));

        assertThrows(AuctionExpiredException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    @Test
    public void testAcceptBid_notAvailable() throws Exception {

        createLeague(Collections.emptyList(), Collections.emptyList());

        assertThrows(AuctionExpiredException.class,
            () -> bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN));
    }

    /**
     * Test that a bid can be made on an expired player if the draft is paused.
     *
     * @see #testAcceptBid_expired()
     */
    @Test
    public void testAcceptBid_paused() throws Exception {

        long expirationTime = past(1);

        Bid bid = createBid(PLAYER_ID, 1, BigDecimal.ONE, expirationTime);

        createLeague(Collections.emptyList(), ImmutableList.of(bid), League.DraftStatus.PAUSED);

        bidService.acceptBid(LEAGUE_ID, TEAM_ID, PLAYER_ID, BigDecimal.TEN);

    }

    private League createLeague(Collection<RosteredPlayer> roster, List<Bid> openBids) {

        return createLeague(roster, openBids, League.DraftStatus.OPEN);
    }

    private League createLeague(Collection<RosteredPlayer> roster, List<Bid> openBids, League.DraftStatus status) {

        return createLeague(LEAGUE_ID, roster, openBids, status);
    }

    private League createLeague(long leagueId, Collection<RosteredPlayer> roster, List<Bid> openBids,
        League.DraftStatus status) {

        LeagueSettings settings = createSettings();
        List<Team> teams = createTeams(roster);
        League league = new League(leagueId, "leagueName", settings, openBids, teams, status,
            League.DraftType.AUCTION);
        when(leagueRepository.findOne(leagueId)).thenReturn(Optional.of(league));
        // Not every test reaches the point of saving the bid.
        lenient().when(bidRepository.replace(eq(leagueId), any(Bid.class), any(Bid.class))).thenReturn(true);
        return league;
    }

    private LeagueSettings createSettings() {
        return new LeagueSettings(ROSTER_SIZE, BUDGET, 120, 60, 60);
    }

    private Bid createBid(long playerId, long teamId, BigDecimal amount, long time) {

        return new Bid(teamId, "teamName", createPlayer(playerId), amount, time);
    }

    private List<Team> createTeams(Collection<RosteredPlayer> roster) {
        Team team = new Team(TEAM_ID, "teamName", roster, BigDecimal.ZERO, 3, false);
        return Collections.singletonList(team);
    }

    private Player createPlayer(long id) {

        return new Player(id, "playerName", Collections.emptyList(), "realTeam", 1);
    }

    private long future(int seconds) {

        return System.currentTimeMillis() + TimeUnit.MILLISECONDS.convert(seconds, TimeUnit.SECONDS);
    }

    private long past(int seconds) {

        return System.currentTimeMillis() - TimeUnit.MILLISECONDS.convert(seconds, TimeUnit.SECONDS);
    }
}
