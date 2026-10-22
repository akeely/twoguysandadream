package com.twoguysandadream.core;

import com.twoguysandadream.core.exception.AuctionExpiredException;
import com.twoguysandadream.core.exception.BidConflictException;
import com.twoguysandadream.core.exception.BidException;
import com.twoguysandadream.core.exception.InsufficientBidException;
import com.twoguysandadream.core.exception.InsufficientFundsException;
import com.twoguysandadream.core.exception.NoAddsRemainingException;
import com.twoguysandadream.core.exception.NotFoundException;
import com.twoguysandadream.core.exception.RosterFullException;
import com.twoguysandadream.resources.AuthorizationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BidService {

    private static final Logger LOG = LoggerFactory.getLogger(BidService.class);

    private static final BigDecimal INITIAL_BID = new BigDecimal("0.5");

    private final LeagueRepository leagueRepository;
    private final BidRepository bidRepository;
    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final RosteredPlayerRepository rosteredPlayerRepository;
    private final TransactionOperations transactionOperations;

    @Autowired
    public BidService(LeagueRepository leagueRepository, BidRepository bidRepository, PlayerRepository playerRepository,
        TeamRepository teamRepository, RosteredPlayerRepository rosteredPlayerRepository,
        TransactionOperations transactionOperations) {

        this.leagueRepository = leagueRepository;
        this.bidRepository = bidRepository;
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
        this.rosteredPlayerRepository = rosteredPlayerRepository;
        this.transactionOperations = transactionOperations;
    }

    @Transactional
    public void acceptBid(long leagueId, long teamId, long playerId, BigDecimal amount) throws BidException {

        League league = leagueRepository.findOne(leagueId).orElseThrow(
            () -> new NotFoundException("No league with id " + leagueId));

        Team team = league.getTeams().stream().filter((t) -> t.getId() == teamId).findFirst()
            .orElseThrow(() -> new NotFoundException("No team " + teamId + " exists in league " + leagueId));

        Bid existingBid = league.getAuctionBoard().stream().filter((b) -> b.getPlayer().getId() == playerId)
            .findAny().orElseThrow(() -> new AuctionExpiredException(playerId));

        checkExpired(existingBid, league.getDraftStatus());
        validateRosterSpace(team, existingBid, league);
        validateBid(existingBid, amount);
        validateFunds(league, team, existingBid, league.getAuctionBoard(), amount);

        long expirationTime = getExpirationTime(league, existingBid);
        Bid newBid = new Bid(teamId, team.getName(), existingBid.getPlayer(), amount, expirationTime);

        if (!bidRepository.replace(leagueId, existingBid, newBid)) {
            throw new BidConflictException(playerId);
        }
        LOG.info("Saved successful bid of ${} for {} by {}.", amount, newBid.getPlayer().getName(), newBid.getTeam());
    }

    @Transactional
    public void addPlayer(long leagueId, long teamId, long playerId) throws BidException {

        League league = leagueRepository.findOne(leagueId).orElseThrow(
            () -> new NotFoundException("No league with id " + leagueId));

        Team team = league.getTeams().stream().filter((t) -> t.getId() == teamId).findFirst()
            .orElseThrow(() -> new NotFoundException("No team " + teamId + " exists in league " + leagueId));

        validateAvailable(league, playerId);
        validateRosterSpace(team, null, league);
        Player player = getPlayer(playerId);
        useAdd(leagueId, team);

        Bid bid = new Bid(teamId, team.getName(), player, INITIAL_BID, league.getSettings().getExpirationTime());

        bidRepository.create(leagueId, bid);
    }

    /**
     * Close any expired auctions. This is intentionally not transactional; each auction is closed in its own
     * transaction so that a failure closing one does not prevent the others from closing.
     */
    @Scheduled(fixedRate = 100L)
    public void clearExpired() {

        Map<Long, Collection<Bid>> openBids = bidRepository.findAll();
        for (Map.Entry<Long, Collection<Bid>> leagueBids : openBids.entrySet()) {

            long leagueId = leagueBids.getKey();
            List<Bid> expiredBids = leagueBids.getValue().stream()
                    .filter(b -> isExpired(b, League.DraftStatus.OPEN))
                    .collect(Collectors.toList());

            // Loading a league takes several queries, so skip leagues with nothing to close.
            if (expiredBids.isEmpty()) {
                continue;
            }

            Optional<League> league = leagueRepository.findOne(leagueId);

            if (league
                    .filter(l -> l.getDraftStatus().equals(League.DraftStatus.OPEN))
                    .filter(l -> l.getDraftType().equals(League.DraftType.AUCTION))
                    .isPresent()) {

                expiredBids.forEach(b -> closeAuction(leagueId, b));
            }
            else {
                // This runs every 100ms, so only log at debug level.
                LOG.debug("Skipping expiration for league {} because draft status is {}.", leagueId,
                        league.map(League::getDraftStatusDescription).orElse("unknown."));
            }
        }
    }

    private void closeAuction(long leagueId, Bid bid) {

        try {
            transactionOperations.executeWithoutResult(status -> awardPlayer(leagueId, bid));
        } catch (RuntimeException e) {
            LOG.error("Failed to close auction for {} in league {}.", bid.getPlayer().getName(), leagueId, e);
        }
    }

    private void awardPlayer(long leagueId, Bid bid) {

        // The bid is only removed if it is unchanged since it was read, so a bid accepted in the meantime is never
        // awarded using the stale amount or team.
        if (!bidRepository.remove(leagueId, bid)) {
            LOG.info("Auction for {} changed before it could be closed.", bid.getPlayer().getName());
            return;
        }

        if (bid.getTeamId() == null) {
            LOG.info("{} expired with no bids.", bid.getPlayer().getName());
            return;
        }

        LOG.info("{} won by {} for ${}.", bid.getPlayer().getName(), bid.getTeam(), bid.getAmount());
        rosteredPlayerRepository.save(leagueId, bid.getTeamId(), toRosteredPlayer(bid));
        teamRepository.incrementAdds(leagueId, bid.getTeamId());
    }

    private boolean isExpired(Bid bid, League.DraftStatus status) {

        return bid.getExpirationTime() < System.currentTimeMillis() && status != League.DraftStatus.PAUSED;
    }

    private RosteredPlayer toRosteredPlayer(Bid bid) {

        return new RosteredPlayer(bid.getPlayer(), bid.getAmount());
    }

    private void useAdd(long leagueId, Team team) throws NoAddsRemainingException {

        // Checked against the stored count rather than the team read earlier, in case the add was used concurrently.
        if (!teamRepository.decrementAdds(leagueId, team.getId())) {
            throw new NoAddsRemainingException(team.getName());
        }
    }

    @Transactional
    public void addPlayerAsCommisioner(long leagueId, long teamId, long playerId) throws BidException {

        teamRepository.findOne(leagueId, teamId)
                .filter(Team::isCommissioner)
                .orElseThrow(() -> new AuthorizationException("Must be commissioner to add player as commissioner."));

        League league = leagueRepository.findOne(leagueId).orElseThrow(
            () -> new NotFoundException("No league with id " + leagueId));

        validateAvailable(league, playerId);

        Bid bid = new Bid(null, null, getPlayer(playerId), BigDecimal.ZERO, league.getSettings().getExpirationTime());

        bidRepository.create(leagueId, bid);
    }

    /**
     * Null-safe, since a player put up for auction by the commissioner has no leading team.
     */
    private boolean isLeadingTeam(Team team, Bid bid) {

        return Long.valueOf(team.getId()).equals(bid.getTeamId());
    }

    private void validateAvailable(League league, long playerId) throws AuctionExpiredException {

        if (league.getAuctionBoard().stream()
                .anyMatch((b) -> b.getPlayer().getId() == playerId)) {

            throw new AuctionExpiredException(playerId);
        }

        if (league.getTeams().stream()
                .map(Team::getRoster)
                .flatMap(Collection::stream)
                .anyMatch((p) -> p.getPlayer().getId() == playerId)) {

            throw new AuctionExpiredException(playerId);
        }
    }

    private void validateRosterSpace(Team team, Bid existingBid, League league) throws RosterFullException {

        if (existingBid != null && isLeadingTeam(team, existingBid)) {
            return;
        }

        int availableSpaces = league.getTeamStatistics().get(team.getId()).getOpenRosterSpots();
        long openBids = league.getAuctionBoard().stream().filter((b) -> isLeadingTeam(team, b)).count();

        if (availableSpaces <= openBids) {
            throw new RosterFullException();
        }
    }

    private void checkExpired(Bid existingBid, League.DraftStatus status) throws AuctionExpiredException {

        if (isExpired(existingBid, status)) {
            throw new AuctionExpiredException(existingBid.getPlayer().getId());
        }
    }

    private void validateFunds(League league, Team team, Bid existingBid, List<Bid> allOpenBids, BigDecimal amount)
        throws InsufficientFundsException {

        Map<Long, TeamStatistics> map = league.getTeamStatistics();
        TeamStatistics statistics = map.get(team.getId());
        List<Bid> otherLeadingBids = allOpenBids.stream()
            .filter((b) -> isLeadingTeam(team, b))
            .filter(b -> existingBid == null || b.getPlayer().getId() != existingBid.getPlayer().getId())
            .collect(Collectors.toList());
        BigDecimal otherBidsTotal = otherLeadingBids.stream()
            .map(Bid::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // The max bid reserves the minimum bid for every other open roster spot. The spots that the other leading bids
        // will fill are paid for by those bids, so their reserve is returned.
        BigDecimal reservedForOtherBids = league.getSettings().getMinimumBid()
            .multiply(BigDecimal.valueOf(otherLeadingBids.size()));
        BigDecimal maxBid = statistics.getMaxBid().subtract(otherBidsTotal).add(reservedForOtherBids);

        if (amount.compareTo(maxBid) > 0) {
            throw new InsufficientFundsException(amount, maxBid);
        }
    }

    private void validateBid(Bid existingBid, BigDecimal amount) throws InsufficientBidException {

        BigDecimal minBid = new BigDecimal("0.5");
        if (existingBid.getAmount().compareTo(BigDecimal.TEN) >= 0) {
            minBid = BigDecimal.ONE;
        }

        if (existingBid.getAmount().add(minBid).compareTo(amount) > 0) {
            throw new InsufficientBidException(amount, existingBid.getAmount().add(minBid));
        }

    }

    private Player getPlayer(long playerId) {

        return playerRepository.findOne(playerId)
            .orElseThrow(() -> new NotFoundException("No such player " + playerId));
    }

    private long getExpirationTime(League league, Bid existingBid) {

        return league.getSettings().getExpirationTime(existingBid.getExpirationTime());
    }
}
