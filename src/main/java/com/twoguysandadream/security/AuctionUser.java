package com.twoguysandadream.security;

/**
 * A registered user of the auction. Authentication is handled by OAuth, so there is no password.
 */
public record AuctionUser(long id, String username) {
}
