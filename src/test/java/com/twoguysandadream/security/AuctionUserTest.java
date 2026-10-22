package com.twoguysandadream.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

public class AuctionUserTest {

    /**
     * The user is returned from the API, so it must not expose any password (hash).
     */
    @Test
    public void testSerialize_noPassword() throws Exception {

        JsonNode json = new ObjectMapper().valueToTree(new AuctionUser(1, "user@example.com"));

        assertFalse(json.has("password"), "Password should not be serialized.");
        assertEquals(1, json.get("id").asLong(), "Unexpected id.");
        assertEquals("user@example.com", json.get("username").asText(), "Unexpected username.");
    }
}
