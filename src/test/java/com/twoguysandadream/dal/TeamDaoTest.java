package com.twoguysandadream.dal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class TeamDaoTest extends DaoTestSupport {

    @Autowired
    private TeamDao teamDao;

    @Before
    public void setUp() {

        insertLeague(60, 30, 10);
    }

    @Test
    public void testIncrementAdds() {

        insertTeam(TEAM_ID, 1);

        teamDao.incrementAdds(LEAGUE_ID, TEAM_ID);

        assertEquals("Unexpected adds.", 2, getAdds(TEAM_ID));
    }

    @Test
    public void testDecrementAdds() {

        insertTeam(TEAM_ID, 1);

        assertTrue("Decrement should succeed.", teamDao.decrementAdds(LEAGUE_ID, TEAM_ID));

        assertEquals("Unexpected adds.", 0, getAdds(TEAM_ID));
    }

    @Test
    public void testDecrementAdds_noneRemaining() {

        insertTeam(TEAM_ID, 0);

        assertFalse("Decrement should fail.", teamDao.decrementAdds(LEAGUE_ID, TEAM_ID));

        assertEquals("Adds should not go negative.", 0, getAdds(TEAM_ID));
    }

    private int getAdds(long teamId) {

        return teamDao.findOne(LEAGUE_ID, teamId).orElseThrow(AssertionError::new).getAdds();
    }
}
