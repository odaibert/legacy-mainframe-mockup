package com.example.legacy.db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.sql.DataSource;

/**
 * Data access for the ACCOUNTS table.
 *
 * <p>In production this layer is implemented as <b>static SQL via SQLJ</b>:
 * {@code .sqlj} sources are processed by the SQLJ translator and bound to the
 * Db2 subsystem with {@code db2sqljbind}; bind packages are migrated through
 * CA Harvest (SSC). See {@code src/main/sqlj/Account.sqlj} for the original
 * SQLJ form of these statements.</p>
 *
 * <p>For this runnable mockup the same static statements are expressed as JDBC
 * {@link PreparedStatement}s executed through the <b>real IBM Db2 jcc driver</b>
 * against a real Db2 instance. The SQL text matches what the SQLJ clauses emit.</p>
 */
public class AccountDao {

    private static final Logger LOG = Logger.getLogger(AccountDao.class.getName());

    private final DataSource dataSource;

    public AccountDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Idempotent schema bootstrap. Equivalent to a one-time bind/DDL step.
     * Non-fatal: if Db2 is not reachable yet, the mockup keeps running so the
     * other subsystems remain independently usable.
     */
    public void ensureSchema() {
        final String ddl =
                "CREATE TABLE ACCOUNTS ("
                + " ID INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,"
                + " OWNER VARCHAR(60) NOT NULL,"
                + " BALANCE DECIMAL(12,2) NOT NULL)";
        try (Connection c = dataSource.getConnection();
             Statement st = c.createStatement()) {
            st.executeUpdate(ddl);
            LOG.info("ACCOUNTS table created.");
            seed(c);
        } catch (SQLException e) {
            if (e.getErrorCode() == -601) { // -601 = object already exists
                LOG.info("ACCOUNTS table already exists.");
            } else {
                LOG.log(Level.WARNING,
                        "Db2 not ready / schema not created (mockup continues): " + e.getMessage());
            }
        }
    }

    private void seed(Connection c) throws SQLException {
        final String sql = "INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            addSeed(ps, "ACME Corp", "10450.75");
            addSeed(ps, "Globex", "982.10");
            addSeed(ps, "Initech", "57321.00");
            ps.executeBatch();
        }
    }

    private void addSeed(PreparedStatement ps, String owner, String balance) throws SQLException {
        ps.setString(1, owner);
        ps.setBigDecimal(2, new BigDecimal(balance));
        ps.addBatch();
    }

    /** #sql { INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES (:owner, :balance) } */
    public void insert(String owner, BigDecimal balance) throws SQLException {
        final String sql = "INSERT INTO ACCOUNTS (OWNER, BALANCE) VALUES (?, ?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, owner);
            ps.setBigDecimal(2, balance);
            ps.executeUpdate();
        }
    }

    /** #sql CURSOR { SELECT ID, OWNER, BALANCE FROM ACCOUNTS ORDER BY ID } */
    public List<Account> findAll() throws SQLException {
        final String sql = "SELECT ID, OWNER, BALANCE FROM ACCOUNTS ORDER BY ID";
        List<Account> result = new ArrayList<>();
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Account(
                        rs.getLong("ID"),
                        rs.getString("OWNER"),
                        rs.getBigDecimal("BALANCE")));
            }
        }
        return result;
    }
}
