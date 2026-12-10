package com.twoguysandadream.core;

import java.util.List;
import java.util.Optional;

/**
 * Created by andrewk on 3/13/16.
 */
public interface TeamRepository {

    List<Team> findAll(long leagueId);

    Optional<Team> findOne(long leagueId, long teamId);

    Optional<Team> findByOwner(long leagueId, long ownerId);

    /**
     * Find leagues that have a team owned by the given user, most recently created first.
     */
    List<LeagueSummary> findLeaguesByOwner(long ownerId);

    void update(long leagueId, Team team);

    void incrementAdds(long leagueId, long teamId);

    /**
     * Use one of the team's adds.
     *
     * @return true if an add was used, false if the team has no adds remaining.
     */
    boolean decrementAdds(long leagueId, long teamId);

    /**
     * Set the number of adds a team has.
     *
     * @return true if the team exists in the league and was updated.
     */
    boolean updateAdds(long leagueId, long teamId, int adds);
}
