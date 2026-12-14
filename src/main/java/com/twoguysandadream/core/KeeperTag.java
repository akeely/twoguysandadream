package com.twoguysandadream.core;

import java.math.BigDecimal;

/**
 * A franchise or transition tag.
 *
 * @param type F for franchise, T for transition.
 * @param active Whether the tag applies to the current keeper season.
 */
public record KeeperTag(long playerId, long teamId, String type, BigDecimal cost, boolean locked, boolean active) {
}
