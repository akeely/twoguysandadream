package com.twoguysandadream.testsupport;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * A MySQL server shared by all tests in the JVM, started on first use and stopped by Testcontainers when the JVM exits.
 *
 * Each test suite gets its own database, so that e.g. the application's scheduled jobs don't touch another suite's
 * data.
 */
public final class MySqlTestContainer {

    private static final MySQLContainer MYSQL = new MySQLContainer(DockerImageName.parse("mysql:8.4"));

    static {
        MYSQL.start();
    }

    private MySqlTestContainer() {}

    /**
     * The JDBC URL of the given database, creating it if it doesn't exist.
     */
    public static synchronized String jdbcUrl(String database) {

        try (Connection connection = DriverManager.getConnection(url(""), username(), password());
                Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + database + "`");
        } catch (SQLException e) {
            throw new IllegalStateException("Could not create test database " + database, e);
        }
        return url(database);
    }

    /**
     * The root user, since the default test user can only access the container's default database.
     */
    public static String username() {
        return "root";
    }

    public static String password() {
        return MYSQL.getPassword();
    }

    private static String url(String database) {
        return "jdbc:mysql://" + MYSQL.getHost() + ":" + MYSQL.getMappedPort(MySQLContainer.MYSQL_PORT) + "/" + database
            + "?useSSL=false&allowPublicKeyRetrieval=true";
    }
}
