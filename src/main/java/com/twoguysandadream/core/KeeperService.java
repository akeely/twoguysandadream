package com.twoguysandadream.core;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.twoguysandadream.resources.InvalidArgumentException;
import com.twoguysandadream.resources.MissingResourceException;

/**
 * Keeper selection: contract assignment, franchise/transition tags, and the cost rules that go with them.
 *
 * Everything here works from the league's finalized roster, so it is only available once the draft has been closed.
 */
@Service
public class KeeperService {

    private final TeamRepository teamRepository;
    private final KeeperRepository keeperRepository;

    public KeeperService(TeamRepository teamRepository, KeeperRepository keeperRepository) {
        this.teamRepository = teamRepository;
        this.keeperRepository = keeperRepository;
    }

    /**
     * The keeper page for a team. When the roster is not finalized the page is not available and no keeper data is
     * returned.
     */
    public KeeperTeamView getTeamView(long leagueId, long teamId) throws MissingResourceException {

        if (!keeperRepository.isFinalized(leagueId)) {
            return new KeeperTeamView(false, 0, null, false, null, List.of(), List.of());
        }

        Team team = teamRepository.findOne(leagueId, teamId)
                .orElseThrow(() -> new MissingResourceException("team " + teamId + " in league " + leagueId));
        KeeperSettings settings = settings(leagueId);

        List<KeeperContract> contracts = contractsForTeam(leagueId, teamId);
        List<KeeperTag> tags = tagsForTeam(leagueId, teamId);
        Set<Long> previouslyTagged = keeperRepository.findTags(leagueId).stream()
                .filter(tag -> !tag.active())
                .map(KeeperTag::playerId)
                .collect(Collectors.toSet());
        Map<String, Map<String, BigDecimal>> averages = tagAverages(leagueId);
        List<RosteredPlayer> roster = keeperRepository.findFinalRoster(leagueId, teamId);

        List<KeeperPlayerView> players = roster.stream()
                .map(player -> toPlayerView(player, settings, contracts, tags, averages, previouslyTagged))
                .toList();

        return new KeeperTeamView(true, team.id(), team.name(), settings.locked(), settings,
                settings.contractTypes(), players);
    }

    /**
     * Replace a team's unlocked contracts and optionally lock the keeper choices.
     */
    public KeeperTeamView saveContracts(long leagueId, long teamId, List<ContractSelection> selections, boolean lock)
            throws MissingResourceException {

        requireFinalized(leagueId);
        KeeperSettings settings = settings(leagueId);
        requireUnlocked(settings);

        Map<Long, RosteredPlayer> roster = keeperRepository.findFinalRoster(leagueId, teamId).stream()
                .collect(Collectors.toMap(player -> player.player().id(), player -> player));
        List<KeeperContract> allContracts = keeperRepository.findContracts(leagueId);
        Map<Long, KeeperContract> existingByPlayer = allContracts.stream()
                .collect(Collectors.toMap(KeeperContract::playerId, contract -> contract));

        Map<String, KeeperContractType> types = settings.contractTypes().stream()
                .collect(Collectors.toMap(KeeperContractType::type, type -> type));
        Set<Long> taggedPlayers = keeperRepository.findTags(leagueId).stream()
                .filter(KeeperTag::active)
                .map(KeeperTag::playerId)
                .collect(Collectors.toSet());
        Map<String, Integer> counts = new HashMap<>();
        // Locked contracts are kept when the team is saved, so they still count toward the type's limit.
        allContracts.stream()
                .filter(contract -> contract.teamId() == teamId && isLocked(contract))
                .forEach(contract -> counts.merge(contract.type(), 1, Integer::sum));

        List<KeeperContract> contracts = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (ContractSelection selection : safe(selections)) {
            if (selection == null) {
                continue;
            }

            RosteredPlayer player = roster.get(selection.playerId());
            if (player == null) {
                throw new InvalidArgumentException(
                        "Player " + selection.playerId() + " is not on this team's finalized roster.");
            }
            if (!seen.add(selection.playerId())) {
                throw new InvalidArgumentException("Player " + selection.playerId() + " was given more than one contract.");
            }
            if (taggedPlayers.contains(selection.playerId())) {
                throw new InvalidArgumentException(
                        "Player " + selection.playerId() + " is tagged and cannot also have a contract.");
            }

            KeeperContractType type = types.get(selection.type());
            if (type == null) {
                throw new InvalidArgumentException("Unknown contract type: " + selection.type());
            }
            if (selection.years() == null || selection.years() < type.minYears()
                    || selection.years() > type.maxYears()) {
                throw new InvalidArgumentException("Contract " + type.type() + " must be between " + type.minYears()
                        + " and " + type.maxYears() + " years.");
            }

            KeeperContract current = existingByPlayer.get(selection.playerId());
            if (current != null && isLocked(current)) {
                throw new InvalidArgumentException(
                        "The contract for player " + selection.playerId() + " is already locked.");
            }

            int typeCount = counts.merge(type.type(), 1, Integer::sum);
            if (typeCount > type.contracts()) {
                throw new InvalidArgumentException(
                        "You can only assign " + type.contracts() + " '" + type.type() + "' contract(s).");
            }

            contracts.add(new KeeperContract(selection.playerId(), teamId, type.type(), selection.years(),
                    selection.years(), effectiveCost(player, settings), false, null, lock));
        }

        keeperRepository.replaceTeamContracts(leagueId, teamId, contracts);
        return getTeamView(leagueId, teamId);
    }

