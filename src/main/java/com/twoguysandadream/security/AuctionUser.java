package com.twoguysandadream.security;

/**
 * A registered user of the auction. Authentication is handled by OAuth, so there is no password.
 */
public class AuctionUser {

    private final long id;
    private final String username;

    public AuctionUser(long id, String username) {
        this.id = id;
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}
