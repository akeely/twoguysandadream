package com.twoguysandadream.core;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Created by andrewk on 2/27/16.
 */
public interface BidRepository {

    /**
     * Find all open bids for all leagues.
     *
     * @return All open bids, keyed on leagueId.
     */
    Map<Long, Collection<Bid>> findAll();
    List<Bid> findAll(long leagueId);
    void save(long leagueId, Bid bid);
    void create(long leagueId, Bid bid);

    /**
     * Replace an open bid, but only if the stored bid still matches the existing bid (same leading team and amount).
     *
     * @return true if the bid was replaced, false if the stored bid has changed or been removed.
     */
    boolean replace(long leagueId, Bid existing, Bid replacement);

    /**
     * Remove an open bid, but only if the stored bid still matches it (same leading team and amount).
     *
     * @return true if the bid was removed, false if the stored bid has changed or already been removed.
     */
    boolean remove(long leagueId, Bid bid);
}
