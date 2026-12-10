package com.twoguysandadream.app;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * A user's browser, logged in with Google. Like the UI, it loads the page first and sends the page's CSRF token with
 * every change.
 */
final class Browser {

    private final MockMvc mockMvc;
    private final RequestPostProcessor login;
    private final MockHttpSession session;
    private final String csrfHeader;
    private final String csrfToken;

    private Browser(MockMvc mockMvc, RequestPostProcessor login, MockHttpSession session, String csrfHeader,
            String csrfToken) {

        this.mockMvc = mockMvc;
        this.login = login;
        this.session = session;
        this.csrfHeader = csrfHeader;
        this.csrfToken = csrfToken;
    }

    static Browser logIn(MockMvc mockMvc, String email) throws Exception {

        RequestPostProcessor login = oauth2Login().attributes(attributes -> attributes.put("email", email));
        MvcResult page = mockMvc.perform(get("/").with(login)).andExpect(status().isOk()).andReturn();
        String html = page.getResponse().getContentAsString();

        return new Browser(mockMvc, login, (MockHttpSession) page.getRequest().getSession(), meta(html, "_csrf_header"),
            meta(html, "_csrf"));
    }

    ResultActions nominate(long leagueId, long playerId) throws Exception {

        return change(post("/api/league/{leagueId}/bid", leagueId), "{\"playerId\": " + playerId + "}");
    }

    ResultActions nominateAsCommissioner(long leagueId, long playerId) throws Exception {

        return change(post("/api/league/{leagueId}/bid", leagueId).param("commissioner", "true"),
            "{\"playerId\": " + playerId + "}");
    }

    ResultActions bid(long leagueId, long playerId, String amount) throws Exception {

        return change(put("/api/league/{leagueId}/bid/{playerId}", leagueId, playerId), "{\"amount\": " + amount + "}");
    }

    ResultActions changeDraftStatus(long leagueId, String status) throws Exception {

        return change(put("/api/league/{leagueId}/draftstatus", leagueId), "{\"status\": \"" + status + "\"}");
    }

    ResultActions commissioner(long leagueId) throws Exception {

        return view(get("/api/league/{leagueId}/commissioner", leagueId));
    }

    ResultActions changeCommissionerStatus(long leagueId, String status) throws Exception {

        return change(put("/api/league/{leagueId}/commissioner/status", leagueId),
            "{\"status\": \"" + status + "\"}");
    }

    ResultActions changeCommissionerSettings(long leagueId, long auctionLength, long bidTimeExtension,
            long bidTimeBuffer) throws Exception {

        return change(put("/api/league/{leagueId}/commissioner/settings", leagueId),
            "{\"auctionLength\": " + auctionLength + ", \"bidTimeExtension\": " + bidTimeExtension
                + ", \"bidTimeBuffer\": " + bidTimeBuffer + "}");
    }

    ResultActions changeTeamAdds(long leagueId, long teamId, int adds) throws Exception {

        return change(put("/api/league/{leagueId}/commissioner/teams/{teamId}/adds", leagueId, teamId),
            "{\"adds\": " + adds + "}");
    }

    ResultActions adminUsers() throws Exception {

        return view(get("/api/admin/user"));
    }

    ResultActions createLeague(String league) throws Exception {

        return change(post("/api/admin/league"), league);
    }

    ResultActions league(long leagueId) throws Exception {

        return view(get("/api/league/{leagueId}", leagueId));
    }

    ResultActions openBids(long leagueId) throws Exception {

        return view(get("/api/league/{leagueId}/bid", leagueId));
    }

    ResultActions myTeam(long leagueId) throws Exception {

        return view(get("/api/league/{leagueId}/team/me", leagueId));
    }

    ResultActions availablePlayers(long leagueId) throws Exception {

        return view(get("/api/league/{leagueId}/player", leagueId).param("available", "true"));
    }

    /**
     * A change sent without the page's CSRF token, as another site might try to.
     */
    ResultActions bidWithoutCsrfToken(long leagueId, long playerId, String amount) throws Exception {

        return mockMvc.perform(put("/api/league/{leagueId}/bid/{playerId}", leagueId, playerId)
            .with(login)
            .session(session)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"amount\": " + amount + "}"));
    }

    private ResultActions view(MockHttpServletRequestBuilder request) throws Exception {

        return mockMvc.perform(request.with(login).session(session));
    }

    private ResultActions change(MockHttpServletRequestBuilder request, String body) throws Exception {

        return mockMvc.perform(request
            .with(login)
            .session(session)
            .header(csrfHeader, csrfToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content(body));
    }

    private static String meta(String html, String name) {

        Matcher matcher = Pattern.compile("<meta name=\"" + name + "\" content=\"([^\"]+)\"").matcher(html);
        if (!matcher.find()) {
            throw new AssertionError("The page has no " + name + " meta tag:\n" + html);
        }
        return matcher.group(1);
    }
}
