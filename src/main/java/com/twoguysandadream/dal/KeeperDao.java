package com.twoguysandadream.dal;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.twoguysandadream.core.KeeperContract;
import com.twoguysandadream.core.KeeperRepository;
import com.twoguysandadream.core.KeeperSettings;
import com.twoguysandadream.core.KeeperSlot;
import com.twoguysandadream.core.KeeperTag;
import com.twoguysandadream.core.Player;
import com.twoguysandadream.core.Position;
import com.twoguysandadream.core.RosteredPlayer;
import com.twoguysandadream.core.Sport;

@Repository
public class KeeperDao implements KeeperRepository {

    private static final BigDecimal DEFAULT_INCREASE = new BigDecimal("1.100");

    @Value("${keeper.isFinalized}")
    private String isFinalizedQuery;
    @Value("${keeper.leagueSport}")
    private String leagueSportQuery;
    @Value("${keeper.settings.find}")
    private String findSettingsQuery;
    @Value("${keeper.settings.save}")
    private String saveSettingsQuery;
    @Value("${keeper.slot.findAll}")
    private String findSlotsQuery;
    @Value("${keeper.slot.deleteAll}")
    private String deleteSlotsQuery;
    @Value("${keeper.slot.create}")
    private String createSlotQuery;
    @Value("${keeper.faPrice.findAll}")
    private String findFAPricesQuery;
    @Value("${keeper.faPrice.deleteAll}")
    private String deleteFAPricesQuery;
    @Value("${keeper.faPrice.create}")
    private String createFAPriceQuery;
    @Value("${keeper.contract.findAll}")
    private String findContractsQuery;
    @Value("${keeper.contract.save}")
    private String saveContractQuery;
    @Value("${keeper.contract.deleteUnlockedForTeam}")
    private String deleteUnlockedContractsQuery;
    @Value("${keeper.contract.deleteUnlockedForPlayer}")
    private String deleteUnlockedContractQuery;
    @Value("${keeper.tag.findAll}")
    private String findTagsQuery;
    @Value("${keeper.tag.save}")
    private String saveTagQuery;
    @Value("${keeper.tag.deleteUnlockedForTeam}")
    private String deleteUnlockedTagQuery;
    @Value("${keeper.finalRoster.findByTeam}")
    private String findFinalRosterQuery;
    @Value("${keeper.finalRoster.findAll}")
    private String findAllFinalRostersQuery;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    public KeeperDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean isFinalized(long leagueId) {

        Integer count = jdbcTemplate.queryForObject(isFinalizedQuery, leagueParams(leagueId), Integer.class);
        return count != null && count > 0;
    }

