package com.twoguysandadream.resources;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.twoguysandadream.core.KeeperContractType;
import com.twoguysandadream.core.KeeperRepository;
import com.twoguysandadream.core.KeeperService;
import com.twoguysandadream.core.KeeperSettings;
import com.twoguysandadream.core.KeeperSlot;
import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.LeagueSettings;
import com.twoguysandadream.core.Team;
import com.twoguysandadream.core.TeamRepository;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

/**
 * Tools that are only available to the commissioner of a league.
 */
@RestController
@RequestMapping(ApiConfiguration.ROOT_PATH + "/league/{leagueId}/commissioner")
public class CommissionerResource {

    private final LeagueRepository leagueRepository;
    private final TeamRepository teamRepository;
    private final AuctionUserRepository userRepository;
    private final KeeperService keeperService;
    private final KeeperRepository keeperRepository;

    public CommissionerResource(LeagueRepository leagueRepository, TeamRepository teamRepository,
            AuctionUserRepository userRepository, KeeperService keeperService, KeeperRepository keeperRepository) {

        this.leagueRepository = leagueRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.keeperService = keeperService;
        this.keeperRepository = keeperRepository;
    }

    /**
     * The current draft settings and teams for the commissioner tools page.
     */
    @GetMapping(path = {"", "/"})
    public CommissionerState getState(@PathVariable long leagueId, @AuthenticationPrincipal Object principal)
            throws MissingResourceException {

        return toState(requireCommissioner(leagueId, principal));
    }

    /**
     * Pause, resume, or close the draft.
     */
    @PutMapping("/status")
    public CommissionerState updateStatus(@PathVariable long leagueId, @RequestBody StatusRequest request,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        requireCommissioner(leagueId, principal);

        if (request == null || request.status() == null) {
            throw new InvalidArgumentException("A draft status is required.");
        }

        League.DraftStatus status = League.DraftStatus.parse(request.status())
                .orElseThrow(() -> new InvalidArgumentException("Unknown draft status: " + request.status()));

        leagueRepository.updateDraftStatus(leagueId, status);

        return toState(findLeague(leagueId));
    }

    /**
     * Change how long auctions run and when a bid extends them.
     */
    @PutMapping("/settings")
    public CommissionerState updateSettings(@PathVariable long leagueId, @RequestBody SettingsRequest request,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        requireCommissioner(leagueId, principal);

        if (request == null) {
            throw new InvalidArgumentException("League settings are required.");
        }

        long auctionLength = requirePositive(request.auctionLength(), "Auction length");
        long bidTimeExtension = requirePositive(request.bidTimeExtension(), "Bid time extension");
        long bidTimeBuffer = requireNonNegative(request.bidTimeBuffer(), "Bid time buffer");

        leagueRepository.updateSettings(leagueId, auctionLength, bidTimeExtension, bidTimeBuffer);

        return toState(findLeague(leagueId));
    }

    /**
     * Set the number of adds a team has.
     */
    @PutMapping("/teams/{teamId}/adds")
    public CommissionerState updateAdds(@PathVariable long leagueId, @PathVariable long teamId,
            @RequestBody AddsRequest request, @AuthenticationPrincipal Object principal)
            throws MissingResourceException {

        League league = requireCommissioner(leagueId, principal);

        if (request == null) {
            throw new InvalidArgumentException("An add count is required.");
        }

        int adds = requireNonNegative(request.adds(), "Adds");

        league.getTeams().stream()
                .filter(team -> team.id() == teamId)
                .findFirst()
                .orElseThrow(() -> new MissingResourceException("team " + teamId + " in league " + leagueId));

        if (!teamRepository.updateAdds(leagueId, teamId, adds)) {
            throw new MissingResourceException("team " + teamId + " in league " + leagueId);
        }

        return toState(findLeague(leagueId));
    }

