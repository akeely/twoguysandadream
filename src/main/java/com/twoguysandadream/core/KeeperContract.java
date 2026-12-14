package com.twoguysandadream.core;

import java.math.BigDecimal;

/**
 * A player's keeper contract.
 *
 * @param type The contract type letter.
 * @param totalYears The length of the contract when it was signed.
 * @param yearsLeft The number of keeper years left. A value of -1 marks an expired contract.
 * @param currentCost The player's cost for the current keeper year.
 * @param broken Whether the contract was broken, in which case the penalty applies to the next draft budget.
 * @param penalty The dead money owed after breaking the contract, or null.
 */
public record KeeperContract(long playerId, long teamId, String type, int totalYears, int yearsLeft,
        BigDecimal currentCost, boolean broken, BigDecimal penalty, boolean locked) {
}
