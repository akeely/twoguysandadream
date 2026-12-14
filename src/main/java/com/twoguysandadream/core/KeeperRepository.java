package com.twoguysandadream.core;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Storage for keeper settings, contracts, and tags.
 */
public interface KeeperRepository {

    /**
     * Whether the league's draft is closed and it has a finalized roster. Keeper selection is only available then.
     */
    boolean isFinalized(long leagueId);

    Optional<KeeperSettings> findSettings(long leagueId);

    /**
     * Replace the league's keeper configuration.
     */
    void saveSettings(long leagueId, KeeperSettings settings);

    /**
     * Create the default keeper configuration for a league that does not have one yet.
     */
    void createDefaultSettings(long leagueId);

    List<KeeperContract> findContracts(long leagueId);

    List<KeeperTag> findTags(long leagueId);

    /**
     * The finalized roster for a team.
     */
    List<RosteredPlayer> findFinalRoster(long leagueId, long teamId);

    /**
     * Every team's finalized roster in the league, keyed by team id.
     */
    Map<Long, List<RosteredPlayer>> findFinalRosters(long leagueId);

    /**
     * Replace the team's unlocked contracts. Locked contracts are left untouched.
     */
    void replaceTeamContracts(long leagueId, long teamId, Collection<KeeperContract> contracts);

    /**
     * Remove a player's unlocked contract, e.g. when the player is given a tag instead.
     */
    void deleteUnlockedContract(long leagueId, long playerId);

    /**
     * Replace the team's unlocked tag. A null tag clears it.
     */
    void replaceTeamTag(long leagueId, long teamId, KeeperTag tag);
}
