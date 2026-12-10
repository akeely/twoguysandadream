package com.twoguysandadream.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("A league")
public class LeagueTest {

    @ParameterizedTest(name = "\"{0}\" is {1}")
    @CsvSource({"open, OPEN", "paused, PAUSED", "closed, CLOSED", "Paused, PAUSED"})
    @DisplayName("reads its draft status from the stored description, ignoring case")
    void draftStatusFromDescription(String description, League.DraftStatus expected) {

        assertEquals(expected, League.DraftStatus.fromDescription(description));
    }

    @Test
    @DisplayName("doesn't recognize a draft status that doesn't exist")
    void unknownDraftStatus() {

        assertTrue(League.DraftStatus.parse("pause").isEmpty());
        assertTrue(League.DraftStatus.parse(null).isEmpty());
    }

    @ParameterizedTest(name = "\"{0}\" is {1}")
    @CsvSource({"auction, AUCTION", "rfa, RFA", "RFA, RFA"})
    @DisplayName("reads its draft type from the stored description, ignoring case")
    void draftTypeFromDescription(String description, League.DraftType expected) {

        assertEquals(expected, League.DraftType.fromDescription(description));
    }

    @Test
    @DisplayName("is paused only while its draft status is paused")
    void paused() {

        assertTrue(league(League.DraftStatus.PAUSED).isPaused());
        assertFalse(league(League.DraftStatus.OPEN).isPaused());
        assertFalse(league(League.DraftStatus.CLOSED).isPaused());
    }

    private static League league(League.DraftStatus status) {

        return new League(1, "league", new LeagueSettings(10, BigDecimal.TEN, 60, 30, 10), Collections.emptyList(),
            Collections.emptyList(), status, League.DraftType.AUCTION);
    }
}
