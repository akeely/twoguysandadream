package com.twoguysandadream.core;

/**
 * A league the current user belongs to.
 *
 * @param id The league identifier.
 * @param name The league name.
 */
public record LeagueSummary(long id, String name) {
}
