package cn.breeze.it.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.testcontainers.mysql.MySQLContainer;

/**
 * 空库验收：只靠 Flyway 从 0 建库后，核心结构 / 种子 / 品牌化数据必须完整。
 *
 * <p>默认跳过；CI 的「Database bootstrap acceptance」步骤设置
 * {@code BREEZE_TEST_DB_BOOTSTRAP=true} 后用 Testcontainers 启动 MySQL。
 * 本地也可以指定 {@code BREEZE_TEST_DB_BOOTSTRAP_JDBC_URL}（及
 * {@code ..._USERNAME} / {@code ..._PASSWORD}）在一个空库上运行，避免依赖 Docker。
 */
@EnabledIfEnvironmentVariable(named = "BREEZE_TEST_DB_BOOTSTRAP", matches = "(?i)true")
class DatabaseBootstrapAcceptanceTest {

    private static final String MYSQL_IMAGE = "mysql:8.0.30";

    @Test
    @Timeout(180)
    void freshDatabaseMigratesToCompleteBrandedSchema() throws Exception {
        MySQLContainer container = null;
        String jdbcUrl = trimToNull(System.getenv("BREEZE_TEST_DB_BOOTSTRAP_JDBC_URL"));
        String username = envOrDefault("BREEZE_TEST_DB_BOOTSTRAP_USERNAME", "root");
        String password = envOrDefault("BREEZE_TEST_DB_BOOTSTRAP_PASSWORD", "");

        if (jdbcUrl == null) {
            container = new MySQLContainer(MYSQL_IMAGE)
                    .withDatabaseName("breeze")
                    .withUsername("root")
                    .withPassword("breeze");
            container.start();
            jdbcUrl = container.getJdbcUrl();
            username = container.getUsername();
            password = container.getPassword();
        }

        try {
            String url = withMysqlParams(jdbcUrl);
            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                assertEquals(
                        0,
                        count(
                                connection,
                                "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()"),
                        "数据库必须是空库");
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
            assertEquals(22, result.migrationsExecuted, "V1–V22 应全部应用到空库");
            flyway.validate();

            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                assertSchemaAndSeed(connection);
                assertMenuDataIsKebabCase(
                        connection, "breeze_menu", List.of("name", "path", "front_route", "front_component"));
                assertMenuDataIsKebabCase(connection, "breeze_store_menu", List.of("name", "path", "front_route"));
                assertNoOldIdentifiers(connection);
            }
        } finally {
            if (container != null) {
                container.stop();
            }
        }
    }

    private static void assertSchemaAndSeed(Connection connection) throws SQLException {
        assertEquals(
                194,
                count(connection, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()"),
                "193 张业务表 + flyway_schema_history");
        assertEquals(
                193,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                + "AND table_name LIKE 'breeze!_%' ESCAPE '!'"));
        assertEquals(
                0,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                + "AND table_name LIKE 'li!_%' ESCAPE '!'"));

        assertEquals(6, count(connection, "SELECT COUNT(*) FROM breeze_verification_source"));
        assertEquals(3, count(connection, "SELECT COUNT(*) FROM breeze_verification_source WHERE type = 'RESOURCE'"));
        assertEquals(3, count(connection, "SELECT COUNT(*) FROM breeze_verification_source WHERE type = 'SLIDER'"));
        assertEquals(
                1,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                + "AND table_name = 'breeze_wechat_order_sync'"));
        assertEquals(
                1,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() "
                                + "AND table_name = 'breeze_wechat_order_sync_log'"));
        assertEquals(
                1,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
                                + "AND table_name = 'breeze_notice_message' AND column_name = 'notice_node'"));
        assertEquals(
                1,
                count(
                        connection,
                        "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() "
                                + "AND table_name = 'breeze_notice_message' AND column_name = 'email_content'"));
        String baseSetting =
                singleString(connection, "SELECT setting_value FROM breeze_setting WHERE id = 'BASE_SETTING'");
        assertTrue(baseSetting.contains("\"siteName\":\"Breeze\""));
        assertFalse(baseSetting.contains("\"siteName\":\"breeze\""));
        assertTrue(baseSetting.contains("/static/brand/logo-breeze.png"));
        assertTrue(baseSetting.contains("/static/brand/breeze-icon.png"));
    }

    private static void assertMenuDataIsKebabCase(Connection connection, String table, List<String> columns)
            throws SQLException {
        String columnList = columns.stream().map(column -> "`" + column + "`").collect(Collectors.joining(", "));
        int rowCount = 0;
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT " + columnList + " FROM " + table)) {
            while (rows.next()) {
                rowCount++;
                for (int index = 1; index <= columns.size(); index++) {
                    String value = rows.getString(index);
                    if (value != null && containsUppercase(value)) {
                        fail(table + "." + columns.get(index - 1) + " 仍包含 camelCase 值：" + value);
                    }
                }
            }
        }
        assertTrue(rowCount > 0, table + " 应有种子行");
    }

    private static void assertNoOldIdentifiers(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(
                        "SELECT DISTINCT index_name FROM information_schema.statistics WHERE table_schema = DATABASE()")) {
            while (rows.next()) {
                String indexName = rows.getString(1);
                assertFalse(
                        indexName != null && (indexName.startsWith("idx_li_") || indexName.startsWith("uk_li_")),
                        "仍存在旧品牌索引名：" + indexName);
            }
        }
    }

    private static boolean containsUppercase(String value) {
        for (int index = 0; index < value.length(); index++) {
            char ch = value.charAt(index);
            if (ch >= 'A' && ch <= 'Z') {
                return true;
            }
        }
        return false;
    }

    private static long count(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            assertTrue(result.next(), "COUNT 查询应返回一行：" + sql);
            return result.getLong(1);
        }
    }

    private static String singleString(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery(sql)) {
            assertTrue(result.next(), "查询应返回一行：" + sql);
            return result.getString(1);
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
