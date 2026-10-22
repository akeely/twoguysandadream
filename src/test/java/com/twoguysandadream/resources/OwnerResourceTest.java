package com.twoguysandadream.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

@RunWith(MockitoJUnitRunner.class)
public class OwnerResourceTest {

    private static final long USER_ID = 4;

    @Mock private AuctionUserRepository userRepository;

    private MockMvc mockMvc;

    @Before
    public void setUp() {

        mockMvc = ResourceTestSupport.mockMvc(new OwnerResource(userRepository));
        when(userRepository.findOrCreate(any())).thenReturn(new AuctionUser(USER_ID, "user@example.com"));
    }

    @Test
    public void testGetOwner() throws Exception {

        when(userRepository.findOwner(USER_ID)).thenReturn(Optional.of("Owner Name"));

        mockMvc.perform(get("/api/owner/me"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Owner Name"));
    }

    @Test
    public void testGetOwner_notFound() throws Exception {

        when(userRepository.findOwner(USER_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/owner/me")).andExpect(status().isNotFound());
    }
}
