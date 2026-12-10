package com.twoguysandadream.resources;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.twoguysandadream.core.League;
import com.twoguysandadream.core.LeagueRepository;
import com.twoguysandadream.core.NewLeague;
import com.twoguysandadream.core.Sport;
import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;

/**
 * Tools that are only available to administrators.
 */
@RestController
@RequestMapping(ApiConfiguration.ROOT_PATH + "/admin")
public class AdminResource {

    private static final int MAX_NAME_LENGTH = 50;

    private final AuctionUserRepository userRepository;
    private final LeagueRepository leagueRepository;

    public AdminResource(AuctionUserRepository userRepository, LeagueRepository leagueRepository) {
        this.userRepository = userRepository;
        this.leagueRepository = leagueRepository;
    }

    /**
     * The users that can be given teams in a new league.
     */
    @GetMapping("/user")
    public List<AuctionUser> findUsers(@AuthenticationPrincipal Object principal) {

        requireAdmin(principal);

        return userRepository.findAll();
    }

    /**
     * Create a league with a team for each selected user.
     */
    @PostMapping("/league")
    public CreatedLeague createLeague(@RequestBody CreateLeagueRequest request,
            @AuthenticationPrincipal Object principal) {

        requireAdmin(principal);

        NewLeague league = toNewLeague(request);

        return new CreatedLeague(leagueRepository.create(league), league.name());
    }

    private NewLeague toNewLeague(CreateLeagueRequest request) {

        String name = requireName(request.getName(), "League name");
        if (leagueRepository.existsByName(name)) {
            throw new InvalidArgumentException("A league named '" + name + "' already exists.");
        }

        Sport sport = Sport.parse(request.getSport())
                .orElseThrow(() -> new InvalidArgumentException("Unknown sport: " + request.getSport()));

        League.DraftType draftType = request.getDraftType() == null
                ? League.DraftType.AUCTION
                : League.DraftType.parse(request.getDraftType())
                        .orElseThrow(() -> new InvalidArgumentException(
                                "Unknown draft type: " + request.getDraftType()));

        BigDecimal salaryCap = requirePositive(request.getSalaryCap(), "Salary cap");
        long auctionLength = requirePositive(request.getAuctionLength(), "Auction length");
        long bidTimeExtension = requirePositive(request.getBidTimeExtension(), "Bid time extension");
        long bidTimeBuffer = requireNonNegative(request.getBidTimeBuffer(), "Bid time buffer");
        int rosterSize = requirePositive(request.getRosterSize(), "Roster size");

        if (rosterSize < sport.getBaseRosterSize()) {
            throw new InvalidArgumentException("A " + sport.getDescription() + " league has at least "
                    + sport.getBaseRosterSize() + " roster spots.");
        }

        if (request.getTeams() == null || request.getTeams().isEmpty()) {
            throw new InvalidArgumentException("At least one user must have a team.");
        }

        Map<Long, AuctionUser> users = new HashMap<>();
        for (AuctionUser user : userRepository.findAll()) {
            users.put(user.id(), user);
        }

        List<NewLeague.NewTeam> teams = new ArrayList<>();
        Set<Long> teamOwnerIds = new HashSet<>();
        for (TeamRequest team : request.getTeams()) {
            if (team == null || team.getUserId() == null) {
                throw new InvalidArgumentException("Each team must have a user.");
            }

            AuctionUser owner = users.get(team.getUserId());
            if (owner == null) {
                throw new InvalidArgumentException("Unknown user: " + team.getUserId());
            }

            if (!teamOwnerIds.add(owner.id())) {
                throw new InvalidArgumentException("User " + owner.username() + " has more than one team.");
            }

            teams.add(new NewLeague.NewTeam(owner.id(), teamName(team, owner)));
        }

        long ownerId = request.getOwnerId() == null
                ? -1
                : request.getOwnerId();
        if (!teamOwnerIds.contains(ownerId)) {
            throw new InvalidArgumentException("The commissioner must be one of the users with a team.");
        }

        return new NewLeague(name, sport.getDescription(), draftType, salaryCap, auctionLength, bidTimeExtension,
                bidTimeBuffer, rosterSize, ownerId, teams);
    }

    private String teamName(TeamRequest team, AuctionUser owner) {

        String name = team.getName() == null ? "" : team.getName().trim();
        if (name.isEmpty()) {
            name = owner.name() == null || owner.name().isBlank() ? owner.username() : owner.name();
        }

        return requireName(name, "Team name");
    }

    private String requireName(String name, String description) {

        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidArgumentException(description + " is required.");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidArgumentException(description + " must be at most " + MAX_NAME_LENGTH + " characters.");
        }
        return trimmed;
    }

    private BigDecimal requirePositive(BigDecimal value, String description) {

        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidArgumentException(description + " must be positive.");
        }
        return value;
    }

    private long requirePositive(Long value, String description) {

        if (value == null || value <= 0) {
            throw new InvalidArgumentException(description + " must be positive.");
        }
        return value;
    }

    private int requirePositive(Integer value, String description) {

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

    private void requireAdmin(Object principal) {

        AuctionUser user = userRepository.findOrCreate(principal);
        if (!userRepository.isAdmin(user.id())) {
            throw new AuthorizationException("Administrator access is required.");
        }
    }

    /**
     * The identifier and name of a newly created league.
     */
    public record CreatedLeague(long id, String name) {
    }

    /**
     * The settings and teams for a league to create.
     */
    public static class CreateLeagueRequest {

        private String name;
        private String sport;
        private String draftType;
        private BigDecimal salaryCap;
        private Long auctionLength;
        private Long bidTimeExtension;
        private Long bidTimeBuffer;
        private Integer rosterSize;
        private Long ownerId;
        private List<TeamRequest> teams;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getSport() {
            return sport;
        }

        public void setSport(String sport) {
            this.sport = sport;
        }

        public String getDraftType() {
            return draftType;
        }

        public void setDraftType(String draftType) {
            this.draftType = draftType;
        }

        public BigDecimal getSalaryCap() {
            return salaryCap;
        }

        public void setSalaryCap(BigDecimal salaryCap) {
            this.salaryCap = salaryCap;
        }

        public Long getAuctionLength() {
            return auctionLength;
        }

        public void setAuctionLength(Long auctionLength) {
            this.auctionLength = auctionLength;
        }

        public Long getBidTimeExtension() {
            return bidTimeExtension;
        }

        public void setBidTimeExtension(Long bidTimeExtension) {
            this.bidTimeExtension = bidTimeExtension;
        }

        public Long getBidTimeBuffer() {
            return bidTimeBuffer;
        }

        public void setBidTimeBuffer(Long bidTimeBuffer) {
            this.bidTimeBuffer = bidTimeBuffer;
        }

        public Integer getRosterSize() {
            return rosterSize;
        }

        public void setRosterSize(Integer rosterSize) {
            this.rosterSize = rosterSize;
        }

        public Long getOwnerId() {
            return ownerId;
        }

        public void setOwnerId(Long ownerId) {
            this.ownerId = ownerId;
        }

        public List<TeamRequest> getTeams() {
            return teams;
        }

        public void setTeams(List<TeamRequest> teams) {
            this.teams = teams;
        }
    }

    /**
     * A user who will own a team in the new league.
     */
    public static class TeamRequest {

        private Long userId;
        private String name;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