    /**
     * Assign or clear a team's franchise or transition tag and optionally lock it. A null player id clears the tag.
     */
    public KeeperTeamView saveTag(long leagueId, long teamId, TagSelection selection, boolean lock)
            throws MissingResourceException {

        requireFinalized(leagueId);
        KeeperSettings settings = settings(leagueId);
        requireUnlocked(settings);

        List<KeeperTag> teamTags = tagsForTeam(leagueId, teamId);
        if (teamTags.stream().anyMatch(tag -> tag.active() && tag.locked())) {
            throw new InvalidArgumentException("This team's tag is locked.");
        }

        if (selection == null || selection.playerId() == null) {
            keeperRepository.replaceTeamTag(leagueId, teamId, null);
            return getTeamView(leagueId, teamId);
        }

        String type = selection.type() == null ? "" : selection.type().toUpperCase();
        if (!type.equals("F") && !type.equals("T")) {
            throw new InvalidArgumentException("A tag must be a franchise (F) or transition (T) tag.");
        }

        Map<Long, RosteredPlayer> roster = keeperRepository.findFinalRoster(leagueId, teamId).stream()
                .collect(Collectors.toMap(player -> player.player().id(), player -> player));
        RosteredPlayer player = roster.get(selection.playerId());
        if (player == null) {
            throw new InvalidArgumentException(
                    "Player " + selection.playerId() + " is not on this team's finalized roster.");
        }

        List<KeeperTag> allTags = keeperRepository.findTags(leagueId);
        if (allTags.stream().anyMatch(tag -> tag.playerId() == selection.playerId() && !tag.active())) {
            throw new InvalidArgumentException("A player cannot be tagged in consecutive years.");
        }

        boolean onLockedContract = keeperRepository.findContracts(leagueId).stream()
                .anyMatch(contract -> contract.playerId() == selection.playerId()
                        && contract.yearsLeft() != -1 && isLocked(contract));
        if (onLockedContract) {
            throw new InvalidArgumentException("A player with a locked contract cannot be tagged.");
        }

        // A tag replaces a contract, so drop the player's editable contract before saving the tag.
        keeperRepository.deleteUnlockedContract(leagueId, selection.playerId());

        Map<String, BigDecimal> averages = tagAverages(leagueId).getOrDefault(type, Map.of());
        BigDecimal average = averages.getOrDefault(position(player), BigDecimal.ZERO);
        BigDecimal cost = KeeperCosts.tagCost(effectiveCost(player, settings), average);

        keeperRepository.replaceTeamTag(leagueId, teamId,
                new KeeperTag(selection.playerId(), teamId, type, cost, lock, true));

        return getTeamView(leagueId, teamId);
    }

    /**
     * The finalized contracts and tags for every team, like the legacy league-wide contracts page.
     */
    public KeeperLeagueView getLeagueView(long leagueId) {

        if (!keeperRepository.isFinalized(leagueId)) {
            return new KeeperLeagueView(false, List.of(), Map.of());
        }

        Map<Long, List<RosteredPlayer>> rosters = keeperRepository.findFinalRosters(leagueId);
        Map<Long, List<KeeperContract>> contracts = keeperRepository.findContracts(leagueId).stream()
                .collect(Collectors.groupingBy(KeeperContract::teamId));
        Map<Long, List<KeeperTag>> tags = keeperRepository.findTags(leagueId).stream()
                .filter(KeeperTag::active)
                .collect(Collectors.groupingBy(KeeperTag::teamId));

        List<KeeperLeagueTeam> teams = teamRepository.findAll(leagueId).stream()
                .map(team -> new KeeperLeagueTeam(team.id(), team.name(),
                        leaguePlayers(rosters.getOrDefault(team.id(), List.of()),
                                contracts.getOrDefault(team.id(), List.of()),
                                tags.getOrDefault(team.id(), List.of()))))
                .toList();

        return new KeeperLeagueView(true, teams, tagAverages(leagueId));
    }

