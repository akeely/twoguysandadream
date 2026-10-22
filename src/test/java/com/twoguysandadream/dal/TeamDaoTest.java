package com.twoguysandadream.dal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class TeamDaoTest extends DaoTestSupport {

    @Autowired
    private TeamDao teamDao;

    @BeforeEach
    public void setUp() {

        insertLeague(60, 30, 10);
    }

    @Test
    public void testIncrementAdds() {

        insertTeam(TEAM_ID, 1);

        teamDao.incrementAdds(LEAGUE_ID, TEAM_ID);

        assertEquals(2, getAdds(TEAM_ID), "Unexpected adds.");
    }

    @Test
    public void testDecrementAdds() {

        insertTeam(TEAM_ID, 1);

        assertTrue(teamDao.decrementAdds(LEAGUE_ID, TEAM_ID), "Decrement should succeed.");

        assertEquals(0, getAdds(TEAM_ID), "Unexpected adds.");
    }

    @Test
    public void testDecrementAdds_noneRemaining() {

        insertTeam(TEAM_ID, 0);

        assertFalse(teamDao.decrementAdds(LEAGUE_ID, TEAM_ID), "Decrement should fail.");

        assertEquals(0, getAdds(TEAM_ID), "Adds should not go negative.");
    }

    private int getAdds(long teamId) {

        return teamDao.findOne(LEAGUE_ID, teamId).orElseThrow(AssertionError::new).adds();
    }
}
