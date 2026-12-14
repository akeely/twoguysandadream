package com.twoguysandadream.core;

/**
 * A contract type with its page letter, e.g. type A allows one contract of one to three years.
 */
public record KeeperContractType(String type, int minYears, int maxYears, int contracts) {
}
