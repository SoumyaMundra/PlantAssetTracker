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
 * AddMachineServlet.java
 *
 * GET  /addMachine → session check, forward to addMachine.jsp
 * POST /addMachine → read form, build Machine object, call DAO, redirect
 */
public class AddMachineServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private MachineDAO machineDAO;

    @Override
    public void init() throws ServletException {
        machineDAO = new MachineDAO();
    }

    // ── GET — Show the Add Machine form ──────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Session guard — only logged-in admin can access
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("adminUser") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Forward to the form page
        request.getRequestDispatcher("/jsp/addMachine.jsp")
               .forward(request, response);
    }

    // ── POST — Process form submission ────────────────────────────────────────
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

        // Step 2 — Read and trim form parameters
        String machineName = request.getParameter("machineName");
        String status      = request.getParameter("status");
        String lastDateStr = request.getParameter("lastMaintenanceDate");
        String nextDateStr = request.getParameter("nextMaintenanceDate");

        // Step 3 — Validate: no field should be empty
        if (machineName == null || machineName.trim().isEmpty()
         || status      == null || status.trim().isEmpty()
         || lastDateStr == null || lastDateStr.trim().isEmpty()
         || nextDateStr == null || nextDateStr.trim().isEmpty()) {

            request.setAttribute("errorMessage", "All fields are required.");
            request.getRequestDispatcher("/jsp/addMachine.jsp")
                   .forward(request, response);
            return;
        }

        // Step 4 — Validate: next date must be after last date
        Date lastDate = Date.valueOf(lastDateStr.trim());
        Date nextDate = Date.valueOf(nextDateStr.trim());

        if (nextDate.before(lastDate)) {
            request.setAttribute("errorMessage",
                    "Next maintenance date must be after last maintenance date.");
            request.getRequestDispatcher("/jsp/addMachine.jsp")
                   .forward(request, response);
            return;
        }

        // Step 5 — Build Machine object
        Machine machine = new Machine();
        machine.setMachineName(machineName.trim());
        machine.setStatus(status.trim());
        machine.setLastMaintenanceDate(lastDate);
        machine.setNextMaintenanceDate(nextDate);

        // Step 6 — Call DAO to insert into DB
        try {
            boolean success = machineDAO.addMachine(machine);

            if (success) {
                // Pass success message to dashboard
                session.setAttribute("successMessage",
                        "Machine '" + machineName.trim() + "' added successfully!");
                response.sendRedirect(request.getContextPath() + "/dashboard");
            } else {
                request.setAttribute("errorMessage",
                        "Failed to add machine. Please try again.");
                request.getRequestDispatcher("/jsp/addMachine.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage",
                    "Database error while adding machine. Please try again.");
            request.getRequestDispatcher("/jsp/addMachine.jsp")
                   .forward(request, response);
        }
    }
}

/*

---

## 🧠 Flow Diagram
```
GET /addMachine
      ↓
Session valid? NO → /login
      ↓ YES
Forward to addMachine.jsp (pure HTML form)

POST /addMachine
      ↓
Session valid? NO → /login
      ↓ YES
Read: machineName, status, lastDate, nextDate
      ↓
Any field empty?     → back to form with error
nextDate < lastDate? → back to form with error
      ↓
Build Machine object
Call machineDAO.addMachine()
      ↓
Success? → set successMessage in session
         → redirect to /dashboard
Failure? → back to form with error

*/