    /**
     * The league's keeper configuration, creating the defaults if the league has never configured them.
     */
    public KeeperSettings getSettings(long leagueId) {
        return settings(leagueId);
    }

    public KeeperSettings updateSettings(long leagueId, KeeperSettings settings) {

        if (settings.increase() == null || settings.increase().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidArgumentException("The keeper increase must be greater than zero.");
        }
        if (settings.slots().isEmpty()) {
            throw new InvalidArgumentException("At least one contract type is required.");
        }
        Set<String> slotRanges = new HashSet<>();
        for (KeeperSlot slot : settings.slots()) {
            if (slot.minYears() < 1 || slot.maxYears() < slot.minYears() || slot.contracts() < 1) {
                throw new InvalidArgumentException("Contract types need a valid year range and at least one contract.");
            }
            if (!slotRanges.add(slot.minYears() + "-" + slot.maxYears())) {
                throw new InvalidArgumentException("Contract types must have unique year ranges.");
            }
        }
        for (Map.Entry<String, BigDecimal> price : settings.faPrices().entrySet()) {
            if (price.getValue() == null || price.getValue().compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidArgumentException("Free agent prices must not be negative.");
            }
        }

        keeperRepository.saveSettings(leagueId, settings);
        return settings(leagueId);
    }

    private KeeperSettings settings(long leagueId) {

        Optional<KeeperSettings> settings = keeperRepository.findSettings(leagueId);
        if (settings.isEmpty()) {
            keeperRepository.createDefaultSettings(leagueId);
            settings = keeperRepository.findSettings(leagueId);
        }
        return settings.orElseThrow(() -> new IllegalStateException("No keeper settings for league " + leagueId));
    }

    private void requireFinalized(long leagueId) {

        if (!keeperRepository.isFinalized(leagueId)) {
            throw new InvalidArgumentException(
                    "Keeper selection is only available after the draft is closed and the roster is finalized.");
        }
    }

    private void requireUnlocked(KeeperSettings settings) {

        if (settings.locked()) {
            throw new InvalidArgumentException("Keeper changes are locked for this league.");
        }
    }

    private List<KeeperContract> contractsForTeam(long leagueId, long teamId) {

        return keeperRepository.findContracts(leagueId).stream()
                .filter(contract -> contract.teamId() == teamId)
                .toList();
    }

    private List<KeeperTag> tagsForTeam(long leagueId, long teamId) {

        return keeperRepository.findTags(leagueId).stream()
                .filter(tag -> tag.teamId() == teamId)
                .toList();
    }

    private KeeperPlayerView toPlayerView(RosteredPlayer rosteredPlayer, KeeperSettings settings,
            List<KeeperContract> contracts, List<KeeperTag> tags,
            Map<String, Map<String, BigDecimal>> averages, Set<Long> previouslyTagged) {

        long playerId = rosteredPlayer.player().id();
        KeeperContract contract = contracts.stream()
                .filter(candidate -> candidate.playerId() == playerId)
                .findFirst()
                .orElse(null);
        KeeperTag tag = tags.stream()
                .filter(candidate -> candidate.playerId() == playerId && candidate.active())
                .findFirst()
                .orElse(null);

        BigDecimal cost = effectiveCost(rosteredPlayer, settings);
        String position = position(rosteredPlayer);

        Map<String, BigDecimal> tagCosts = new LinkedHashMap<>();
        for (String type : List.of("F", "T")) {
            BigDecimal average = averages.getOrDefault(type, Map.of()).getOrDefault(position, BigDecimal.ZERO);
            tagCosts.put(type, KeeperCosts.tagCost(cost, average));
        }

        boolean onContract = contract != null && contract.yearsLeft() != -1;
        boolean wasTagged = previouslyTagged.contains(playerId);

        return new KeeperPlayerView(rosteredPlayer.player(), rosteredPlayer.cost(), cost, contractView(contract),
                tagView(tag), KeeperCosts.schedule(cost, settings.increase(), Math.max(1, settings.maxYears())),
                tagCosts, !onContract && !wasTagged);
    }

    private KeeperContractView contractView(KeeperContract contract) {

        if (contract == null) {
            return null;
        }
        return new KeeperContractView(contract.type(), contract.totalYears(), contract.yearsLeft(),
                contract.currentCost(), contract.broken(), contract.penalty(), isLocked(contract));
    }

    /**
     * A contract is locked once its term has been shortened or the commissioner has locked it. Legacy keeper pages did
     * not allow editing these contracts.
     */
    private static boolean isLocked(KeeperContract contract) {

        return contract.locked() || contract.yearsLeft() < contract.totalYears();
    }

