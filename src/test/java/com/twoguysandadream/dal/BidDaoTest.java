package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Iterables;
import com.twoguysandadream.core.Bid;

@DisplayName("Open bids")
public class BidDaoTest extends DaoTestSupport {

    private static final long EXPIRATION_TIME = 1_000_000L;

    @Autowired
    private BidDao bidDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, 30, 10);
        insertTeam(TEAM_ID, 1);
        insertTeam(OTHER_TEAM_ID, 1);
        insertPlayer(PLAYER_ID);
    }

    /**
     * A commissioner can put a player up for auction without a leading team.
     */
    @Test
    @DisplayName("can be created with no leading team, for a commissioner's nomination")
    public void testCreate_noTeam() {

        bidDao.create(LEAGUE_ID, new Bid(null, null, player(PLAYER_ID), BigDecimal.ZERO, EXPIRATION_TIME));

        Bid bid = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertEquals(PLAYER_ID, bid.player().id(), "Unexpected player.");
        assertNull(bid.teamId(), "Bid should not have a team.");
    }

    @Test
    @DisplayName("with no leading team are listed with the other open bids")
    public void testFindAll_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);

        Map<Long, Collection<Bid>> bids = bidDao.findAll();

        Bid bid = Iterables.getOnlyElement(bids.get(LEAGUE_ID));
        assertEquals(PLAYER_ID, bid.player().id(), "Unexpected player.");
        assertNull(bid.teamId(), "Bid should not have a team.");
    }

    @Test
    @DisplayName("with no leading team can have their expiration changed")
    public void testSave_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        bidDao.save(LEAGUE_ID, new Bid(null, null, existing.player(), existing.amount(), EXPIRATION_TIME + 1));

        assertEquals(EXPIRATION_TIME + 1, Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID)).expirationTime(),
            "Expiration time should be updated.");
    }

    @Test
    @DisplayName("are replaced by a higher bid")
    public void testReplace() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")), "Replace should succeed.");

        assertStoredBid(OTHER_TEAM_ID, "2");
    }

    @Test
    @DisplayName("with no leading team are replaced by the first bid")
    public void testReplace_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.replace(LEAGUE_ID, existing, newBid(TEAM_ID, "0.5")), "Replace should succeed.");

        assertStoredBid(TEAM_ID, "0.5");
    }

    /**
     * If another bid was accepted after the existing bid was read, the stale replacement must not overwrite it.
     */
    @Test
    @DisplayName("aren't replaced using a stale bid after someone else outbid it")
    public void testReplace_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "3")), "First replace should succeed.");

        assertFalse(bidDao.replace(LEAGUE_ID, stale, newBid(TEAM_ID, "2")), "Stale replace should fail.");

        assertStoredBid(OTHER_TEAM_ID, "3");
    }

    @Test
    @DisplayName("aren't recreated by a bid after the auction closed")
    public void testReplace_removed() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.remove(LEAGUE_ID, existing), "Remove should succeed.");

        assertFalse(bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")), "Replace should fail.");

        assertTrue(bidDao.findAll(LEAGUE_ID).isEmpty(), "Bid should not be recreated.");
    }

    @Test
    @DisplayName("are removed when the auction closes")
    public void testRemove() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.remove(LEAGUE_ID, existing), "Remove should succeed.");

        assertTrue(bidDao.findAll(LEAGUE_ID).isEmpty(), "Bid should be removed.");
    }

    @Test
    @DisplayName("with no leading team are removed when the auction closes")
    public void testRemove_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.remove(LEAGUE_ID, existing), "Remove should succeed.");

        assertTrue(bidDao.findAll(LEAGUE_ID).isEmpty(), "Bid should be removed.");
    }

    /**
     * If a bid was accepted after the expired bid was read, the auction must not be closed with the stale winner.
     */
    @Test
    @DisplayName("aren't removed using a stale bid after someone else outbid it")
    public void testRemove_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "2")), "Replace should succeed.");

        assertFalse(bidDao.remove(LEAGUE_ID, stale), "Stale remove should fail.");

        assertStoredBid(OTHER_TEAM_ID, "2");
    }

    @Test
    @DisplayName("are listed for every league, grouped by league")
    public void testFindAll_groupedByLeague() {

        insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);
        insertPlayer(PLAYER_ID + 1);
        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        insertAuction(OTHER_LEAGUE_ID, PLAYER_ID + 1, null, "0", EXPIRATION_TIME);

        Map<Long, Collection<Bid>> bids = bidDao.findAll();

        assertEquals(PLAYER_ID, Iterables.getOnlyElement(bids.get(LEAGUE_ID)).player().id());
        assertEquals(PLAYER_ID + 1, Iterables.getOnlyElement(bids.get(OTHER_LEAGUE_ID)).player().id());
        assertEquals(PLAYER_ID, Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID)).player().id(),
            "Only the league's own bids should be listed.");
    }

    /**
     * Each league runs its own draft, so the same player can be nominated in more than one league.
     */
    @Test
    @Disabled("Known bug: after the V1.4 migration the auction_players primary key is (playerid) alone, because "
        + "dropping the league column dropped it from the key and (leagueid, playerid) was never added back as it "
        + "was for players_won. Nominating a player already up for auction in another league fails with a "
        + "duplicate key error.")
    @DisplayName("can be for the same player in two leagues at once")
    public void testCreate_samePlayerInTwoLeagues() {

        insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);

        bidDao.create(LEAGUE_ID, newBid(TEAM_ID, "0.5"));
        bidDao.create(OTHER_LEAGUE_ID, new Bid(null, null, player(PLAYER_ID), BigDecimal.ZERO, EXPIRATION_TIME));

        assertEquals(PLAYER_ID, Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID)).player().id());
        assertEquals(PLAYER_ID, Iterables.getOnlyElement(bidDao.findAll(OTHER_LEAGUE_ID)).player().id());
    }

    private Bid newBid(long teamId, String amount) {

        return new Bid(teamId, "team" + teamId, player(PLAYER_ID), new BigDecimal(amount), EXPIRATION_TIME);
    }

    private void assertStoredBid(long teamId, String amount) {

        List<Bid> bids = bidDao.findAll(LEAGUE_ID);
        Bid stored = Iterables.getOnlyElement(bids);
        assertEquals((Long) teamId, stored.teamId(), "Unexpected leading team.");
        assertEquals(0, new BigDecimal(amount).compareTo(stored.amount()), "Unexpected amount.");
    }
}
