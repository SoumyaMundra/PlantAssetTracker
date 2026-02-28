package ac.com.in;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * LoginServlet.java
 * 
 * GET  /login  → forwards user to login.jsp
 * POST /login  → validates credentials, creates session, redirects to dashboard
 *
 * URL mapping is defined in web.xml — no @WebServlet annotation needed
 * but included here as a reference comment.
 */
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // ── DAO instance ─────────────────────────────────────────────────────────
    private MachineDAO machineDAO;

    @Override
    public void init() throws ServletException {
        // Called once when servlet is first loaded by Tomcat
        machineDAO = new MachineDAO();
    }

    // ── GET — Show the login page ─────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // If admin is already logged in, send straight to dashboard
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("adminUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        // Check for "rememberedUser" cookie — pre-fill username if found
        String rememberedUser = "";
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("rememberedUser".equals(cookie.getName())) {
                    rememberedUser = cookie.getValue();
                    break;
                }
            }
        }

        // Pass remembered username to JSP
        request.setAttribute("rememberedUser", rememberedUser);

        // Forward to login.jsp
        request.getRequestDispatcher("/jsp/login.jsp")
               .forward(request, response);
    }

    // ── POST — Process login form submission ──────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1 — Read form fields
        String username   = request.getParameter("username");
        String password   = request.getParameter("password");
        String rememberMe = request.getParameter("rememberMe"); // checkbox

        // Step 2 — Basic null/empty check
        if (username == null || username.trim().isEmpty()
         || password == null || password.trim().isEmpty()) {

            request.setAttribute("errorMessage", "Username and password are required.");
            request.getRequestDispatcher("/jsp/login.jsp")
                   .forward(request, response);
            return;
        }

        // Step 3 — Validate credentials against DB
        try {
            boolean isValid = machineDAO.validateAdmin(
                                  username.trim(), password.trim());

            if (isValid) {

                // Step 4a — Create a new session (invalidate old one first)
                HttpSession oldSession = request.getSession(false);
                if (oldSession != null) {
                    oldSession.invalidate(); // prevent session fixation
                }

                HttpSession session = request.getSession(true);
                session.setAttribute("adminUser", username.trim());
                session.setMaxInactiveInterval(30 * 60); // 30 minutes

                // Step 4b — Handle "Remember Me" cookie
                if ("on".equals(rememberMe)) {
                    // Set cookie for 7 days
                    Cookie rememberCookie = new Cookie("rememberedUser",
                                                        username.trim());
                    rememberCookie.setMaxAge(7 * 24 * 60 * 60);
                    rememberCookie.setHttpOnly(true); // not accessible via JS
                    rememberCookie.setPath(request.getContextPath());
                    response.addCookie(rememberCookie);
                } else {
                    // Remove cookie if "Remember Me" unchecked
                    Cookie clearCookie = new Cookie("rememberedUser", "");
                    clearCookie.setMaxAge(0); // delete immediately
                    clearCookie.setPath(request.getContextPath());
                    response.addCookie(clearCookie);
                }

                // Step 5 — Redirect to dashboard
                response.sendRedirect(request.getContextPath() + "/dashboard");

            } else {

                // Invalid credentials — back to login with error
                request.setAttribute("errorMessage",
                        "Invalid username or password. Please try again.");
                request.setAttribute("rememberedUser", username.trim());
                request.getRequestDispatcher("/jsp/login.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {
            // DB error — show friendly message, log real error
            e.printStackTrace(); // In production use a Logger
            request.setAttribute("errorMessage",
                    "Database error. Please contact the administrator.");
            request.getRequestDispatcher("/jsp/login.jsp")
                   .forward(request, response);
        }
    }
}


/*

###  What This Servlet Does Step by Step

### `doGet()` flow:

User visits /login
     ↓
Already logged in? → redirect to /dashboard
     ↓
Check for "rememberedUser" cookie → pre-fill username field
     ↓
Forward to login.jsp


### `doPost()` flow:

Admin submits login form
     ↓
Empty fields? → back to login.jsp with error
     ↓
Call machineDAO.validateAdmin(username, password)
     ↓
Valid? → invalidate old session (security)
       → create new session
       → store "adminUser" in session
       → handle Remember Me cookie
       → redirect to /dashboard
     ↓
Invalid? → back to login.jsp with error message """			*/
