package cn.breeze.it.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.testcontainers.mysql.MySQLContainer;

/**
 * 手工导入 breeze.sql 的旧初始化路径验收：
 * dump 作为 V2 baseline，Flyway 只补跑 V3–V22，最终与空库 V1–V22 路径一致。
 *
 * <p>默认跳过；CI 的「Database migration acceptance (fresh Flyway + legacy baseline)」
 * 步骤设置 {@code BREEZE_TEST_DB_LEGACY=true} 并使用 MySQL service。本地可用
 * {@code BREEZE_TEST_DB_LEGACY_JDBC_URL} 指向一个空库，避免依赖 Docker。
 * 手工导入的 dump 不再叠加 docker/init/mysql/patches 下的历史补丁。
 */
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_DB_LEGACY", matches = "(?i)true")
class LegacyDumpMigrationAcceptanceTest {

    private static final String MYSQL_IMAGE = "mysql:8.0.30";

    @Test
    @Timeout(240)
    void breezeSqlBaselineThenFlywayAppliesRemainingMigrations() throws Exception {
        String jdbcUrl = trimToNull(System.getenv("BREEZE_TEST_DB_LEGACY_JDBC_URL"));
        String username = envOrDefault("BREEZE_TEST_DB_LEGACY_USERNAME", "root");
        String password = envOrDefault("BREEZE_TEST_DB_LEGACY_PASSWORD", "");

        if (jdbcUrl != null) {
            assertLegacyDumpUpgrade(jdbcUrl, username, password);
            return;
        }

        try (MySQLContainer container = new MySQLContainer(MYSQL_IMAGE)) {
            container.withDatabaseName("breeze");
            container.withUsername("root");
            container.withPassword("breeze");
            container.start();
            assertLegacyDumpUpgrade(container.getJdbcUrl(), container.getUsername(), container.getPassword());
        }
    }

    private static void assertLegacyDumpUpgrade(String jdbcUrl, String username, String password) throws Exception {
        String url = withMysqlParams(jdbcUrl);
        Path breezeSql = locateBreezeSql();
        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            assertEquals(
                    0,
                    count(connection, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()"),
                    "数据库必须是空库");
            ScriptUtils.executeSqlScript(connection, new FileSystemResource(breezeSql));
            assertTrue(
                    count(
                                    connection,
                                    "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                            + "AND table_name LIKE 'breeze!_%' ESCAPE '!'")
                            > 150,
                    "breeze.sql 应建立完整基线");
            assertEquals(
                    0,
                    count(
                            connection,
                            "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                    + "AND table_name = 'flyway_schema_history'"),
                    "基线 dump 不应自带 Flyway 历史");
        }

        Flyway flyway = Flyway.configure()
                .dataSource(url, username, password)
                .locations("classpath:db/migration")
                .placeholderReplacement(false)
                .baselineOnMigrate(true)
                .baselineVersion("2")
                .validateOnMigrate(true)
                .failOnMissingLocations(true)
                .load();
        MigrateResult result = flyway.migrate();
        assertEquals(20, result.migrationsExecuted, "breeze.sql 已含 V1/V2，Flyway 应只补跑 V3–V22");
        flyway.validate();

        try (Connection connection = DriverManager.getConnection(url, username, password)) {
            DatabaseBootstrapAcceptanceTest.assertSchemaAndSeed(connection);
            DatabaseBootstrapAcceptanceTest.assertMenuDataIsKebabCase(
                    connection, "breeze_menu", List.of("name", "path", "front_route", "front_component"));
            DatabaseBootstrapAcceptanceTest.assertMenuDataIsKebabCase(
                    connection, "breeze_store_menu", List.of("name", "path", "front_route"));
            DatabaseBootstrapAcceptanceTest.assertNoOldIdentifiers(connection);
        }
    }

    private static Path locateBreezeSql() {
        Path dir = Paths.get("").toAbsolutePath();
        while (dir != null) {
            Path candidate =
                    dir.resolve("docker").resolve("init").resolve("mysql").resolve("breeze.sql");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException(
                "找不到 docker/init/mysql/breeze.sql，user.dir=" + Paths.get("").toAbsolutePath());
    }

    private static long count(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            assertTrue(result.next(), "COUNT 查询应返回一行：" + sql);
            return result.getLong(1);
        }
    }

    private static String withMysqlParams(String jdbcUrl) {
        if (jdbcUrl.contains("useSSL=")) {
            return jdbcUrl;
        }
        String separator = jdbcUrl.contains("?") ? "&" : "?";
        return jdbcUrl
                + separator
                + "useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
    }

    private static String envOrDefault(String name, String fallback) {
        String value = trimToNull(System.getenv(name));
        return value == null ? fallback : value;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
