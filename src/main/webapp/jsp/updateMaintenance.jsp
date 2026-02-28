<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, ac.com.in.Machine" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Update Maintenance — Plant Asset Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%
    // Retrieve machine object set by UpdateMaintenanceServlet
    Machine machine = (Machine) request.getAttribute("machine");
%>

<div class="app-layout">

    <!-- ── Sidebar ───────────────────────────────────────────── -->
    <aside class="sidebar">
        <div class="sidebar-brand">
            <h2>🏭 Plant Asset Tracker</h2>
            <span>Manufacturing Monitor</span>
        </div>

        <ul class="sidebar-nav">
            <li>
                <a href="${pageContext.request.contextPath}/dashboard">
                    <span class="nav-icon">📊</span> Dashboard
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/addMachine">
                    <span class="nav-icon">➕</span> Add Machine
                </a>
            </li>
        </ul>

        <div class="sidebar-footer">
            <div class="sidebar-user">
                Logged in as
                <strong><%= session.getAttribute("adminUser") %></strong>
            </div>
            <form action="${pageContext.request.contextPath}/updateMaintenance"
     				 method="post">
                <button type="submit" class="btn btn-outline btn-sm">
                    🚪 Logout
                </button>
            </form>
        </div>
    </aside>

    <!-- ── Main Content ──────────────────────────────────────── -->
    <main class="main-content">

        <!-- Page Header -->
        <div class="page-header">
            <h1>Update Maintenance</h1>
            <p>Edit maintenance schedule for the selected machine</p>
        </div>

        <!-- Error Message -->
        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-error">
                ❌ <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <!-- At-Risk Warning for this machine -->
        <% if (machine != null && machine.isAtRisk()) { %>
            <div class="alert alert-warning">
                ⚠️ This machine is <strong>At-Risk</strong> —
                maintenance is overdue or due within 7 days.
            </div>
        <% } %>

        <!-- ── Update Form ────────────────────────────────────── -->
        <div class="form-card">
            <h2>
                Edit:
                <%= machine != null ? machine.getMachineName() : "Machine" %>
            </h2>

            <form action="${pageContext.request.contextPath}/updateMaintenance"
                  method="post">

                <!-- Hidden machine ID — passed back to servlet -->
                <input
                    type="hidden"
                    name="id"
                    value="<%= machine != null ? machine.getId() : "" %>"
                />

                <!-- Machine Name — read only, just for display -->
                <div class="form-group">
                    <label>Machine Name</label>
                    <input
                        type="text"
                        value="<%= machine != null ? machine.getMachineName() : "" %>"
                        disabled
                        style="background:#f1f3f4; cursor:not-allowed;"
                    />
                </div>

                <!-- Status -->
                <div class="form-group">
                    <label for="status">Status</label>
                    <select id="status" name="status" required>
                        <option value="Operational"
                            <%= (machine != null &&
                                "Operational".equals(machine.getStatus()))
                                ? "selected" : "" %>>
                            Operational
                        </option>
                        <option value="Under Repair"
                            <%= (machine != null &&
                                "Under Repair".equals(machine.getStatus()))
                                ? "selected" : "" %>>
                            Under Repair
                        </option>
                        <option value="Offline"
                            <%= (machine != null &&
                                "Offline".equals(machine.getStatus()))
                                ? "selected" : "" %>>
                            Offline
                        </option>
                    </select>
                </div>

                <!-- Dates Side by Side -->
                <div class="form-row">
                    <div class="form-group">
                        <label for="lastMaintenanceDate">
                            Last Maintenance Date
                        </label>
                        <input
                            type="date"
                            id="lastMaintenanceDate"
                            name="lastMaintenanceDate"
                            value="<%= machine != null ?
                                machine.getLastMaintenanceDate() : "" %>"
                            required
                        />
                    </div>
                    <div class="form-group">
                        <label for="nextMaintenanceDate">
                            Next Maintenance Date
                        </label>
                        <input
                            type="date"
                            id="nextMaintenanceDate"
                            name="nextMaintenanceDate"
                            value="<%= machine != null ?
                                machine.getNextMaintenanceDate() : "" %>"
                            required
                        />
                    </div>
                </div>

                <!-- Form Actions -->
                <div class="form-actions">
                    <button type="submit" class="btn btn-warning">
                        💾 Save Changes
                    </button>
                    <a href="${pageContext.request.contextPath}/dashboard"
                       class="btn btn-outline">
                        Cancel
                    </a>
                </div>

            </form>
        </div>

    </main>
</div>

<!-- Date Validation -->
<script>
    document.querySelector("form").addEventListener("submit", function(e) {
        var last = document.getElementById("lastMaintenanceDate").value;
        var next = document.getElementById("nextMaintenanceDate").value;
        if (last && next && next <= last) {
            e.preventDefault();
            alert("Next maintenance date must be after last maintenance date.");
        }
    });
</script>

</body>
</html>
