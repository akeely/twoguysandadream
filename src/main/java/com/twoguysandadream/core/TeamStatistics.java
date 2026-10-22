package com.twoguysandadream.core;

import java.math.BigDecimal;

public record TeamStatistics(BigDecimal availableBudget, BigDecimal maxBid, int openRosterSpots, int adds) {

    public static TeamStatistics forTeam(Team team, LeagueSettings settings) {

        int openRosterSpots = settings.getRosterSize() - team.roster().size();
        BigDecimal availableBudget = settings.getBudget()
            .add(team.budgetAdjustment())
            .subtract(team.roster().stream()
                .map(RosteredPlayer::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        BigDecimal maxBid;
        if (openRosterSpots == 0) {
            maxBid = BigDecimal.ZERO;
        } else {
            maxBid = availableBudget
                    .subtract(settings.getMinimumBid().multiply(new BigDecimal(openRosterSpots - 1)));
        }

        return new TeamStatistics(availableBudget, maxBid, openRosterSpots, team.adds());
    }
}
