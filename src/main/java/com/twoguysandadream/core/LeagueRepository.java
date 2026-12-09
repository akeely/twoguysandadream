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
}
