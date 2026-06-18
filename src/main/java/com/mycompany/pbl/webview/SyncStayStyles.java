package com.mycompany.pbl.webview;

public final class SyncStayStyles {
    private SyncStayStyles() {
    }

    public static String css() {
        return CSS;
    }

    public static String styleTag() {
        return "<style>\n" + CSS + "\n</style>";
    }

    private static final String CSS = """
            @import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;600;700&display=swap');

            :root,
            html[data-theme="dark"] {
              --primary: #9B8CFF;
              --secondary: #6EDDD6;
              --bg: #12101C;
              --card: #1C1A2B;
              --text: #ECEAF8;
              --muted: #A9A5C0;
              --success: #34d399;
              --danger: #f87171;
              --border: #28253D;
              --btn-secondary-bg: #28253D;
              --alert-error-bg: #3a1f28;
              --alert-success-bg: #143028;
              --badge-bg: #28253D;
              --step-bg: #28253D;
              --input-bg: #28253D;
            }

            html[data-theme="light"] {
              --primary: #9B8CFF;
              --secondary: #6EDDD6;
              --bg: #E8E3F4;
              --card: #F0ECF8;
              --text: #3D3A5C;
              --muted: #6b6785;
              --success: #16a34a;
              --danger: #dc2626;
              --border: #D8D2E8;
              --btn-secondary-bg: #E2DCF2;
              --alert-error-bg: #F5E8EA;
              --alert-success-bg: #E5F5EC;
              --badge-bg: #E2DCF2;
              --step-bg: #E2DCF2;
              --input-bg: #FAF8FD;
              background-color: var(--bg);
            }

            html[data-theme="light"] body {
              background: var(--bg);
              color: var(--text);
            }

            html[data-theme="light"] .card {
              box-shadow: 0 2px 8px rgba(61, 58, 92, 0.06);
              border-color: var(--border);
            }

            html[data-theme="light"] .app-header,
            html[data-theme="light"] .bottom-nav {
              background: var(--card);
              border-color: var(--border);
            }

            html[data-theme="light"] input,
            html[data-theme="light"] select,
            html[data-theme="light"] textarea {
              background: var(--input-bg);
              border-color: var(--border);
              color: var(--text);
            }

            html[data-theme="light"] .field-readonly {
              background: #E2DCF2;
              color: var(--muted);
            }

            html[data-theme="light"] .badge-pending {
              background: #FEF3C7;
              color: #92400E;
            }

            html[data-theme="light"] .map-results li {
              background: #F5F2FA;
            }

            html[data-theme="light"] .auth-page,
            html[data-theme="light"] .splash-page {
              background: var(--bg);
            }

            html[data-theme="light"] h3,
            html[data-theme="light"] .form-section-title {
              color: var(--text);
            }

            html[data-theme="light"] .map-hint,
            html[data-theme="light"] .map-status,
            html[data-theme="light"] .skill-hint,
            html[data-theme="light"] .empty-state {
              color: var(--muted);
            }

            html[data-theme="light"] .tabs a {
              background: #E2DCF2;
              color: var(--text);
            }

            html[data-theme="light"] .tabs a.active {
              background: var(--primary);
              color: #fff;
            }

            * { box-sizing: border-box; }

            body {
              margin: 0;
              font-family: 'Plus Jakarta Sans', system-ui, sans-serif;
              background: var(--bg);
              color: var(--text);
              min-height: 100vh;
            }

            a { color: var(--primary); text-decoration: none; }
            a:hover { text-decoration: underline; }

            .muted { color: var(--muted); }

            .empty-state {
              color: var(--muted);
              font-size: 0.9rem;
              margin: 0.35rem 0 1.25rem;
            }

            .hint-text {
              color: var(--muted);
              font-size: 0.875rem;
              line-height: 1.5;
            }

            .app-header {
              background: var(--card);
              padding: 1rem 1.5rem;
              display: flex;
              justify-content: space-between;
              align-items: center;
              border-bottom: 1px solid var(--border);
              gap: 0.75rem;
              flex-wrap: wrap;
            }

            .header-actions {
              display: flex;
              align-items: center;
              gap: 0.5rem;
              flex-wrap: wrap;
            }

            .logo { font-size: 1.4rem; font-weight: 700; color: var(--primary); display: flex; flex-wrap: wrap; align-items: baseline; gap: 0.35rem; line-height: 1.3; }
            .logo-role { color: var(--muted); font-weight: 600; font-size: 0.82rem; }
            .logo-user { color: var(--secondary); font-weight: 600; font-size: 0.82rem; }
            .logo-user::before { content: "·"; margin-right: 0.35rem; color: var(--muted); font-weight: 400; }
            .logo-page { color: var(--text); font-weight: 600; font-size: 0.95rem; }
            .logo-page::before { content: "·"; margin-right: 0.35rem; color: var(--muted); font-weight: 400; }
            .logo span { color: var(--muted); font-weight: 400; font-size: 0.85rem; }

            .container { max-width: 960px; margin: 0 auto; padding: 1.5rem; }

            .card {
              background: var(--card);
              border-radius: 18px;
              padding: 1.25rem;
              margin-bottom: 1rem;
              border: 1px solid var(--border);
              box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
            }

            .btn {
              display: inline-block;
              padding: 0.65rem 1.2rem;
              border-radius: 12px;
              border: none;
              cursor: pointer;
              font-size: 0.95rem;
              font-weight: 600;
              text-decoration: none;
              text-align: center;
            }

            .btn-primary { background: var(--primary); color: #fff; }
            .btn-secondary { background: var(--btn-secondary-bg); color: var(--text); }
            .btn-danger { background: var(--danger); color: #fff; }
            .btn-block { width: 100%; display: block; margin-top: 0.5rem; }

            input, select, textarea {
              width: 100%;
              padding: 0.65rem;
              margin: 0.35rem 0 0.75rem;
              border-radius: 12px;
              border: 1px solid var(--border);
              background: var(--input-bg);
              color: var(--text);
            }

            input[type="checkbox"],
            input[type="radio"] {
              width: auto;
              margin: 0;
              padding: 0;
              accent-color: var(--primary);
              flex-shrink: 0;
            }

            label { font-size: 0.85rem; color: var(--muted); display: block; }

            table { width: 100%; border-collapse: collapse; margin: 0.5rem 0 1rem; }
            th, td {
              text-align: left;
              padding: 0.55rem 0.65rem;
              border-bottom: 1px solid var(--border);
              font-size: 0.9rem;
            }
            th { color: var(--muted); font-weight: 600; }

            .profile-form .form-section {
              margin-bottom: 1.5rem;
              padding-bottom: 1.25rem;
              border-bottom: 1px solid var(--border);
            }

            .profile-form .form-section:last-of-type {
              border-bottom: none;
              margin-bottom: 0;
              padding-bottom: 0;
            }

            .form-section-title {
              margin: 0 0 1rem;
              color: var(--primary);
              font-size: 1.05rem;
            }

            .form-grid-2 {
              display: grid;
              grid-template-columns: 1fr 1fr;
              gap: 0 1rem;
            }

            .field-readonly {
              padding: 0.65rem;
              margin: 0.35rem 0 0.75rem;
              border-radius: 12px;
              border: 1px solid var(--border);
              background: var(--btn-secondary-bg);
              color: var(--muted);
              font-size: 0.95rem;
            }

            .skill-section-title {
              margin: 0 0 0.35rem;
              color: var(--primary);
              font-size: 1rem;
            }

            .skill-hint,
            .skill-category {
              margin: 0 0 0.5rem;
              font-size: 0.82rem;
              color: var(--muted);
            }

            .skill-category {
              font-weight: 600;
              color: var(--text);
              margin-top: 0.75rem;
            }

            .skill-checkbox-grid {
              display: grid;
              grid-template-columns: repeat(3, minmax(0, 1fr));
              gap: 0.45rem 0.65rem;
              margin-bottom: 0.35rem;
            }

            .skill-check-label {
              display: flex;
              align-items: center;
              gap: 0.4rem;
              font-size: 0.82rem;
              color: var(--text);
              margin: 0;
              cursor: pointer;
              line-height: 1.2;
            }

            .skill-check-label span { min-width: 0; }

            .check-row {
              display: flex;
              flex-wrap: wrap;
              gap: 1rem 1.5rem;
              margin: 0.5rem 0 0.75rem;
            }

            .check-row .inline-check {
              display: inline-flex;
              align-items: center;
              gap: 0.45rem;
              margin: 0;
              color: var(--text);
              font-size: 0.9rem;
              cursor: pointer;
            }

            .amenity-grid {
              display: grid;
              grid-template-columns: repeat(3, minmax(0, 1fr));
              gap: 0.45rem 0.65rem;
              margin: 0.35rem 0 0.75rem;
            }

            .alert { padding: 0.75rem; border-radius: 12px; margin-bottom: 1rem; }
            .alert-error { background: var(--alert-error-bg); color: var(--danger); border: 1px solid var(--border); }
            .alert-success { background: var(--alert-success-bg); color: var(--success); border: 1px solid var(--border); }

            .auth-page {
              min-height: 100vh;
              display: flex;
              align-items: center;
              justify-content: center;
            }

            .auth-card { width: 100%; max-width: 420px; }

            .splash-page {
              min-height: 100vh;
              display: flex;
              align-items: center;
              justify-content: center;
              background: var(--bg);
            }

            .splash-screen { text-align: center; padding: 2rem; }
            .splash-screen .logo { font-size: 2.5rem; margin-bottom: 0.5rem; }

            .splash-loading {
              margin-top: 1.5rem;
              color: var(--muted);
              font-size: 0.95rem;
              animation: splash-pulse 1.2s ease-in-out infinite;
            }

            @keyframes splash-pulse {
              0%, 100% { opacity: 0.45; }
              50% { opacity: 1; }
            }

            .bottom-nav {
              position: fixed;
              bottom: 0;
              left: 0;
              right: 0;
              background: var(--card);
              display: flex;
              justify-content: space-around;
              padding: 0.5rem 0;
              border-top: 1px solid var(--border);
              z-index: 100;
            }

            .bottom-nav a {
              color: var(--muted);
              font-size: 0.78rem;
              text-align: center;
              padding: 0.35rem 0.5rem;
              text-decoration: none;
              flex: 1;
              min-width: 0;
              position: relative;
            }

            .bottom-nav a.active { color: var(--primary); font-weight: 700; }

            .nav-badge {
              display: inline-block;
              min-width: 1rem;
              padding: 0.05rem 0.35rem;
              border-radius: 999px;
              background: var(--danger);
              color: #fff;
              font-size: 0.65rem;
              margin-left: 0.15rem;
            }

            body.has-nav { padding-bottom: 6rem; }

            .tabs { display: flex; gap: 0.5rem; margin-bottom: 1rem; flex-wrap: wrap; }
            .tabs a, .tabs span {
              padding: 0.45rem 0.85rem;
              border-radius: 999px;
              background: var(--btn-secondary-bg);
              color: var(--text);
              text-decoration: none;
              font-size: 0.85rem;
            }
            .tabs a.active { background: var(--primary); color: #fff; }

            .filter-row { display: flex; gap: 0.5rem; margin-bottom: 1rem; flex-wrap: wrap; }

            .inbox-tabs {
              flex-wrap: nowrap;
              overflow-x: auto;
              padding-bottom: 0.25rem;
              -webkit-overflow-scrolling: touch;
            }

            .inbox-tabs a {
              flex: 0 0 auto;
              white-space: nowrap;
            }

            .inbox-item-title { font-weight: 700; margin: 0 0 0.35rem; color: var(--text); }
            .inbox-item-meta { color: var(--muted); font-size: 0.85rem; margin: 0.25rem 0; }
            .inbox-actions { display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem; margin-top: 1rem; }

            .badge {
              display: inline-block;
              padding: 0.2rem 0.55rem;
              border-radius: 999px;
              font-size: 0.75rem;
              background: var(--badge-bg);
              color: var(--text);
            }

            .badge-success { background: var(--alert-success-bg); color: var(--success); }
            .badge-pending { background: var(--badge-bg); color: var(--text); }
            html[data-theme="dark"] .badge-pending { background: #3a3018; color: #fbbf24; }

            .grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 1rem; }

            .stepper { display: flex; gap: 0.5rem; flex-wrap: wrap; margin: 1rem 0; }
            .step {
              flex: 1;
              min-width: 80px;
              text-align: center;
              padding: 0.5rem;
              border-radius: 12px;
              background: var(--step-bg);
              font-size: 0.75rem;
              color: var(--muted);
            }
            .step.done { background: var(--primary); color: #fff; }

            .theme-toggle {
              border: 1px solid var(--border);
              background: var(--btn-secondary-bg);
              color: var(--text);
              border-radius: 999px;
              padding: 0.4rem 0.85rem;
              cursor: pointer;
              font-size: 0.85rem;
              text-decoration: none;
            }

            .theme-toggle:hover { text-decoration: none; opacity: 0.9; }

            .map-search-row {
              display: flex;
              gap: 0.5rem;
              align-items: flex-start;
            }

            .map-search-row input { flex: 1; margin-bottom: 0.75rem; }

            .map-search-row .btn {
              margin: 0.35rem 0 0.75rem;
              white-space: nowrap;
              flex-shrink: 0;
            }

            .map-hint {
              font-size: 0.82rem;
              color: var(--muted);
              margin: -0.25rem 0 0.5rem;
            }

            .map-status {
              font-size: 0.82rem;
              color: var(--muted);
              min-height: 1.25rem;
              margin: 0 0 0.5rem;
            }

            .map-results { list-style: none; padding: 0; margin: 0 0 1rem; max-height: 180px; overflow-y: auto; }
            .map-results li {
              padding: 0.65rem;
              border: 1px solid var(--border);
              border-radius: 12px;
              margin-bottom: 0.5rem;
              cursor: pointer;
              background: var(--card);
              color: var(--text);
            }
            .map-results li:hover { border-color: var(--primary); }

            @media (max-width: 600px) {
              .form-grid-2,
              .skill-checkbox-grid,
              .amenity-grid,
              .grid-2,
              .inbox-actions {
                grid-template-columns: 1fr;
              }
            }
            """;
}