    private KeeperTagView tagView(KeeperTag tag) {

        if (tag == null) {
            return null;
        }
        return new KeeperTagView(tag.type(), tag.cost(), tag.locked());
    }

    private List<KeeperLeaguePlayer> leaguePlayers(List<RosteredPlayer> roster, List<KeeperContract> contracts,
            List<KeeperTag> tags) {

        Map<Long, KeeperContract> contractsByPlayer = contracts.stream()
                .collect(Collectors.toMap(KeeperContract::playerId, contract -> contract));
        Map<Long, KeeperTag> tagsByPlayer = tags.stream()
                .collect(Collectors.toMap(KeeperTag::playerId, tag -> tag));

        List<KeeperLeaguePlayer> players = new ArrayList<>();
        for (RosteredPlayer rosteredPlayer : roster) {
            KeeperContract contract = contractsByPlayer.get(rosteredPlayer.player().id());
            KeeperTag tag = tagsByPlayer.get(rosteredPlayer.player().id());
            if (contract == null && tag == null) {
                continue;
            }
            players.add(new KeeperLeaguePlayer(rosteredPlayer.player(), rosteredPlayer.cost(), contractView(contract),
                    tagView(tag)));
        }
        return players;
    }

    private BigDecimal effectiveCost(RosteredPlayer player, KeeperSettings settings) {

        BigDecimal price = player.cost();
        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
            return price;
        }

        String position = position(player);
        BigDecimal price2 = settings.faPrices().get(position);
        if (price2 == null) {
            throw new InvalidArgumentException(
                    "No free agent keeper price is configured for position " + position + ".");
        }
        return price2;
    }

    private String position(RosteredPlayer player) {

        return player.player().positions().stream()
                .findFirst()
                .map(Position::name)
                .map(KeeperCosts::primaryPosition)
                .orElse("");
    }

    /**
     * Franchise and transition averages by position: the top three or six salaries at the position.
     */
    private Map<String, Map<String, BigDecimal>> tagAverages(long leagueId) {

        Map<String, List<BigDecimal>> prices = new HashMap<>();
        for (List<RosteredPlayer> roster : keeperRepository.findFinalRosters(leagueId).values()) {
            for (RosteredPlayer player : roster) {
                prices.computeIfAbsent(position(player), key -> new ArrayList<>()).add(player.cost());
            }
        }

        Map<String, BigDecimal> franchise = new HashMap<>();
        Map<String, BigDecimal> transition = new HashMap<>();
        for (Map.Entry<String, List<BigDecimal>> entry : prices.entrySet()) {
            List<BigDecimal> positionPrices = entry.getValue();
            positionPrices.sort(Comparator.reverseOrder());
            franchise.put(entry.getKey(), average(positionPrices, 3));
            transition.put(entry.getKey(), average(positionPrices, 6));
        }

        Map<String, Map<String, BigDecimal>> averages = new HashMap<>();
        averages.put("F", franchise);
        averages.put("T", transition);
        return averages;
    }

    private BigDecimal average(List<BigDecimal> prices, int count) {

        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < count && i < prices.size(); i++) {
            total = total.add(prices.get(i) == null ? BigDecimal.ZERO : prices.get(i));
        }
        return total.divide(BigDecimal.valueOf(count), 0, RoundingMode.CEILING);
    }

    private static <T> List<T> safe(List<T> list) {
        return list == null ? List.of() : list;
    }

    public record ContractSelection(long playerId, String type, Integer years) {
    }

    public record TagSelection(Long playerId, String type) {
    }

    /**
     * A team's keeper page.
     */
    public record KeeperTeamView(boolean available, long teamId, String teamName, boolean locked,
            KeeperSettings settings, List<KeeperContractType> contractTypes, List<KeeperPlayerView> players) {
    }

    public record KeeperPlayerView(Player player, BigDecimal price, BigDecimal cost, KeeperContractView contract,
            KeeperTagView tag, List<BigDecimal> yearCosts, Map<String, BigDecimal> tagCosts, boolean tagEligible) {
    }

    public record KeeperContractView(String type, int totalYears, int yearsLeft, BigDecimal currentCost,
            boolean broken, BigDecimal penalty, boolean locked) {
    }

    public record KeeperTagView(String type, BigDecimal cost, boolean locked) {
    }

    public record KeeperLeagueView(boolean available, List<KeeperLeagueTeam> teams,
            Map<String, Map<String, BigDecimal>> averages) {
    }

    public record KeeperLeagueTeam(long teamId, String teamName, List<KeeperLeaguePlayer> players) {
    }

    public record KeeperLeaguePlayer(Player player, BigDecimal price, KeeperContractView contract,
            KeeperTagView tag) {
    }
}
