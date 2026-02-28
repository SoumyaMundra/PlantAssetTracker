<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, ac.com.in.Machine" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — Plant Asset Tracker</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<div class="app-layout">

    <!-- ── Sidebar ───────────────────────────────────────────── -->
    <aside class="sidebar">
        <div class="sidebar-brand">
            <h2>🏭 Plant Asset Tracker</h2>
            <span>Manufacturing Monitor</span>
        </div>

        <ul class="sidebar-nav">
            <li>
                <a href="${pageContext.request.contextPath}/dashboard" class="active">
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
            <!-- Logout via POST form -->
            <form action="${pageContext.request.contextPath}/dashboard" method="post">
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
            <h1>Equipment Dashboard</h1>
            <p>Monitor and manage all factory machinery</p>
        </div>

        <!-- Success / Error Flash Messages -->
        <%
            String successMsg = (String) session.getAttribute("successMessage");
            String errorMsg   = (String) session.getAttribute("errorMessage");
            if (successMsg != null) {
                session.removeAttribute("successMessage");
            }
            if (errorMsg != null) {
                session.removeAttribute("errorMessage");
            }
        %>
        <% if (successMsg != null) { %>
            <div class="alert alert-success">✅ <%= successMsg %></div>
        <% } %>
        <% if (errorMsg != null) { %>
            <div class="alert alert-error">❌ <%= errorMsg %></div>
        <% } %>

        <!-- ── Stat Cards ─────────────────────────────────────── -->
        <%
   			@SuppressWarnings("unchecked")
   			List<Machine> allMachines    = (List<Machine>) request.getAttribute("allMachines");

  			@SuppressWarnings("unchecked")
   			List<Machine> atRiskMachines = (List<Machine>) request.getAttribute("atRiskMachines");

 			 int totalCount  = allMachines    != null ? allMachines.size()    : 0;
  			 int atRiskCount = atRiskMachines != null ? atRiskMachines.size() : 0;
   			 int safeCount   = totalCount - atRiskCount;
		%>
        <div class="stats-row">
            <div class="stat-card">
                <div class="stat-label">Total Machines</div>
                <div class="stat-value"><%= totalCount %></div>
            </div>
            <div class="stat-card success">
                <div class="stat-label">Operational</div>
                <div class="stat-value"><%= safeCount %></div>
            </div>
            <div class="stat-card danger">
                <div class="stat-label">At-Risk</div>
                <div class="stat-value"><%= atRiskCount %></div>
            </div>
        </div>

        <!-- ── At-Risk Alert Box ──────────────────────────────── -->
        <% if (atRiskCount > 0) { %>
            <div class="alert alert-warning">
                ⚠️ <strong><%= atRiskCount %> machine(s)</strong>
                require urgent attention —
                maintenance is overdue or due within 7 days.
            </div>
        <% } %>

        <!-- ── All Machines Table ─────────────────────────────── -->
        <div class="card">
            <div class="card-header">
                <h2>All Machinery</h2>
                <a href="${pageContext.request.contextPath}/addMachine"
                   class="btn btn-success btn-sm">
                    ➕ Add New Machine
                </a>
            </div>
            <div class="card-body">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>#</th>
                            <th>Machine Name</th>
                            <th>Status</th>
                            <th>Last Maintenance</th>
                            <th>Next Maintenance</th>
                            <th>Risk</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            if (allMachines != null && !allMachines.isEmpty()) {
                                for (Machine m : allMachines) {
                        %>
                        <tr class="<%= m.isAtRisk() ? "at-risk-row" : "" %>">
                            <td><%= m.getId() %></td>
                            <td><strong><%= m.getMachineName() %></strong></td>
                            <td>
                                <%
                                    String st = m.getStatus();
                                    String badgeClass = "badge-offline";
                                    if ("Operational".equalsIgnoreCase(st))   badgeClass = "badge-operational";
                                    else if ("Under Repair".equalsIgnoreCase(st)) badgeClass = "badge-repair";
                                %>
                                <span class="badge <%= badgeClass %>">
                                    <%= m.getStatus() %>
                                </span>
                            </td>
                            <td><%= m.getLastMaintenanceDate() %></td>
                            <td><%= m.getNextMaintenanceDate() %></td>
                            <td>
                                <% if (m.isAtRisk()) { %>
                                    <span class="badge badge-atrisk">⚠ At-Risk</span>
                                <% } else { %>
                                    <span class="badge badge-operational">✔ OK</span>
                                <% } %>
                            </td>
                            <td>
                                <a href="${pageContext.request.contextPath}/updateMaintenance?id=<%= m.getId() %>"
                                   class="btn btn-warning btn-sm">
                                    ✏ Update
                                </a>
                            </td>
                        </tr>
                        <%
                                } // end for
                            } else { // no machines found
                        %>
                        <tr>
                            <td colspan="7" style="text-align:center; color:#999; padding:30px;">
                                No machinery records found.
                                <a href="${pageContext.request.contextPath}/addMachine">Add one now</a>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

    </main>
</div>

</body>
</html>