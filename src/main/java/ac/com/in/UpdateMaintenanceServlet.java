package ac.com.in;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;



/**
 * UpdateMaintenanceServlet.java
 *
 * GET  /updateMaintenance?id=X  → fetch machine by ID, pre-fill form
 * POST /updateMaintenance       → read updated values, call DAO, redirect
 */
public class UpdateMaintenanceServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MachineDAO machineDAO;

    @Override
    public void init() throws ServletException {
        machineDAO = new MachineDAO();
    }

    // ── GET — Load existing machine data into the update form ─────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1 — Session guard
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Step 2 — Read machine ID from URL parameter
        String idParam = request.getParameter("id");

        // Step 3 — Validate ID is present and numeric
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            // Not a valid number — send back to dashboard
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Step 4 — Fetch machine from DB
        try {
            Machine machine = machineDAO.getMachineById(id);

            if (machine == null) {
                // Machine not found — back to dashboard
                session.setAttribute("errorMessage",
                        "Machine with ID " + id + " not found.");
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }

            // Step 5 — Set machine as request attribute for JSP
            request.setAttribute("machine", machine);

            // Step 6 — Forward to update form
            request.getRequestDispatcher("/jsp/updateMaintenance.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMessage",
                    "Database error while fetching machine details.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }

    // ── POST — Save updated maintenance data ──────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1 — Session guard
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Step 2 — Read form parameters
        String idParam     = request.getParameter("id");
        String status      = request.getParameter("status");
        String lastDateStr = request.getParameter("lastMaintenanceDate");
        String nextDateStr = request.getParameter("nextMaintenanceDate");

        // Step 3 — Validate all fields present
        if (idParam     == null || idParam.trim().isEmpty()
         || status      == null || status.trim().isEmpty()
         || lastDateStr == null || lastDateStr.trim().isEmpty()
         || nextDateStr == null || nextDateStr.trim().isEmpty()) {

            request.setAttribute("errorMessage", "All fields are required.");
            request.getRequestDispatcher("/jsp/updateMaintenance.jsp")
                   .forward(request, response);
            return;
        }

        // Step 4 — Parse ID safely
        int id;
        try {
            id = Integer.parseInt(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Step 5 — Parse dates
        Date lastDate = Date.valueOf(lastDateStr.trim());
        Date nextDate = Date.valueOf(nextDateStr.trim());

        // Step 6 — Validate date order
        if (nextDate.before(lastDate)) {
            // Need to re-fetch machine to re-populate form
            try {
                Machine machine = machineDAO.getMachineById(id);
                request.setAttribute("machine", machine);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            request.setAttribute("errorMessage",
                    "Next maintenance date must be after last maintenance date.");
            request.getRequestDispatcher("/jsp/updateMaintenance.jsp")
                   .forward(request, response);
            return;
        }

        // Step 7 — Call DAO to update DB
        try {
            boolean success = machineDAO.updateMaintenance(
                                  id, lastDate, nextDate, status.trim());

            if (success) {
                session.setAttribute("successMessage",
                        "Machine ID " + id + " updated successfully!");
                response.sendRedirect(request.getContextPath() + "/dashboard");
            } else {
                request.setAttribute("errorMessage",
                        "Update failed. Machine not found or no changes made.");
                request.getRequestDispatcher("/jsp/updateMaintenance.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage",
                    "Database error while updating. Please try again.");
            request.getRequestDispatcher("/jsp/updateMaintenance.jsp")
                   .forward(request, response);
        }
    }
}
/*

---

## 🧠 Flow Diagram
```
GET /updateMaintenance?id=3
        ↓
Session valid? NO → /login
        ↓ YES
Parse id from URL
        ↓
id missing or not a number? → /dashboard
        ↓
machineDAO.getMachineById(id)
        ↓
Machine found? NO  → session error → /dashboard
               YES → set as request attribute
                   → forward to updateMaintenance.jsp
                     (form pre-filled via ${machine.machineName} etc.)

POST /updateMaintenance
        ↓
Session valid? NO → /login
        ↓ YES
Read: id, status, lastDate, nextDate
        ↓
Any field empty?     → back to form with error
nextDate < lastDate? → re-fetch machine, back to form with error
        ↓
machineDAO.updateMaintenance(id, lastDate, nextDate, status)
        ↓
Success? → session successMessage → /dashboard
Failure? → back to form with error
*/