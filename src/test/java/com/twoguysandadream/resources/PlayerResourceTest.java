package com.twoguysandadream.resources;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.twoguysandadream.core.Player;
import com.twoguysandadream.core.PlayerRepository;
import com.twoguysandadream.core.Position;

@ExtendWith(MockitoExtension.class)
@DisplayName("The players API")
public class PlayerResourceTest {

    private static final long LEAGUE_ID = 1;

    @Mock private PlayerRepository playerRepository;

    @Test
    @DisplayName("lists the players still available in the league")
    void listsAvailablePlayers() throws Exception {

        when(playerRepository.findAllAvailable(LEAGUE_ID)).thenReturn(List.of(
            new Player(7, "First", List.of(new Position("C")), "BOS", 1),
            new Player(8, "Second", Collections.emptyList(), "NYY", 2)));

        ResourceTestSupport.mockMvc(new PlayerResource(playerRepository))
            .perform(get("/api/league/{leagueId}/player", LEAGUE_ID).param("available", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(7))
            .andExpect(jsonPath("$[0].name").value("First"))
            .andExpect(jsonPath("$[0].positions[0].name").value("C"))
            .andExpect(jsonPath("$[0].realTeam").value("BOS"))
            .andExpect(jsonPath("$[1].id").value(8));
    }
}
