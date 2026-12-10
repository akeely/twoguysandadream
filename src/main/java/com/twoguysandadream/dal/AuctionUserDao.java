package com.twoguysandadream.dal;

import com.twoguysandadream.security.AuctionUser;
import com.twoguysandadream.security.AuctionUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.*;

/**
 * Created by andrewk on 11/1/15.
 */
@Repository
public class AuctionUserDao implements AuctionUserRepository {

    private static final Logger LOG = LoggerFactory.getLogger(AuctionUserDao.class);

    private static final String TEMPORARY_NAME = "Tmp User";

    private static final RowMapper<AuctionUser> USER_ROW_MAPPER = (rs, rowNum) -> new AuctionUser(
            rs.getLong("id"), rs.getString("email"), rs.getString("name"), rs.getBoolean("is_admin"));

    @Value("${user.findByEmail}")
    private String findByEmailQuery;
    @Value("${user.findAll}")
    private String findAllQuery;
    @Value("${user.isAdmin}")
    private String isAdminQuery;
    @Value("${user.create}")
    private String createQuery;
    @Value("${user.findTeam}")
    private String findTeamQuery;
    @Value("${user.findOwner}")
    private String findOwnerQuery;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Autowired
    public AuctionUserDao(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public AuctionUser findOrCreate(Object principal) {

        if (principal instanceof AuctionUser) {
            return (AuctionUser) principal;
        }
        if (principal instanceof OAuth2User) {
            String email = ((OAuth2User) principal).getAttribute("email");
            return findByEmail(email).orElseGet(() -> create(email));
        }
        if (principal instanceof String) {
            String email = (String) principal;
            return findByEmail(email).orElseGet(() -> create(email));
        }

        throw new IllegalArgumentException("Unknown principal class: " + principal.getClass().getCanonicalName());
    }


    @Override
    public Optional<AuctionUser> findByEmail(String email) {

        SqlParameterSource params = new MapSqlParameterSource("email", email);

        try {
            return Optional.of(jdbcTemplate.queryForObject(findByEmailQuery, params, USER_ROW_MAPPER));
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<AuctionUser> findAll() {

        return jdbcTemplate.query(findAllQuery, USER_ROW_MAPPER);
    }

    @Override
    public boolean isAdmin(long userId) {

        try {
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject(isAdminQuery,
                    Collections.singletonMap("userId", userId), Boolean.class));
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }

    @Override
    public OptionalLong findTeamId(long userId, long leagueId) {

        Map<String, Object> params = new HashMap<>(2);
        params.put("userId", userId);
        params.put("leagueId", leagueId);

        try {
            long id = jdbcTemplate.queryForObject(findTeamQuery, params, Long.class);
            return OptionalLong.of(id);
        } catch (EmptyResultDataAccessException e) {
            return OptionalLong.empty();
        }
    }

    @Override
    public Optional<String> findOwner(long userId) {
        try {
            String name = jdbcTemplate.queryForObject(findOwnerQuery, Collections.singletonMap("userId", userId),
                    String.class);
            return Optional.of(name);
        }
        catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    private AuctionUser create(String email) {

        SqlParameterSource params = buildParams(email);

        LOG.info("Found new user with email {}. Creating...", email);

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(createQuery, params, keyHolder);
        long id = keyHolder.getKey().longValue();

        return new AuctionUser(id, email, TEMPORARY_NAME, false);
    }

    private SqlParameterSource buildParams(String email) {

        return new MapSqlParameterSource("email", email);
    }
}
