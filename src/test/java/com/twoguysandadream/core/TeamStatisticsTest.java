package com.twoguysandadream.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The budget and roster figures shown for each team, which also limit how much a team can bid.
 */
@DisplayName("A team's statistics")
public class TeamStatisticsTest {

    private static final int ROSTER_SIZE = 10;
    private static final BigDecimal BUDGET = new BigDecimal("100");

    private final LeagueSettings settings = new LeagueSettings(ROSTER_SIZE, BUDGET, 60, 30, 10);

    @Test
    @DisplayName("start with the whole budget and an empty roster")
    void emptyRoster() {

        TeamStatistics statistics = TeamStatistics.forTeam(team(Collections.emptyList(), BigDecimal.ZERO), settings);

        assertDecimal("100", statistics.availableBudget());
        assertEquals(ROSTER_SIZE, statistics.openRosterSpots());
        // Keep $0.50 for each of the other 9 spots.
        assertDecimal("95.5", statistics.maxBid());
    }

    @Test
    @DisplayName("subtract what the team has spent on its roster")
    void subtractSpending() {

        TeamStatistics statistics = TeamStatistics.forTeam(team(roster("10", "2.5"), BigDecimal.ZERO), settings);

        assertDecimal("87.5", statistics.availableBudget());
        assertEquals(ROSTER_SIZE - 2, statistics.openRosterSpots());
        // Keep $0.50 for each of the other 7 spots.
        assertDecimal("84", statistics.maxBid());
    }

    @Test
    @DisplayName("include the team's budget adjustment, which can be positive or negative")
    void includeBudgetAdjustment() {

        assertDecimal("105", TeamStatistics.forTeam(team(Collections.emptyList(), new BigDecimal("5")), settings)
            .availableBudget());
        assertDecimal("95", TeamStatistics.forTeam(team(Collections.emptyList(), new BigDecimal("-5")), settings)
            .availableBudget());
    }

    @Test
    @DisplayName("allow bidding the whole remaining budget on the last open spot")
    void lastOpenSpot() {

        TeamStatistics statistics = TeamStatistics.forTeam(
            team(roster(IntStream.range(0, ROSTER_SIZE - 1).mapToObj(i -> "1").toArray(String[]::new)),
                BigDecimal.ZERO),
            settings);

        assertEquals(1, statistics.openRosterSpots());
        assertDecimal("91", statistics.maxBid());
    }

    @Test
    @DisplayName("don't allow any bid once the roster is full")
    void fullRoster() {

        TeamStatistics statistics = TeamStatistics.forTeam(
            team(roster(IntStream.range(0, ROSTER_SIZE).mapToObj(i -> "1").toArray(String[]::new)), BigDecimal.ZERO),
            settings);

        assertEquals(0, statistics.openRosterSpots());
        assertDecimal("0", statistics.maxBid());
    }

    @Test
    @DisplayName("keep the team's adds")
    void keepAdds() {

        Team team = new Team(1, "team", Collections.emptyList(), BigDecimal.ZERO, 4, false);

        assertEquals(4, TeamStatistics.forTeam(team, settings).adds());
    }

    private static Team team(List<RosteredPlayer> roster, BigDecimal budgetAdjustment) {

        return new Team(1, "team", roster, budgetAdjustment, 0, false);
    }

    private static List<RosteredPlayer> roster(String... prices) {

        return IntStream.range(0, prices.length)
            .mapToObj(i -> new RosteredPlayer(new Player(i, "player" + i, Collections.emptyList(), "BOS", i),
                new BigDecimal(prices[i])))
            .collect(Collectors.toList());
    }

    private static void assertDecimal(String expected, BigDecimal actual) {

        assertEquals(0, new BigDecimal(expected).compareTo(actual), "Expected " + expected + " but was " + actual);
    }
}
