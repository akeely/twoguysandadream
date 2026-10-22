package com.twoguysandadream.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import com.google.common.collect.ImmutableSet;

/**
 * The domain objects are serialized directly by the REST API, so their JSON field names are a contract with the UI.
 */
public class JsonContractTest {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final Player player = new Player(1, "Player", Collections.singletonList(new Position("C")), "BOS", 7);
    private final RosteredPlayer rosteredPlayer = new RosteredPlayer(player, new BigDecimal("2.5"));
    private final Team team = new Team(3, "Team", Collections.singletonList(rosteredPlayer), BigDecimal.ONE, 2, true);

    @Test
    public void testPlayer() {

        JsonNode json = MAPPER.valueToTree(player);

        assertFields(json, "id", "name", "positions", "realTeam", "rank");
        assertEquals(1, json.get("id").asLong());
        assertEquals("Player", json.get("name").asString());
        assertEquals("C", json.get("positions").get(0).get("name").asString());
        assertEquals("BOS", json.get("realTeam").asString());
        assertEquals(7, json.get("rank").asInt());
    }

    @Test
    public void testPosition() {

        JsonNode json = MAPPER.valueToTree(new Position("C"));

        assertFields(json, "name");
        assertEquals("C", json.get("name").asString());
    }

    @Test
    public void testRosteredPlayer() {

        JsonNode json = MAPPER.valueToTree(rosteredPlayer);

        assertFields(json, "player", "cost");
        assertEquals(1, json.get("player").get("id").asLong());
        assertDecimal(new BigDecimal("2.5"), json.get("cost"));
    }

    @Test
    public void testTeam() {

        JsonNode json = MAPPER.valueToTree(team);

        assertFields(json, "id", "name", "roster", "budgetAdjustment", "adds", "commissioner");
        assertEquals(3, json.get("id").asLong());
        assertEquals("Team", json.get("name").asString());
        assertEquals(1, json.get("roster").get(0).get("player").get("id").asLong());
        assertDecimal(BigDecimal.ONE, json.get("budgetAdjustment"));
        assertEquals(2, json.get("adds").asInt());
        assertTrue(json.get("commissioner").asBoolean());
    }

    @Test
    public void testTeamStatistics() {

        TeamStatistics statistics = new League(4, "League", new LeagueSettings(10, BigDecimal.TEN, 60, 30, 10),
            Collections.emptyList(), Collections.singletonList(team), League.DraftStatus.OPEN,
            League.DraftType.AUCTION).getTeamStatistics().get(team.id());

        JsonNode json = MAPPER.valueToTree(statistics);

        assertFields(json, "availableBudget", "maxBid", "openRosterSpots", "adds");
        // Budget of 10, plus adjustment of 1, minus 2.5 spent.
        assertDecimal(new BigDecimal("8.5"), json.get("availableBudget"));
        // Less the minimum bid for 8 of the remaining 9 spots.
        assertDecimal(new BigDecimal("4.5"), json.get("maxBid"));
        assertEquals(9, json.get("openRosterSpots").asInt());
        assertEquals(2, json.get("adds").asInt());
    }

    @Test
    public void testBid() {

        long expirationTime = System.currentTimeMillis() + 60_000;
        JsonNode json = MAPPER.valueToTree(new Bid(3L, "Team", player, BigDecimal.TEN, expirationTime));

        assertFields(json, "amount", "expirationTime", "player", "teamId", "team", "secondsRemaining");
        assertDecimal(BigDecimal.TEN, json.get("amount"));
        assertEquals(expirationTime, json.get("expirationTime").asLong());
        assertEquals(1, json.get("player").get("id").asLong());
        assertEquals(3, json.get("teamId").asLong());
        assertEquals("Team", json.get("team").asString());
        long secondsRemaining = json.get("secondsRemaining").asLong();
        assertTrue(secondsRemaining >= 58 && secondsRemaining <= 60, "Unexpected seconds remaining " + secondsRemaining);
    }

    @Test
    public void testLeague() {

        Bid bid = new Bid(3L, "Team", player, BigDecimal.TEN, System.currentTimeMillis() + 60_000);
        League league = new League(4, "League", new LeagueSettings(10, new BigDecimal("100"), 60, 30, 10),
            Collections.singletonList(bid), Collections.singletonList(team), League.DraftStatus.PAUSED,
            League.DraftType.AUCTION);

        JsonNode json = MAPPER.valueToTree(league);

        assertFields(json, "id", "name", "settings", "auctionBoard", "teams", "teamStatistics", "paused",
            "draftStatus", "draftStatusDescription", "draftType", "draftTypeDescription");
        assertEquals(4, json.get("id").asLong());
        assertEquals("League", json.get("name").asString());
        assertEquals(1, json.get("auctionBoard").get(0).get("player").get("id").asLong());
        assertEquals(3, json.get("teams").get(0).get("id").asLong());
        assertTrue(json.get("teamStatistics").has("3"), "Statistics should be keyed by team id.");
        assertTrue(json.get("paused").asBoolean());
        assertEquals("PAUSED", json.get("draftStatus").asString());
        assertEquals("paused", json.get("draftStatusDescription").asString());
        assertEquals("AUCTION", json.get("draftType").asString());
        assertEquals("auction", json.get("draftTypeDescription").asString());

        JsonNode settings = json.get("settings");
        assertFields(settings, "rosterSize", "budget", "minimumBid", "expirationTime");
        assertEquals(10, settings.get("rosterSize").asInt());
        assertDecimal(new BigDecimal("100"), settings.get("budget"));
        assertDecimal(new BigDecimal("0.5"), settings.get("minimumBid"));
    }

    @Test
    public void testBid_noTeam() {

        JsonNode json = MAPPER.valueToTree(new Bid(null, null, player, BigDecimal.ZERO, 0));

        assertTrue(json.get("teamId").isNull());
        assertTrue(json.get("team").isNull());
    }

    private static void assertDecimal(BigDecimal expected, JsonNode actual) {

        assertEquals(0, expected.compareTo(actual.decimalValue()), "Expected " + expected + " but was " + actual);
    }

    private static void assertFields(JsonNode json, String... expected) {

        Set<String> actual = new TreeSet<>(json.propertyNames());
        assertEquals(new TreeSet<>(ImmutableSet.copyOf(expected)), actual, "Unexpected JSON fields.");
    }
}
