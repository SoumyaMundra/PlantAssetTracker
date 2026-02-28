<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — Plant Asset Tracker</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="login-page">

<!-- Background -->
<div class="page-bg"></div>

<!-- Floating Particles -->
<div class="particles">
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
    <div class="particle"></div>
</div>

<div class="login-wrapper">

    <!-- Left Panel -->
    <div class="left-panel">
        <div class="brand-badge">🏭 Manufacturing System</div>
        <h1>Plant Asset<br/>Tracker</h1>
        <p>Monitor factory equipment in real-time.
           Track maintenance schedules, identify
           at-risk machinery, and keep your plant
           running at full capacity.</p>

        <div class="features">
            <div class="feature-item">
                <div class="feature-icon">📊</div>
                <div class="feature-text">
                    <strong>Live Dashboard</strong>
                    <span>Real-time equipment status overview</span>
                </div>
            </div>
            <div class="feature-item">
                <div class="feature-icon">⚠️</div>
                <div class="feature-text">
                    <strong>At-Risk Alerts</strong>
                    <span>Auto-detect overdue maintenance</span>
                </div>
            </div>
            <div class="feature-item">
                <div class="feature-icon">🔧</div>
                <div class="feature-text">
                    <strong>Maintenance Tracking</strong>
                    <span>Schedule and update service dates</span>
                </div>
            </div>
            <div class="feature-item">
                <div class="feature-icon">🔒</div>
                <div class="feature-text">
                    <strong>Secure Access</strong>
                    <span>Session-based admin authentication</span>
                </div>
            </div>
        </div>
    </div>

    <!-- Right Panel — Login Card -->
    <div class="right-panel">
        <div class="login-card">

            <div class="card-header">
                <div class="logo-circle">🏭</div>
                <h2>Welcome Back</h2>
                <p>Sign in to your admin account</p>
            </div>

            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-error">
                    ⚠️ <%= request.getAttribute("errorMessage") %>
                </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/login"
                  method="post">

                <div class="form-group">
                    <label for="username">Username</label>
                    <div class="input-wrapper">
                        <input type="text"
                               id="username"
                               name="username"
                               placeholder="Enter your username"
                               value="<%= request.getAttribute("rememberedUser") != null
                                         ? request.getAttribute("rememberedUser") : "" %>"
                               required autofocus />
                        <span class="input-icon">👤</span>
                    </div>
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <div class="input-wrapper">
                        <input type="password"
                               id="password"
                               name="password"
                               placeholder="Enter your password"
                               required />
                        <span class="input-icon">🔑</span>
                    </div>
                </div>

                <div class="form-bottom">
                    <div class="form-check">
                        <input type="checkbox"
                               id="rememberMe"
                               name="rememberMe"
                               <%= request.getAttribute("rememberedUser") != null
                                   ? "checked" : "" %> />
                        <label for="rememberMe">Remember me</label>
                    </div>
                </div>

                <button type="submit" class="btn-login">
                    Sign In →
                </button>

            </form>

            <div class="divider">Admin Access Only</div>
            <div class="card-footer-note">
                Default credentials:
                <span>admin / admin123</span>
            </div>

        </div>
    </div>

</div>

</body>
</html>