    /**
     * The league's keeper rules: the yearly cost increase, contract types, and free agent prices.
     */
    @GetMapping("/keepers")
    public KeeperSettingsResponse getKeeperSettings(@PathVariable long leagueId,
            @AuthenticationPrincipal Object principal) throws MissingResourceException {

        requireCommissioner(leagueId, principal);
        return toKeeperSettings(leagueId);
    }

    /**
     * Change the league's keeper rules.
     */
    @PutMapping("/keepers")
    public KeeperSettingsResponse updateKeeperSettings(@PathVariable long leagueId,
            @RequestBody KeeperSettingsRequest request, @AuthenticationPrincipal Object principal)
            throws MissingResourceException {

        requireCommissioner(leagueId, principal);

        if (request == null) {
            throw new InvalidArgumentException("Keeper settings are required.");
        }

        KeeperSettings settings = new KeeperSettings(request.increase(), Boolean.TRUE.equals(request.locked()),
                request.slots(), request.faPrices());
        keeperService.updateSettings(leagueId, settings);

        return toKeeperSettings(leagueId);
    }

    private KeeperSettingsResponse toKeeperSettings(long leagueId) {

        KeeperSettings settings = keeperService.getSettings(leagueId);
        return new KeeperSettingsResponse(keeperRepository.isFinalized(leagueId), settings,
                settings.contractTypes());
    }

    private League requireCommissioner(long leagueId, Object principal) throws MissingResourceException {

        AuctionUser user = userRepository.findOrCreate(principal);

        teamRepository.findByOwner(leagueId, user.id())
                .filter(Team::commissioner)
                .orElseThrow(() -> new AuthorizationException("Must be commissioner to use commissioner tools."));

        return findLeague(leagueId);
    }

    private League findLeague(long leagueId) throws MissingResourceException {

        return leagueRepository.findOne(leagueId)
                .orElseThrow(() -> new MissingResourceException("league: " + leagueId));
    }

    private CommissionerState toState(League league) {

        LeagueSettings settings = league.getSettings();

        List<CommissionerTeam> teams = league.getTeams().stream()
                .map(team -> new CommissionerTeam(team.id(), team.name(), team.adds()))
                .toList();

        return new CommissionerState(league.getDraftStatusDescription(), league.isPaused(),
                settings.auctionLengthSeconds(), settings.bidTimeExtensionSeconds(),
                settings.bidTimeBufferSeconds(), teams);
    }

    private long requirePositive(Long value, String description) {

        if (value == null || value <= 0) {
            throw new InvalidArgumentException(description + " must be positive.");
        }
        return value;
    }

    private long requireNonNegative(Long value, String description) {

        if (value == null || value < 0) {
            throw new InvalidArgumentException(description + " must not be negative.");
        }
        return value;
    }

    private int requireNonNegative(Integer value, String description) {

        if (value == null || value < 0) {
            throw new InvalidArgumentException(description + " must not be negative.");
        }
        return value;
    }

    /**
     * The current state of the commissioner tools page.
     */
    public record CommissionerState(String draftStatus, boolean paused, long auctionLength, long bidTimeExtension,
            long bidTimeBuffer, List<CommissionerTeam> teams) {
    }

    /**
     * A team's name and remaining adds.
     */
    public record CommissionerTeam(long id, String name, int adds) {
    }

    /**
     * New draft timing settings, in seconds.
     */
    public record SettingsRequest(Long auctionLength, Long bidTimeExtension, Long bidTimeBuffer) {
    }

    /**
     * A new draft status.
     */
    public record StatusRequest(String status) {
    }

    /**
     * A new number of adds for a team.
     */
    public record AddsRequest(Integer adds) {
    }

    /**
     * The league's keeper rules and whether keeper selection is available yet.
     */
    public record KeeperSettingsResponse(boolean finalized, KeeperSettings settings,
            List<KeeperContractType> contractTypes) {
    }

    /**
     * New keeper rules.
     */
    public record KeeperSettingsRequest(BigDecimal increase, Boolean locked, List<KeeperSlot> slots,
            Map<String, BigDecimal> faPrices) {
    }
}
