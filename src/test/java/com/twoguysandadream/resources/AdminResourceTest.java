package com.twoguysandadream.resources;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.NewLeague;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("The admin API")
public class AdminResourceTest {

    private static final long USER_ID = 4;
    private static final long OTHER_USER_ID = 5;
    private static final long NEW_LEAGUE_ID = 7;

    private static final String CREATE_LEAGUE = """
            {
              "name": "New League",
              "sport": "football",
              "draftType": "auction",
              "salaryCap": 200,
              "auctionLength": 20,
              "bidTimeExtension": 5,
              "bidTimeBuffer": 2,
              "rosterSize": 8,
              "ownerId": 4,
              "teams": [
                { "userId": 4, "name": "My Team" },
                { "userId": 5 }
              ]
            }
            """;

    @Mock private AuctionUserRepository userRepository;
    @Mock private LeagueRepository leagueRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new AdminResource(userRepository, leagueRepository));
        lenient().when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "admin@example.com"));
    }

    @Test
    @DisplayName("lists users for an administrator")
    void listsUsers() throws Exception {

        givenAdmin(true);
        when(userRepository.findAll()).thenReturn(List.of(
                new AuctionUser(USER_ID, "admin@example.com", "Admin", true),
                new AuctionUser(OTHER_USER_ID, "other@example.com", "Other", false)));

        mockMvc.perform(get("/api/admin/user"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].username").value(contains("admin@example.com", "other@example.com")))
            .andExpect(jsonPath("$[0].name").value("Admin"))
            .andExpect(jsonPath("$[0].admin").value(true))
            .andExpect(jsonPath("$[1].admin").value(false));
    }

    @Test
    @DisplayName("is forbidden for users who are not administrators")
    void forbiddenForNonAdmins() throws Exception {

        givenAdmin(false);

        mockMvc.perform(get("/api/admin/user")).andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/league")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_LEAGUE))
            .andExpect(status().isForbidden());

        verify(userRepository, never()).findAll();
        verify(leagueRepository, never()).create(any());
    }

    @Test
    @DisplayName("creates a league with teams for the selected users")
    void createsLeague() throws Exception {

        givenAdmin(true);
        givenUsers();
        when(leagueRepository.existsByName("New League")).thenReturn(false);
        when(leagueRepository.create(any())).thenReturn(NEW_LEAGUE_ID);

        mockMvc.perform(post("/api/admin/league")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_LEAGUE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(NEW_LEAGUE_ID))
            .andExpect(jsonPath("$.name").value("New League"));

        ArgumentCaptor<NewLeague> captor = ArgumentCaptor.forClass(NewLeague.class);
        verify(leagueRepository).create(captor.capture());

        NewLeague league = captor.getValue();
        assertEquals("New League", league.name());
        assertEquals("football", league.sport());
        assertEquals(League.DraftType.AUCTION, league.draftType());
        assertEquals(new BigDecimal("200"), league.salaryCap());
        assertEquals(20, league.auctionLength());
        assertEquals(5, league.bidTimeExtension());
        assertEquals(2, league.bidTimeBuffer());
        assertEquals(8, league.rosterSize());
        assertEquals(USER_ID, league.ownerId());
        assertEquals(2, league.teams().size());
        assertTrue(league.teams().stream()
                .anyMatch(team -> team.ownerId() == USER_ID && "My Team".equals(team.name())));
        assertTrue(league.teams().stream()
                .anyMatch(team -> team.ownerId() == OTHER_USER_ID && "Other".equals(team.name())),
                "A missing team name should use the owner's name.");
    }

    @Test
    @DisplayName("rejects a league whose name is already in use")
    void duplicateName() throws Exception {

        givenAdmin(true);
        when(leagueRepository.existsByName("New League")).thenReturn(true);

        mockMvc.perform(post("/api/admin/league")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_LEAGUE))
            .andExpect(status().isBadRequest());

        verify(leagueRepository, never()).create(any());
    }

    @Test
    @DisplayName("rejects a commissioner who doesn't have a team")
    void commissionerWithoutTeam() throws Exception {

        givenAdmin(true);
        givenUsers();
        when(leagueRepository.existsByName("New League")).thenReturn(false);

        mockMvc.perform(post("/api/admin/league")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_LEAGUE.replace("\"ownerId\": 4", "\"ownerId\": 6")))
            .andExpect(status().isBadRequest());

        verify(leagueRepository, never()).create(any());
    }

    @Test
    @DisplayName("rejects a league with fewer roster spots than the sport has")
    void rosterTooSmall() throws Exception {

        givenAdmin(true);
        when(leagueRepository.existsByName("New League")).thenReturn(false);

        mockMvc.perform(post("/api/admin/league")
                .contentType(MediaType.APPLICATION_JSON)
                .content(CREATE_LEAGUE.replace("\"rosterSize\": 8", "\"rosterSize\": 2")))
            .andExpect(status().isBadRequest());

        verify(leagueRepository, never()).create(any());
    }

    private void givenAdmin(boolean admin) {

        when(userRepository.isAdmin(USER_ID)).thenReturn(admin);
    }

    private void givenUsers() {

        when(userRepository.findAll()).thenReturn(List.of(
                new AuctionUser(USER_ID, "admin@example.com", "Admin", true),
                new AuctionUser(OTHER_USER_ID, "other@example.com", "Other", false)));
    }
}
