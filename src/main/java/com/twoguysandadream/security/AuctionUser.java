package com.twoguysandadream.security;

/**
 * A registered user of the auction. Authentication is handled by OAuth, so there is no password.
 *
 * @param username The email address the user logs in with.
 * @param name The user's display name, or null if it has not been set.
 * @param admin Whether the user can access the admin tools.
 */
public record AuctionUser(long id, String username, String name, boolean admin) {

    public AuctionUser(long id, String username) {
        this(id, username, null, false);
    }
}
