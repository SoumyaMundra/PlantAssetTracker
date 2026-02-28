package ac.com.in;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * MachineDAO.java
 * Data Access Object — handles ALL database operations
 * for the machinery table. Servlets call these methods only.
 * No SQL lives outside this class.
 */
public class MachineDAO {

    // ── SQL Queries as constants (easy to maintain) ──────────────────────────

    private static final String SQL_GET_ALL =
            "SELECT id, machine_name, status, "
          + "last_maintenance_date, next_maintenance_date "
          + "FROM machinery ORDER BY id ASC";

    private static final String SQL_GET_AT_RISK =
            "SELECT id, machine_name, status, "
          + "last_maintenance_date, next_maintenance_date "
          + "FROM machinery "
          + "WHERE next_maintenance_date <= DATE_ADD(CURDATE(), INTERVAL 7 DAY) "
          + "ORDER BY next_maintenance_date ASC";

    private static final String SQL_GET_BY_ID =
            "SELECT id, machine_name, status, "
          + "last_maintenance_date, next_maintenance_date "
          + "FROM machinery WHERE id = ?";

    private static final String SQL_ADD =
            "INSERT INTO machinery "
          + "(machine_name, status, last_maintenance_date, next_maintenance_date) "
          + "VALUES (?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE machinery "
          + "SET last_maintenance_date = ?, next_maintenance_date = ?, status = ? "
          + "WHERE id = ?";

    private static final String SQL_VALIDATE_ADMIN =
            "SELECT id FROM admin_users "
          + "WHERE username = ? AND password = ?";

    // ── 1. Get All Machines ──────────────────────────────────────────────────

    /**
     * Fetches every machine record from the DB.
     * Returns an empty list (never null) if nothing found.
     */
    public List<Machine> getAllMachines() throws SQLException {

        List<Machine> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_GET_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── 2. Get At-Risk Machines ──────────────────────────────────────────────

    /**
     * Fetches machines whose next maintenance date is
     * within 7 days from today OR already overdue.
     */
    public List<Machine> getAtRiskMachines() throws SQLException {

        List<Machine> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_GET_AT_RISK);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ── 3. Get Single Machine By ID ──────────────────────────────────────────

    /**
     * Fetches one machine by its primary key.
     * Returns null if no record found.
     */
    public Machine getMachineById(int id) throws SQLException {

        Machine machine = null;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_GET_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    machine = mapRow(rs);
                }
            }
        }
        return machine;
    }

    // ── 4. Add New Machine ───────────────────────────────────────────────────

    /**
     * Inserts a new machinery record into the database.
     * Returns true if insert was successful.
     */
    public boolean addMachine(Machine machine) throws SQLException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ADD)) {

            ps.setString(1, machine.getMachineName());
            ps.setString(2, machine.getStatus());
            ps.setDate(3,   machine.getLastMaintenanceDate());
            ps.setDate(4,   machine.getNextMaintenanceDate());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // ── 5. Update Maintenance Dates ──────────────────────────────────────────

    /**
     * Updates the maintenance dates and status for an existing machine.
     * Returns true if update was successful.
     */
    public boolean updateMaintenance(int id,
                                     Date lastDate,
                                     Date nextDate,
                                     String status) throws SQLException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE)) {

            ps.setDate(1,   lastDate);
            ps.setDate(2,   nextDate);
            ps.setString(3, status);
            ps.setInt(4,    id);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }

    // ── 6. Validate Admin Login ──────────────────────────────────────────────

    /**
     * Checks username and password against admin_users table.
     * Returns true if credentials are valid.
     */
    public boolean validateAdmin(String username, String password) throws SQLException {

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_VALIDATE_ADMIN)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if a matching row exists
            }
        }
    }

    // ── Private Helper — Map ResultSet Row to Machine Object ─────────────────

    /**
     * Converts one ResultSet row into a Machine object.
     * Centralised here so all query methods use identical mapping.
     */
    private Machine mapRow(ResultSet rs) throws SQLException {
        return new Machine(
            rs.getInt("id"),
            rs.getString("machine_name"),
            rs.getString("status"),
            rs.getDate("last_maintenance_date"),
            rs.getDate("next_maintenance_date")
        );
    }
}