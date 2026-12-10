package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;

import org.junit.jupiter.api.BeforeEach;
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

    @Test
    @DisplayName("are read with their display name and administrator flag")
    void details() {

        long id = insertUser("Owner Name", EMAIL);
        jdbcTemplate.update("UPDATE passwd SET is_admin = TRUE WHERE id = ?", id);

        AuctionUser user = auctionUserDao.findByEmail(EMAIL).orElseThrow();

        assertEquals(id, user.id());
        assertEquals(EMAIL, user.username());
        assertEquals("Owner Name", user.name());
        assertTrue(user.admin());
    }

    @Test
    @DisplayName("are not administrators unless the flag is set")
    void adminFlag() {

        long id = insertUser("Owner Name", EMAIL);

        assertFalse(auctionUserDao.isAdmin(id), "New users should not be administrators.");
        assertFalse(auctionUserDao.isAdmin(id + 1), "A missing user should not be an administrator.");

        jdbcTemplate.update("UPDATE passwd SET is_admin = TRUE WHERE id = ?", id);

        assertTrue(auctionUserDao.isAdmin(id));
        assertTrue(auctionUserDao.findByEmail(EMAIL).orElseThrow().admin());
    }

    @Test
    @DisplayName("are listed for the administrator")
    void findAll() {

        long id = insertUser("Owner Name", EMAIL);
        long otherId = insertUser("Other Owner", "other@example.com");

        List<AuctionUser> users = auctionUserDao.findAll();

        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(user -> user.id() == id && "Owner Name".equals(user.name())));
        assertTrue(users.stream().anyMatch(user -> user.id() == otherId && "Other Owner".equals(user.name())));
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
