package com.twoguysandadream.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AuctionUserTest {

    /**
     * The user is returned from the API, so it must not expose any password (hash).
     */
    @Test
    public void testSerialize_noPassword() throws Exception {

        JsonNode json = new ObjectMapper().valueToTree(new AuctionUser(1, "user@example.com"));

        assertFalse("Password should not be serialized.", json.has("password"));
        assertEquals("Unexpected id.", 1, json.get("id").asLong());
        assertEquals("Unexpected username.", "user@example.com", json.get("username").asText());
    }
}
