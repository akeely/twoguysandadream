package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.util.List;

/**
 * The settings and owners for a league that is about to be created.
 *
 * @param name The league's name.
 * @param sport The sport, in the form used by the {@code leagues.sport} column.
 * @param draftType The type of draft.
 * @param salaryCap The total amount each team can spend.
 * @param auctionLength The amount of time before a new auction expires, in seconds.
 * @param bidTimeExtension The amount of time to extend an auction to when a new bid is made, in seconds.
 * @param bidTimeBuffer The time window when the remaining auction time should be modified, in seconds.
 * @param rosterSize The number of players on a team.
 * @param ownerId The user who is the commissioner of the league.
 * @param teams The users who have a team in the league, with the name of each team.
 */
public record NewLeague(String name, String sport, League.DraftType draftType, BigDecimal salaryCap,
        long auctionLength, long bidTimeExtension, long bidTimeBuffer, int rosterSize, long ownerId,
        List<NewTeam> teams) {

    /**
     * A team to create for a user.
     *
     * @param ownerId The user who owns the team.
     * @param name The team's name.
     */
    public record NewTeam(long ownerId, String name) {
    }
}
