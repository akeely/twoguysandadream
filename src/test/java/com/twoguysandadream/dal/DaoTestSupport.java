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
        "players_won");

    @BeforeEach
    public void resetData() {

        jdbcTemplate = new JdbcTemplate(dataSource);
        TABLES.forEach(table -> jdbcTemplate.execute("TRUNCATE TABLE " + table));
    }

    protected void insertLeague(long auctionLength, long bidTimeExtension, long bidTimeBuffer) {

        jdbcTemplate.update("INSERT INTO leagues (id, name, ownerid, salary_cap, auction_length, bid_time_ext, "
                + "bid_time_buff) VALUES (?, 'league', ?, '100', ?, ?, ?)",
            LEAGUE_ID, OWNER_ID, auctionLength, bidTimeExtension, bidTimeBuffer);
    }

    protected void insertTeam(long teamId, int adds) {

        jdbcTemplate.update("INSERT INTO teams (id, ownerid, leagueid, name, num_adds) VALUES (?, ?, ?, ?, ?)",
            teamId, teamId, LEAGUE_ID, "team" + teamId, adds);
    }

    protected void insertPlayer(long playerId) {

        jdbcTemplate.update("INSERT INTO players (playerid, name, position, team, active, yahooid) "
                + "VALUES (?, 'player', 'C', 'BOS', 1, 0)",
            playerId);
    }

    protected void insertAuction(long playerId, Long teamId, String price, long expirationTime) {

        jdbcTemplate.update("INSERT INTO auction_players (playerid, price, time, teamid, leagueid) "
                + "VALUES (?, ?, ?, ?, ?)",
            playerId, price, String.valueOf(expirationTime), teamId, LEAGUE_ID);
    }

    protected Player player(long playerId) {

        return new Player(playerId, "player", Collections.emptyList(), "BOS", 0);
    }
}
