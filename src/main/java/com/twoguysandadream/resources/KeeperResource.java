package com.twoguysandadream.resources;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.twoguysandadream.core.KeeperService;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

/**
 * Keeper contracts and franchise/transition tags for the current owner's team. Only available once the league's draft
 * has been closed and its roster finalized.
 */
@RestController
@RequestMapping(ApiConfiguration.ROOT_PATH + "/league/{leagueId}/keeper")
public class KeeperResource {

    private final KeeperService keeperService;
    private final TeamRepository teamRepository;
    private final AuctionUserRepository userRepository;

    public KeeperResource(KeeperService keeperService, TeamRepository teamRepository,
            AuctionUserRepository userRepository) {
        this.keeperService = keeperService;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
    }

    @GetMapping(path = {"", "/"})
    public KeeperService.KeeperTeamView getTeamView(@PathVariable long leagueId,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        return keeperService.getTeamView(leagueId, activeTeam(leagueId, principal).id());
    }

    @PutMapping("/contracts")
    public KeeperService.KeeperTeamView saveContracts(@PathVariable long leagueId,
            @RequestBody ContractsRequest request, @AuthenticationPrincipal Object principal)
            throws MissingResourceException {

        Team team = activeTeam(leagueId, principal);
        if (request == null) {
            throw new InvalidArgumentException("Keeper contracts are required.");
        }

        return keeperService.saveContracts(leagueId, team.id(), request.contracts(), Boolean.TRUE.equals(request.lock()));
    }

    @PutMapping("/tag")
    public KeeperService.KeeperTeamView saveTag(@PathVariable long leagueId, @RequestBody TagRequest request,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        Team team = activeTeam(leagueId, principal);
        if (request == null) {
            throw new InvalidArgumentException("A tag selection is required.");
        }

        return keeperService.saveTag(leagueId, team.id(),
                new KeeperService.TagSelection(request.playerId(), request.type()), Boolean.TRUE.equals(request.lock()));
    }

    @GetMapping("/league")
    public KeeperService.KeeperLeagueView getLeagueView(@PathVariable long leagueId,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        activeTeam(leagueId, principal);
        return keeperService.getLeagueView(leagueId);
    }

    private Team activeTeam(long leagueId, Object principal) throws MissingResourceException {

        AuctionUser user = userRepository.findOrCreate(principal);
        return teamRepository.findByOwner(leagueId, user.id())
                .orElseThrow(() -> new AuthorizationException("Must have a team to manage keepers."));
    }

    public record ContractsRequest(List<KeeperService.ContractSelection> contracts, Boolean lock) {
    }

    public record TagRequest(Long playerId, String type, Boolean lock) {
    }
}
