package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.twoguysandadream.core.LeagueSettings;

public class LeagueDaoTest extends DaoTestSupport {

    private static final long BID_TIME_EXTENSION = 30;
    private static final long BID_TIME_BUFFER = 10;

    @Autowired
    private LeagueDao leagueDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, BID_TIME_EXTENSION, BID_TIME_BUFFER);
    }

    /**
     * A bid with more time remaining than the buffer should not have its expiration changed.
     */
    @Test
    public void testFindOne_bidOutsideBuffer() {

        long existingExpiration = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(20);

        assertEquals(existingExpiration, getSettings().getExpirationTime(existingExpiration),
            "Expiration should not be extended.");
    }

    @Test
    public void testFindOne_bidInsideBuffer() {

        long existingExpiration = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(5);

        long expiration = getSettings().getExpirationTime(existingExpiration);

        long expected = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(BID_TIME_EXTENSION);
        assertTrue(Math.abs(expected - expiration) < 1000, "Expiration should be extended.");
    }

    private LeagueSettings getSettings() {

        return leagueDao.findOne(LEAGUE_ID).orElseThrow(AssertionError::new).getSettings();
    }
}
