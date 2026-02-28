<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Machine — Plant Asset Tracker</title>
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
                <a href="${pageContext.request.contextPath}/dashboard">
                    <span class="nav-icon">📊</span> Dashboard
                </a>
            </li>
            <li>
                <a href="${pageContext.request.contextPath}/addMachine" class="active">
                    <span class="nav-icon">➕</span> Add Machine
                </a>
            </li>
        </ul>

        <div class="sidebar-footer">
            <div class="sidebar-user">
                Logged in as
                <strong><%= session.getAttribute("adminUser") %></strong>
            </div>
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
            <h1>Add New Machine</h1>
            <p>Register a new piece of equipment into the system</p>
        </div>

        <!-- Error Message -->
        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-error">
                ❌ <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <!-- ── Add Machine Form ───────────────────────────────── -->
        <div class="form-card">
            <h2>Machine Details</h2>

            <form action="${pageContext.request.contextPath}/addMachine"
                  method="post">

                <!-- Machine Name -->
                <div class="form-group">
                    <label for="machineName">Machine Name</label>
                    <input
                        type="text"
                        id="machineName"
                        name="machineName"
                        placeholder="e.g. CNC Milling Machine"
                        required
                        autofocus
                    />
                </div>

                <!-- Status -->
                <div class="form-group">
                    <label for="status">Status</label>
                    <select id="status" name="status" required>
                        <option value="" disabled selected>
                            -- Select Status --
                        </option>
                        <option value="Operational">Operational</option>
                        <option value="Under Repair">Under Repair</option>
                        <option value="Offline">Offline</option>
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
                            required
                        />
                    </div>
                </div>

                <!-- Form Actions -->
                <div class="form-actions">
                    <button type="submit" class="btn btn-primary">
                        ➕ Add Machine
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

<!-- Date Validation — next date must be after last date -->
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
