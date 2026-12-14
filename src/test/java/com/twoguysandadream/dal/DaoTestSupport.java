package com.twoguysandadream.dal;

import java.util.Collections;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.twoguysandadream.core.Player;

@SpringJUnitConfig(DaoTestConfiguration.class)
public abstract class DaoTestSupport {

    protected static final long LEAGUE_ID = 1;
    protected static final long OTHER_LEAGUE_ID = 2;
    protected static final long OWNER_ID = 10;
    protected static final long TEAM_ID = 100;
    protected static final long OTHER_TEAM_ID = 101;
    protected static final long PLAYER_ID = 1000;

    @Autowired
    private DataSource dataSource;

    protected JdbcTemplate jdbcTemplate;

    /**
     * The tables used by the DAOs, emptied before each test.
     */
    private static final List<String> TABLES = List.of("leagues", "positions", "teams", "players", "auction_players",
        "players_won", "final_rosters", "keeper_settings", "keeper_slot_settings", "keeper_fa_prices",
        "keeper_contracts", "keeper_tags", "passwd");

    @BeforeEach
    public void resetData() {

        jdbcTemplate = new JdbcTemplate(dataSource);
        TABLES.forEach(table -> jdbcTemplate.execute("TRUNCATE TABLE " + table));
    }

    protected void insertLeague(long auctionLength, long bidTimeExtension, long bidTimeBuffer) {

        insertLeague(LEAGUE_ID, auctionLength, bidTimeExtension, bidTimeBuffer);
    }

    protected void insertLeague(long leagueId, long auctionLength, long bidTimeExtension, long bidTimeBuffer) {

        jdbcTemplate.update("INSERT INTO leagues (id, name, ownerid, salary_cap, auction_length, bid_time_ext, "
                + "bid_time_buff) VALUES (?, ?, ?, '100', ?, ?, ?)",
            leagueId, "league" + leagueId, OWNER_ID, auctionLength, bidTimeExtension, bidTimeBuffer);
    }

    /**
     * Add a team owned by a user with the same id as the team.
     */
    protected void insertTeam(long teamId, int adds) {

        insertTeam(LEAGUE_ID, teamId, teamId, adds);
    }

    protected void insertTeam(long leagueId, long teamId, long ownerId, int adds) {

        jdbcTemplate.update("INSERT INTO teams (id, ownerid, leagueid, name, num_adds) VALUES (?, ?, ?, ?, ?)",
            teamId, ownerId, leagueId, "team" + teamId, adds);
    }

    protected void insertPlayer(long playerId) {

        insertPlayer(playerId, "baseball", 0, true);
    }

    protected void insertPlayer(long playerId, String sport, int rank, boolean active) {

        jdbcTemplate.update("INSERT INTO players (playerid, name, sport, position, team, `rank`, active, yahooid) "
                + "VALUES (?, ?, ?, 'C', 'BOS', ?, ?, 0)",
            playerId, "player" + playerId, sport, rank, active ? 1 : 0);
    }

    protected void insertAuction(long playerId, Long teamId, String price, long expirationTime) {

        insertAuction(LEAGUE_ID, playerId, teamId, price, expirationTime);
    }

    protected void insertAuction(long leagueId, long playerId, Long teamId, String price, long expirationTime) {

        jdbcTemplate.update("INSERT INTO auction_players (playerid, price, time, teamid, leagueid) "
                + "VALUES (?, ?, ?, ?, ?)",
            playerId, price, String.valueOf(expirationTime), teamId, leagueId);
    }

    protected void insertRosteredPlayer(long leagueId, long teamId, long playerId, String price) {

        jdbcTemplate.update("INSERT INTO players_won (leagueid, teamid, playerid, price, time) VALUES (?, ?, ?, ?, '0')",
            leagueId, teamId, playerId, price);
    }

    protected void insertFinalRoster(long leagueId, long teamId, long playerId, String price) {

        jdbcTemplate.update("INSERT INTO final_rosters (leagueid, teamid, playerid, price, time) "
                + "VALUES (?, ?, ?, ?, '0')", leagueId, teamId, playerId, price);
    }

    protected Player player(long playerId) {

        return new Player(playerId, "player", Collections.emptyList(), "BOS", 0);
    }
}
