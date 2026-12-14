package com.twoguysandadream.core;

/**
 * One keeper contract type. A type allows a number of contracts whose length is between the minimum and maximum years.
 */
public record KeeperSlot(int minYears, int maxYears, int contracts) {
}
