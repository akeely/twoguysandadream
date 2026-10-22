package com.twoguysandadream.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.twoguysandadream.security.AuctionUserRepository;

@ExtendWith(MockitoExtension.class)
public class AuctionControllerTest {

    @Mock private AuctionUserRepository auctionUserRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {

        mockMvc = MockMvcBuilders.standaloneSetup(new AuctionController(auctionUserRepository)).build();
    }

    /**
     * Debug endpoint that exposed the raw authentication principal.
     */
    @Test
    public void testMe_removed() throws Exception {

        mockMvc.perform(get("/me")).andExpect(status().isNotFound());
    }

    /**
     * Debug endpoint that exposed the authentication principal's class.
     */
    @Test
    public void testPrincipalClass_removed() throws Exception {

        mockMvc.perform(get("/principalclass")).andExpect(status().isNotFound());
    }

    /**
     * Leftover from OpenID login, which allowed creating a user with an arbitrary email address.
     */
    @Test
    public void testRegistration_removed() throws Exception {

        mockMvc.perform(post("/registration").param("openIdToken", "someone@example.com"))
            .andExpect(status().isNotFound());
    }
}
