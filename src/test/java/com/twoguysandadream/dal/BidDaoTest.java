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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Iterables;
import com.twoguysandadream.core.Bid;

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
    public void testCreate_noTeam() {

        bidDao.create(LEAGUE_ID, new Bid(null, null, player(PLAYER_ID), BigDecimal.ZERO, EXPIRATION_TIME));

        Bid bid = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertEquals(PLAYER_ID, bid.player().id(), "Unexpected player.");
        assertNull(bid.teamId(), "Bid should not have a team.");
    }

    @Test
    public void testFindAll_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);

        Map<Long, Collection<Bid>> bids = bidDao.findAll();

        Bid bid = Iterables.getOnlyElement(bids.get(LEAGUE_ID));
        assertEquals(PLAYER_ID, bid.player().id(), "Unexpected player.");
        assertNull(bid.teamId(), "Bid should not have a team.");
    }

    @Test
    public void testSave_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        bidDao.save(LEAGUE_ID, new Bid(null, null, existing.player(), existing.amount(), EXPIRATION_TIME + 1));

        assertEquals(EXPIRATION_TIME + 1, Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID)).expirationTime(),
            "Expiration time should be updated.");
    }

    @Test
    public void testReplace() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")), "Replace should succeed.");

        assertStoredBid(OTHER_TEAM_ID, "2");
    }

    @Test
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
    public void testReplace_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "3")), "First replace should succeed.");

        assertFalse(bidDao.replace(LEAGUE_ID, stale, newBid(TEAM_ID, "2")), "Stale replace should fail.");

        assertStoredBid(OTHER_TEAM_ID, "3");
    }

    @Test
    public void testReplace_removed() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.remove(LEAGUE_ID, existing), "Remove should succeed.");

        assertFalse(bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")), "Replace should fail.");

        assertTrue(bidDao.findAll(LEAGUE_ID).isEmpty(), "Bid should not be recreated.");
    }

    @Test
    public void testRemove() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue(bidDao.remove(LEAGUE_ID, existing), "Remove should succeed.");

        assertTrue(bidDao.findAll(LEAGUE_ID).isEmpty(), "Bid should be removed.");
    }

    @Test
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
    public void testRemove_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue(bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "2")), "Replace should succeed.");

        assertFalse(bidDao.remove(LEAGUE_ID, stale), "Stale remove should fail.");

        assertStoredBid(OTHER_TEAM_ID, "2");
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
