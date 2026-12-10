package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

/**
 * @param teamId The leading team, or null if the player was put up for auction by the commissioner and has no bids.
 * @param team The name of the leading team, or null if there is no leading team.
 */
public record Bid(Long teamId, String team, Player player, BigDecimal amount, long expirationTime) {

    /**
     * Whether the auction has ended, regardless of whether the draft is paused. Not named isExpired, so that it isn't
     * serialized.
     */
    public boolean hasExpired() {

        return expirationTime < System.currentTimeMillis();
    }

    public long getSecondsRemaining() {

        long millisRemaining = expirationTime - System.currentTimeMillis();
        return TimeUnit.MILLISECONDS.toSeconds(millisRemaining);
    }
}