    @Override
    public Optional<KeeperSettings> findSettings(long leagueId) {

        try {
            SettingRow row = jdbcTemplate.queryForObject(findSettingsQuery, leagueParams(leagueId),
                    (rs, rowNum) -> new SettingRow(rs.getBigDecimal("keeper_increase"),
                            rs.getBoolean("keepers_locked")));
            return Optional.of(new KeeperSettings(row.increase(), row.locked(), findSlots(leagueId),
                    findFAPrices(leagueId)));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Transactional
    @Override
    public void saveSettings(long leagueId, KeeperSettings settings) {

        Map<String, Object> params = new HashMap<>();
        params.put("leagueId", leagueId);
        params.put("keeperIncrease", settings.increase());
        params.put("keepersLocked", settings.locked());
        jdbcTemplate.update(saveSettingsQuery, params);

        jdbcTemplate.update(deleteSlotsQuery, leagueParams(leagueId));
        for (KeeperSlot slot : settings.slots()) {
            Map<String, Object> slotParams = new HashMap<>();
            slotParams.put("leagueId", leagueId);
            slotParams.put("minYears", slot.minYears());
            slotParams.put("maxYears", slot.maxYears());
            slotParams.put("numContracts", slot.contracts());
            jdbcTemplate.update(createSlotQuery, slotParams);
        }

        jdbcTemplate.update(deleteFAPricesQuery, leagueParams(leagueId));
        for (Map.Entry<String, BigDecimal> price : settings.faPrices().entrySet()) {
            Map<String, Object> priceParams = new HashMap<>();
            priceParams.put("leagueId", leagueId);
            priceParams.put("position", price.getKey());
            priceParams.put("price", price.getValue());
            jdbcTemplate.update(createFAPriceQuery, priceParams);
        }
    }

    @Transactional
    @Override
    public void createDefaultSettings(long leagueId) {

        if (findSettings(leagueId).isPresent()) {
            return;
        }

        Sport sport = Sport.parse(jdbcTemplate.queryForObject(leagueSportQuery, leagueParams(leagueId), String.class))
                .orElseThrow(() -> new IllegalArgumentException("League " + leagueId + " has no known sport."));

        saveSettings(leagueId, new KeeperSettings(DEFAULT_INCREASE, false,
                List.of(new KeeperSlot(1, 3, 1), new KeeperSlot(1, 2, 2)), defaultFAPrices(sport)));
    }

    @Override
    public List<KeeperContract> findContracts(long leagueId) {

        return jdbcTemplate.query(findContractsQuery, leagueParams(leagueId), (rs, rowNum) -> new KeeperContract(
                rs.getLong("playerid"), rs.getLong("teamid"), rs.getString("contract_type"),
                rs.getInt("total_years"), rs.getInt("years_left"), rs.getBigDecimal("current_cost"),
                rs.getBoolean("broken"), rs.getBigDecimal("penalty"), rs.getBoolean("locked")));
    }

    @Override
    public List<KeeperTag> findTags(long leagueId) {

        return jdbcTemplate.query(findTagsQuery, leagueParams(leagueId), (rs, rowNum) -> new KeeperTag(
                rs.getLong("playerid"), rs.getLong("teamid"), rs.getString("tag_type"), rs.getBigDecimal("cost"),
                rs.getBoolean("locked"), rs.getBoolean("active")));
    }

    @Override
    public List<RosteredPlayer> findFinalRoster(long leagueId, long teamId) {

        Map<String, Object> params = new HashMap<>();
        params.put("leagueId", leagueId);
        params.put("teamId", teamId);

        return jdbcTemplate.query(findFinalRosterQuery, params, (rs, rowNum) -> toRosteredPlayer(rs));
    }

    @Override
    public Map<Long, List<RosteredPlayer>> findFinalRosters(long leagueId) {

        RosteredPlayerCallbackHandler handler = new RosteredPlayerCallbackHandler();
        jdbcTemplate.query(findAllFinalRostersQuery, leagueParams(leagueId), handler);
        return handler.getRosters();
    }

    @Transactional
    @Override
    public void replaceTeamContracts(long leagueId, long teamId, Collection<KeeperContract> contracts) {

        Map<String, Object> teamParams = new HashMap<>();
        teamParams.put("leagueId", leagueId);
        teamParams.put("teamId", teamId);
        jdbcTemplate.update(deleteUnlockedContractsQuery, teamParams);

        for (KeeperContract contract : contracts) {
            Map<String, Object> params = new HashMap<>();
            params.put("leagueId", leagueId);
            params.put("playerId", contract.playerId());
            params.put("teamId", contract.teamId());
            params.put("contractType", contract.type());
            params.put("totalYears", contract.totalYears());
            params.put("yearsLeft", contract.yearsLeft());
            params.put("currentCost", contract.currentCost());
            params.put("broken", contract.broken());
            params.put("penalty", contract.penalty());
            params.put("locked", contract.locked());
            jdbcTemplate.update(saveContractQuery, params);
        }
    }

    @Transactional
    @Override
    public void deleteUnlockedContract(long leagueId, long playerId) {

        Map<String, Object> params = new HashMap<>();
        params.put("leagueId", leagueId);
        params.put("playerId", playerId);
        jdbcTemplate.update(deleteUnlockedContractQuery, params);
    }

    @Transactional
    @Override
    public void replaceTeamTag(long leagueId, long teamId, KeeperTag tag) {
        Map<String, Object> teamParams = new HashMap<>();
        teamParams.put("leagueId", leagueId);
        teamParams.put("teamId", teamId);
        jdbcTemplate.update(deleteUnlockedTagQuery, teamParams);

        if (tag == null) {
            return;
        }

        Map<String, Object> params = new HashMap<>();
        params.put("leagueId", leagueId);
        params.put("playerId", tag.playerId());
        params.put("teamId", tag.teamId());
        params.put("tagType", tag.type());
        params.put("cost", tag.cost());
        params.put("locked", tag.locked());
        params.put("active", tag.active());
        jdbcTemplate.update(saveTagQuery, params);
    }

    private List<KeeperSlot> findSlots(long leagueId) {

        return jdbcTemplate.query(findSlotsQuery, leagueParams(leagueId), (rs, rowNum) -> new KeeperSlot(
                rs.getInt("min_years"), rs.getInt("max_years"), rs.getInt("num_contracts")));
    }

    private Map<String, BigDecimal> findFAPrices(long leagueId) {

        Map<String, BigDecimal> prices = new HashMap<>();
        jdbcTemplate.query(findFAPricesQuery, leagueParams(leagueId), (RowCallbackHandler) rs ->
                prices.put(rs.getString("position"), rs.getBigDecimal("price")));
        return prices;
    }

    private RosteredPlayer toRosteredPlayer(java.sql.ResultSet rs) throws java.sql.SQLException {

        Player player = new Player(rs.getLong("playerid"), decodeString(rs.getString("name")),
                Collections.singletonList(new Position(rs.getString("position"))), rs.getString("realTeam"),
                rs.getInt("rank"));
        return new RosteredPlayer(player, rs.getBigDecimal("price"));
    }

    private Map<String, Object> leagueParams(long leagueId) {

        return Collections.singletonMap("leagueId", leagueId);
    }

    private static String decodeString(String string) {

        if (string == null) {
            return null;
        }

        try {
            return new String(string.getBytes("ISO-8859-1"), "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return string;
        }
    }

    private static Map<String, BigDecimal> defaultFAPrices(Sport sport) {

        Map<String, BigDecimal> prices = new HashMap<>();
        if (sport == Sport.FOOTBALL) {
            prices.put("QB", BigDecimal.valueOf(3));
            prices.put("RB", BigDecimal.valueOf(5));
            prices.put("WR", BigDecimal.valueOf(5));
            prices.put("TE", BigDecimal.valueOf(3));
            prices.put("K", BigDecimal.ONE);
            prices.put("DEF", BigDecimal.ONE);
        } else {
            prices.put("C", BigDecimal.valueOf(3));
            prices.put("1B", BigDecimal.valueOf(5));
            prices.put("2B", BigDecimal.valueOf(5));
            prices.put("3B", BigDecimal.valueOf(5));
            prices.put("SS", BigDecimal.valueOf(5));
            prices.put("OF", BigDecimal.valueOf(5));
            prices.put("DH", BigDecimal.valueOf(3));
            prices.put("SP", BigDecimal.valueOf(5));
            prices.put("RP", BigDecimal.valueOf(3));
        }
        return prices;
    }

    private record SettingRow(BigDecimal increase, boolean locked) {}

    private class RosteredPlayerCallbackHandler implements RowCallbackHandler {

        private final Map<Long, List<RosteredPlayer>> rosters = new HashMap<>();

        @Override
        public void processRow(java.sql.ResultSet rs) throws java.sql.SQLException {

            long teamId = rs.getLong("teamid");
            rosters.computeIfAbsent(teamId, id -> new ArrayList<>()).add(toRosteredPlayer(rs));
        }

        public Map<Long, List<RosteredPlayer>> getRosters() {
            return rosters;
        }
    }
}
