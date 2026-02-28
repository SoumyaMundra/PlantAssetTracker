package ac.com.in;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;



/**
 * DashboardServlet.java
 *
 * GET  /dashboard → checks session, loads machine data, forwards to dashboard.jsp
 * POST /dashboard → handles logout request
 */
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MachineDAO machineDAO;

    @Override
    public void init() throws ServletException {
        machineDAO = new MachineDAO();
    }

    // ── GET — Load and display dashboard ─────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1 — Session guard: block unauthorized access
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Step 2 — Fetch data from DB via DAO
        try {
            List<Machine> allMachines    = machineDAO.getAllMachines();
            List<Machine> atRiskMachines = machineDAO.getAtRiskMachines();

            // Step 3 — Set as request attributes for JSP to read
            request.setAttribute("allMachines",    allMachines);
            request.setAttribute("atRiskMachines", atRiskMachines);
            request.setAttribute("totalCount",     allMachines.size());
            request.setAttribute("atRiskCount",    atRiskMachines.size());

            // Step 4 — Forward to dashboard.jsp
            request.getRequestDispatcher("/jsp/dashboard.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage",
                    "Failed to load machine data. Please try again.");
            request.getRequestDispatcher("/jsp/dashboard.jsp")
                   .forward(request, response);
        }
    }

    // ── POST — Handle logout ──────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Invalidate session on logout
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        // Redirect to login page
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
/*
###🧠 Flow Diagram
User hits /dashboard
        ↓
Session exists + adminUser set?
   NO  → redirect to /login
   YES ↓
Fetch allMachines from DB
Fetch atRiskMachines from DB
Set as request attributes
        ↓
Forward to dashboard.jsp
(JSP only reads ${allMachines} — no logic there)
*/
