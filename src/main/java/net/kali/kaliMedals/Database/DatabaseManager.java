package net.kali.kaliMedals.Database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import org.bukkit.Bukkit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class DatabaseManager {
    private KaliMedals plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(KaliMedals plugin) {
        this.plugin = plugin;

        connect();
        createEqMedalsTable();
        createDateTable();
    }

    //===========================//
    //        CONNECTION         //
    //===========================//
    public void connect() {
        DatabaseSettings settings = plugin.getConfigManager().getDatabaseSettings();
        String ssl = settings.ssl ? "true" : "false";

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl("jdbc:mysql://"+ settings.host + ":"+ settings.port + "/"+ settings.database + "?useSSL="+ ssl + "&requireSSL="+ ssl +"&verifyServerCertificate=false");
        config.setUsername(settings.user);
        config.setPassword(settings.password);

        config.setMaximumPoolSize(settings.poolSize);

        config.setPoolName("KaliMedalsPool");
        config.setAutoCommit(true);
        config.setConnectionTimeout(10000);
        config.setIdleTimeout(60000);

        dataSource = new HikariDataSource(config);

        plugin.getLogger().info("Połączono z bazą danych.");
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    //=========================//
    //          TABLES         //
    //=========================//
    public void createEqMedalsTable() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("CREATE TABLE IF NOT EXISTS kalimedals_eqmedals (uuid VARCHAR(36) PRIMARY KEY,id1 VARCHAR(64),id2 VARCHAR(64))")) {

            ps.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void createDateTable() {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("CREATE TABLE IF NOT EXISTS kalimedals_dates (uuid VARCHAR(36) NOT NULL,medal VARCHAR(64) NOT NULL,date DATETIME(0) NOT NULL, PRIMARY KEY (uuid, medal))")) {

            ps.execute();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //=========================//
    //     USABLE FUNCTIONS    //
    //=========================//
    public void loadPlayer(UUID uuid) {
        Map<UUID, PlayerData> cache = plugin.getMedalsManager().getEquippedMedals();

        queryAsync(
                "SELECT id1, id2 FROM kalimedals_eqmedals WHERE uuid = ?",
                rs -> {
                    try {
                        PlayerData data = new PlayerData(
                                rs.getString("id1"),
                                rs.getString("id2")
                        );

                        cache.put(uuid, data);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                uuid.toString()
        );
    }

    public void loadDate(UUID uuid) {
        Map<UUID, Map<String, LocalDateTime>> cache = plugin.getMedalsManager().getMedalsDates();

        Map<String, LocalDateTime> dates = new ConcurrentHashMap<>();

        queryAsync(
                "SELECT medal, date FROM kalimedals_dates WHERE uuid = ?",
                rs -> {
                    try {
                        String id = rs.getString("medal");

                        LocalDateTime date = rs.getObject(
                                "date",
                                LocalDateTime.class
                        );

                        dates.put(id, date);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                uuid.toString()
        );

        cache.put(uuid, dates);
    }

    public void loadMedalsCount() {
        Map<String, Integer> medalsCount = plugin.getMedalsManager().getMedalsCount();

        Map<String, Medal> medals = plugin.getMedals();

        for (String medalID : medals.keySet()) {
            countAsync("""
                SELECT COUNT(*)
                FROM kalimedals_dates
                WHERE medal = ?
                """, medalID).thenAccept(count -> {
                medalsCount.put(medalID, count);
            });
        }
    }

    public void save(UUID uuid) {
        Map<UUID, PlayerData> cache = plugin.getMedalsManager().getEquippedMedals();

        PlayerData data = cache.get(uuid);
        if (data == null) return;

        executeAsync(
                "INSERT INTO kalimedals_eqmedals (uuid, id1, id2) VALUES (?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE id1 = VALUES(id1), id2 = VALUES(id2)",
                uuid.toString(),
                data.id1,
                data.id2
        );
    }

    public void saveDate(UUID uuid, Medal medal) {
        Map<UUID, Map<String, LocalDateTime>> cache = plugin.getMedalsManager().getMedalsDates();

        LocalDateTime date = cache.get(uuid).get(medal.id);
        if (date == null) return;

        executeAsync(
                """
                INSERT INTO kalimedals_dates (uuid, medal, date)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE
                date = VALUES(date)
                """,
                uuid.toString(),
                medal.id,
                date
        );
    }

    public CompletableFuture<Void> removeDateAsync(String uuid, String medalID) {
        return CompletableFuture.runAsync(() -> {
            String sql = """
                DELETE FROM kalimedals_dates
                WHERE uuid = ?
                AND medal = ?
                """;

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid);
                ps.setString(2, medalID);

                ps.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<List<UUID>> getPlayersWithMedal(String medal) {
        List<UUID> uuids = new ArrayList<>();

        return CompletableFuture.runAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT uuid FROM kalimedals_dates WHERE medal = ?")) {

                setParams(ps, medal);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        try {
                            uuids.add(UUID.fromString(rs.getString("uuid")));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).thenApply(ignored -> uuids);
    }

    //=======================//
    //        HELPERS        //
    //=======================//
    public void executeAsync(String sql, Object... params) {
        CompletableFuture.runAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setParams(ps, params);
                ps.executeUpdate();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public void queryAsync(String sql, Consumer<ResultSet> consumer, Object... params) {
        CompletableFuture.runAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setParams(ps, params);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    consumer.accept(rs);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<Integer> countAsync(String sql, Object... params) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                setParams(ps, params);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return 0;
        });
    }

    private void setParams(PreparedStatement ps, Object... params) throws Exception {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    public Connection getConnection() throws Exception {
        return dataSource.getConnection();
    }
}
