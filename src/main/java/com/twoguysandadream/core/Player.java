package com.twoguysandadream.core;

import java.util.Collection;

public record Player(long id, String name, Collection<Position> positions, String realTeam, int rank) {
}
