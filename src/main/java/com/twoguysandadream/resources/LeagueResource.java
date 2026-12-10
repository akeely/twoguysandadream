package com.twoguysandadream.resources;

import com.twoguysandadream.security.AuctionUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;

@RestController
@RequestMapping(ApiConfiguration.ROOT_PATH + "/league")
public class LeagueResource {

    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final AuctionUserRepository userRepository;

    @Autowired
    public LeagueResource(LeagueRepository leagueRepository, TeamRepository teamRepository,
                          AuctionUserRepository userRepository) {
        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @GetMapping(path = {"/{leagueId}", "/{leagueId}/"})
    public League findOne(@PathVariable long leagueId) throws MissingResourceException {
        return leagueRepository.findOne(leagueId)
                .orElseThrow(() -> new MissingResourceException("league: " + leagueId));
    }

    @PutMapping(path = "/{leagueId}/draftstatus")
    public void updateDraftStatus(@PathVariable long leagueId, @RequestBody DraftStatusDto draftStatus,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        AuctionUser user = userRepository.findOrCreate(principal);

        teamRepository.findByOwner(leagueId, user.id())
                .filter(Team::commissioner)
                .orElseThrow(() -> new AuthorizationException("Must be commissioner to update draft status."));

        League.DraftStatus newStatus = League.DraftStatus.parse(draftStatus.getStatus())
                .orElseThrow(() -> new InvalidArgumentException("Unknown draft status: " + draftStatus.getStatus()));

        leagueRepository.updateDraftStatus(leagueId, newStatus);
    }

    private static class DraftStatusDto {

        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}
