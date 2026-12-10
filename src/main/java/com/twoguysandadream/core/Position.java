package com.twoguysandadream.core;

public record Position(String name) {

    @Override
    public String toString() {
        return name;
    }
}
