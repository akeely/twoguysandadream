package com.twoguysandadream.dal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.common.collect.Iterables;
import com.twoguysandadream.core.Bid;

public class BidDaoTest extends DaoTestSupport {

    private static final long EXPIRATION_TIME = 1_000_000L;

    @Autowired
    private BidDao bidDao;

    @Before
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
        assertEquals("Unexpected player.", PLAYER_ID, bid.getPlayer().getId());
        assertNull("Bid should not have a team.", bid.getTeamId());
    }

    @Test
    public void testFindAll_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);

        Map<Long, Collection<Bid>> bids = bidDao.findAll();

        Bid bid = Iterables.getOnlyElement(bids.get(LEAGUE_ID));
        assertEquals("Unexpected player.", PLAYER_ID, bid.getPlayer().getId());
        assertNull("Bid should not have a team.", bid.getTeamId());
    }

    @Test
    public void testSave_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        bidDao.save(LEAGUE_ID, new Bid(null, null, existing.getPlayer(), existing.getAmount(), EXPIRATION_TIME + 1));

        assertEquals("Expiration time should be updated.", EXPIRATION_TIME + 1,
            Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID)).getExpirationTime());
    }

    @Test
    public void testReplace() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue("Replace should succeed.", bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")));

        assertStoredBid(OTHER_TEAM_ID, "2");
    }

    @Test
    public void testReplace_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue("Replace should succeed.", bidDao.replace(LEAGUE_ID, existing, newBid(TEAM_ID, "0.5")));

        assertStoredBid(TEAM_ID, "0.5");
    }

    /**
     * If another bid was accepted after the existing bid was read, the stale replacement must not overwrite it.
     */
    @Test
    public void testReplace_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue("First replace should succeed.", bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "3")));

        assertFalse("Stale replace should fail.", bidDao.replace(LEAGUE_ID, stale, newBid(TEAM_ID, "2")));

        assertStoredBid(OTHER_TEAM_ID, "3");
    }

    @Test
    public void testReplace_removed() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue("Remove should succeed.", bidDao.remove(LEAGUE_ID, existing));

        assertFalse("Replace should fail.", bidDao.replace(LEAGUE_ID, existing, newBid(OTHER_TEAM_ID, "2")));

        assertTrue("Bid should not be recreated.", bidDao.findAll(LEAGUE_ID).isEmpty());
    }

    @Test
    public void testRemove() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue("Remove should succeed.", bidDao.remove(LEAGUE_ID, existing));

        assertTrue("Bid should be removed.", bidDao.findAll(LEAGUE_ID).isEmpty());
    }

    @Test
    public void testRemove_noTeam() {

        insertAuction(PLAYER_ID, null, "0", EXPIRATION_TIME);
        Bid existing = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));

        assertTrue("Remove should succeed.", bidDao.remove(LEAGUE_ID, existing));

        assertTrue("Bid should be removed.", bidDao.findAll(LEAGUE_ID).isEmpty());
    }

    /**
     * If a bid was accepted after the expired bid was read, the auction must not be closed with the stale winner.
     */
    @Test
    public void testRemove_outbid() {

        insertAuction(PLAYER_ID, TEAM_ID, "1", EXPIRATION_TIME);
        Bid stale = Iterables.getOnlyElement(bidDao.findAll(LEAGUE_ID));
        assertTrue("Replace should succeed.", bidDao.replace(LEAGUE_ID, stale, newBid(OTHER_TEAM_ID, "2")));

        assertFalse("Stale remove should fail.", bidDao.remove(LEAGUE_ID, stale));

        assertStoredBid(OTHER_TEAM_ID, "2");
    }

    private Bid newBid(long teamId, String amount) {

        return new Bid(teamId, "team" + teamId, player(PLAYER_ID), new BigDecimal(amount), EXPIRATION_TIME);
    }

    private void assertStoredBid(long teamId, String amount) {

        List<Bid> bids = bidDao.findAll(LEAGUE_ID);
        Bid stored = Iterables.getOnlyElement(bids);
        assertEquals("Unexpected leading team.", (Long) teamId, stored.getTeamId());
        assertEquals("Unexpected amount.", 0, new BigDecimal(amount).compareTo(stored.getAmount()));
    }
}
