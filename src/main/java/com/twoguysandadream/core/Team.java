package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * @param roster The players on this team, with the cost of the player.
 * @param commissioner Whether the team's owner is the commissioner of the league.
 */
public record Team(long id, String name, Collection<RosteredPlayer> roster, BigDecimal budgetAdjustment, int adds,
        boolean commissioner) {
}
