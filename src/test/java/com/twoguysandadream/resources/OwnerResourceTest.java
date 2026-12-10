package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.core.LeagueSummary;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
public class OwnerResourceTest {

    private static final long USER_ID = 4;

    @Mock private AuctionUserRepository userRepository;
    @Mock private TeamRepository teamRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new OwnerResource(userRepository, teamRepository));
        when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    @Test
    public void testGetOwner() throws Exception {

        when(userRepository.findOwner(USER_ID)).thenReturn(Optional.of("Owner Name"));
        when(userRepository.isAdmin(USER_ID)).thenReturn(true);

        mockMvc.perform(get("/api/owner/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Owner Name"))
            .andExpect(jsonPath("$.admin").value(true));
    }

    @Test
    public void testGetOwner_notFound() throws Exception {

        when(userRepository.findOwner(USER_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/owner/me")).andExpect(status().isNotFound());
    }

    @Test
    public void testGetLeagues() throws Exception {

        when(teamRepository.findLeaguesByOwner(USER_ID)).thenReturn(List.of(
                new LeagueSummary(3, "League Three"),
                new LeagueSummary(2, "League Two")));

        mockMvc.perform(get("/api/owner/me/leagues"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(3))
            .andExpect(jsonPath("$[0].name").value("League Three"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].name").value("League Two"));
    }
}
