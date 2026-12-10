package com.twoguysandadream.core;

import java.util.Locale;
import java.util.Optional;

import com.google.common.collect.ImmutableList;

/**
 * A sport that can be drafted. The base roster size is the number of starting positions; a league can add more roster
 * spots with entries in its {@code positions} table.
 */
public enum Sport {

    BASEBALL(8),
    FOOTBALL(6);

    private final int baseRosterSize;

    Sport(int baseRosterSize) {
        this.baseRosterSize = baseRosterSize;
    }

    public int getBaseRosterSize() {
        return baseRosterSize;
    }

    /**
     * The sport with the given name, ignoring case, if there is one.
     */
    public static Optional<Sport> parse(String name) {

        if (name == null) {
            return Optional.empty();
        }

        String normalized = name.toUpperCase(Locale.ROOT);
        return ImmutableList.copyOf(Sport.values()).stream()
                .filter(sport -> sport.name().equals(normalized))
                .findAny();
    }

    /**
     * The name used by the {@code leagues.sport} column.
     */
    public String getDescription() {
        return name().toLowerCase(Locale.ROOT);
    }
}
