package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.OptionalLong;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import com.twoguysandadream.security.AuctionUser;

@DisplayName("Users")
public class AuctionUserDaoTest extends DaoTestSupport {

    private static final String EMAIL = "owner@example.com";

    @Autowired
    private AuctionUserDao auctionUserDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, 30, 10);
    }

    @Test
    @DisplayName("are recognized by the email address they log in with")
    void recognizedByEmail() {

        long id = insertUser("Owner Name", EMAIL);

        AuctionUser user = auctionUserDao.findOrCreate(oauthUser(EMAIL));

        assertEquals(id, user.id());
        assertEquals(EMAIL, user.username());
        assertEquals(1, userCount(), "No new user should be created.");
    }

    @Test
    @DisplayName("are registered the first time they log in, and recognized after that")
    void registeredOnFirstLogin() {

        AuctionUser first = auctionUserDao.findOrCreate(oauthUser(EMAIL));
        AuctionUser second = auctionUserDao.findOrCreate(oauthUser(EMAIL));

        assertEquals(first.id(), second.id(), "The same user should be found again.");
        assertEquals(1, userCount());
    }

    @Test
    @Disabled("Known bug: passwd.email is varchar(30), so registering an email address longer than 30 characters "
        + "fails (strict SQL mode) or truncates it so the user is never found again (non-strict).")
    @DisplayName("can register with a long email address")
    void longEmail() {

        String email = "first.middle.lastname.1984@example.com";

        AuctionUser user = auctionUserDao.findOrCreate(oauthUser(email));

        assertEquals(user.id(), auctionUserDao.findOrCreate(oauthUser(email)).id());
    }

    @Test
    @DisplayName("have a team in the leagues they play in, and none in other leagues")
    void teams() {

        long id = insertUser("Owner Name", EMAIL);
        insertTeam(LEAGUE_ID, TEAM_ID, id, 1);
        insertLeague(OTHER_LEAGUE_ID, 60, 30, 10);

        assertEquals(OptionalLong.of(TEAM_ID), auctionUserDao.findTeamId(id, LEAGUE_ID));
        assertTrue(auctionUserDao.findTeamId(id, OTHER_LEAGUE_ID).isEmpty());
    }

    @Test
    @DisplayName("have a display name")
    void name() {

        long id = insertUser("Owner Name", EMAIL);

        assertEquals("Owner Name", auctionUserDao.findOwner(id).orElse(null));
        assertTrue(auctionUserDao.findOwner(id + 1).isEmpty());
    }

    private long insertUser(String name, String email) {

        jdbcTemplate.update("INSERT INTO passwd (name, email) VALUES (?, ?)", name, email);
        return jdbcTemplate.queryForObject("SELECT id FROM passwd WHERE email = ?", Long.class, email);
    }

    private int userCount() {

        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM passwd", Integer.class);
    }

    private static OAuth2User oauthUser(String email) {

        return new DefaultOAuth2User(AuthorityUtils.createAuthorityList("OAUTH2_USER"),
            Map.of("sub", "12345", "email", email), "sub");
    }
}
