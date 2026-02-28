package ac.com.in;
import java.sql.Date;

/**
 * Machine.java
 * JavaBean model class — represents one row in the 'machinery' table.
 * Used by DAO to populate data, and by JSP via JSTL to display it.
 */
public class Machine {

    // ── Private fields (match DB column names) ─────────────────────────────
    private int     id;
    private String  machineName;
    private String  status;
    private Date    lastMaintenanceDate;
    private Date    nextMaintenanceDate;
    private boolean atRisk;   // derived — not a DB column

    // ── No-arg constructor (required by JavaBean spec) ──────────────────────
    public Machine() {}

    // ── Full constructor ────────────────────────────────────────────────────
    public Machine(int id, String machineName, String status,
                   Date lastMaintenanceDate, Date nextMaintenanceDate) {
        this.id                  = id;
        this.machineName         = machineName;
        this.status              = status;
        this.lastMaintenanceDate = lastMaintenanceDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        evaluateRisk();
    }

    // ── Risk logic ──────────────────────────────────────────────────────────
    /**
     * At-Risk = next maintenance date is TODAY or within the next 7 days,
     * or already overdue (past due).
     */
    private void evaluateRisk() {
        if (nextMaintenanceDate == null) {
            this.atRisk = false;
            return;
        }
        long now            = System.currentTimeMillis();
        long sevenDaysInMs  = 7L * 24 * 60 * 60 * 1000;
        // at-risk if due date is on or before (today + 7 days)
        this.atRisk = nextMaintenanceDate.getTime() <= (now + sevenDaysInMs);
    }

    // ── Getters ─────────────────────────────────────────────────────────────
    public int     getId()                  { return id; }
    public String  getMachineName()         { return machineName; }
    public String  getStatus()              { return status; }
    public Date    getLastMaintenanceDate() { return lastMaintenanceDate; }
    public Date    getNextMaintenanceDate() { return nextMaintenanceDate; }
    public boolean isAtRisk()               { return atRisk; }

    // ── Setters ─────────────────────────────────────────────────────────────
    public void setId(int id)                    { this.id = id; }
    public void setMachineName(String machineName) { this.machineName = machineName; }
    public void setStatus(String status)           { this.status = status; }

    public void setLastMaintenanceDate(Date lastMaintenanceDate) {
        this.lastMaintenanceDate = lastMaintenanceDate;
    }

    public void setNextMaintenanceDate(Date nextMaintenanceDate) {
        this.nextMaintenanceDate = nextMaintenanceDate;
        evaluateRisk(); // recalculate every time this date is set
    }

    public void setAtRisk(boolean atRisk) { this.atRisk = atRisk; }

    // ── toString for debugging ───────────────────────────────────────────────
    @Override
    public String toString() {
        return "Machine{"
             + "id="          + id
             + ", name='"     + machineName     + '\''
             + ", status='"   + status          + '\''
             + ", nextMaint=" + nextMaintenanceDate
             + ", atRisk="    + atRisk
             + '}';
    }
}
