package com.twoguysandadream.core;

import java.util.Optional;

import com.twoguysandadream.resources.MissingResourceException;

/**
 * Created by andrewk on 3/12/15.
 */
public interface LeagueRepository {

    Optional<League> findOne(long id);
    Optional<League> findOneByName(String name);

    /**
     * Whether a league with the given name exists.
     *
     * @param name The league name.
     * @return true if the name is already in use.
     */
    boolean existsByName(String name);

    /**
     * Create a league, its teams, and any extra roster spots.
     *
     * @param league The league to create.
     * @return The identifier of the new league.
     */
    long create(NewLeague league);

    void updateDraftStatus(long id, League.DraftStatus newStatus) throws MissingResourceException;

    /**
     * Copy the league's completed draft roster into its final roster. Closing the draft does this automatically.
     *
     * @param id The league to finalize.
     */
    void finalizeRoster(long id) throws MissingResourceException;

    /**
     * Change how long auctions run and when bids extend them.
     *
     * @param id The league to update.
     * @param auctionLength The amount of time before a new auction expires, in seconds.
     * @param bidTimeExtension The amount of time an auction is extended to when a new bid is made, in seconds.
     * @param bidTimeBuffer The time window when the remaining auction time should be modified, in seconds.
     */
    void updateSettings(long id, long auctionLength, long bidTimeExtension, long bidTimeBuffer)
            throws MissingResourceException;
}
