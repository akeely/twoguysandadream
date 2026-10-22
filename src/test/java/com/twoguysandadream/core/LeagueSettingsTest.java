package com.twoguysandadream.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * How long auctions run. The league settings are stored in seconds.
 */
@DisplayName("A league's auction timing")
public class LeagueSettingsTest {

    private static final long AUCTION_LENGTH_SECONDS = 120;
    private static final long BID_EXTENSION_SECONDS = 60;
    private static final long BID_BUFFER_SECONDS = 30;

    private final LeagueSettings settings = new LeagueSettings(10, BigDecimal.TEN, AUCTION_LENGTH_SECONDS,
        BID_EXTENSION_SECONDS, BID_BUFFER_SECONDS);

    @Test
    @DisplayName("runs a new auction for the auction length")
    void newAuction() {

        assertAboutNow(AUCTION_LENGTH_SECONDS, settings.getExpirationTime());
    }

    @Test
    @DisplayName("doesn't change an auction with more time left than the bid buffer")
    void outsideBuffer() {

        long expiration = secondsFromNow(BID_BUFFER_SECONDS + 1);

        assertEquals(expiration, settings.getExpirationTime(expiration));
    }

    @Test
    @DisplayName("resets an auction with less time left than the bid buffer to the bid extension")
    void insideBuffer() {

        assertAboutNow(BID_EXTENSION_SECONDS, settings.getExpirationTime(secondsFromNow(BID_BUFFER_SECONDS - 1)));
    }

    private static long secondsFromNow(long seconds) {

        return System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(seconds);
    }

    private static void assertAboutNow(long secondsFromNow, long actualMillis) {

        long expected = secondsFromNow(secondsFromNow);
        assertTrue(Math.abs(expected - actualMillis) < 1000,
            "Expected about " + secondsFromNow + "s from now, but was " + (actualMillis - expected) + "ms off.");
    }
}
