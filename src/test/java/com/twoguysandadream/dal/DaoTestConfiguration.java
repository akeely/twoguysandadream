package com.twoguysandadream.dal;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import com.twoguysandadream.testsupport.MySqlTestContainer;

/**
 * Wires the DAOs against a MySQL database migrated with the application's Flyway migrations, using the production
 * queries.
 *
 * Intentionally not annotated with {@code @Configuration}, so that the application's component scan does not pick it up.
 */
@PropertySource("classpath:twoguysandadream-queries.xml")
@Import({BidDao.class, TeamDao.class, LeagueDao.class, PlayerDao.class, RosteredPlayerDao.class, AuctionUserDao.class,
        KeeperDao.class})
public class DaoTestConfiguration {

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public DataSource dataSource() {

        DataSource dataSource = new DriverManagerDataSource(MySqlTestContainer.jdbcUrl("dao"),
            MySqlTestContainer.username(), MySqlTestContainer.password());
        Flyway.configure().dataSource(dataSource).load().migrate();
        return dataSource;
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }
}
