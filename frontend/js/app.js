/**
 * ABPulse — Main Application Router & Controller
 * Single Page Application (SPA) router with page management,
 * sidebar navigation, live clock, and global search.
 */
const App = (() => {
    const pages = {
        dashboard: { title: 'Dashboard', subtitle: 'Real-time overview of all services', render: () => DashboardPage.render() },
        services: { title: 'Services', subtitle: 'Manage and monitor infrastructure endpoints', render: () => ServicesPage.render() },
        incidents: { title: 'Incidents', subtitle: 'Track and resolve operational incidents', render: () => IncidentsPage.render() },
        alerts: { title: 'Alerts', subtitle: 'Configure threshold-based alert rules', render: () => AlertsPage.render() },
        teams: { title: 'Teams', subtitle: 'Manage engineering teams and members', render: () => TeamsPage.render() },
        analytics: { title: 'Analytics', subtitle: 'Deep dive into performance metrics', render: () => AnalyticsPage.render() },
    };

    let currentPage = 'dashboard';

    function init() {
        setupNavigation();
        setupSidebarToggle();
        setupClock();
        setupRefreshButton();
        setupSearch();

        // Check authentication on startup
        if (Auth.isAuthenticated()) {
            Auth.hideAuthOverlay();
            Auth.updateUserProfileUI();
            
            // Validate the token against the backend asynchronously
            API.getCurrentUser().then(response => {
                if (response && response.success) {
                    localStorage.setItem('abpulse_user', JSON.stringify({
                        userId: response.data.userId,
                        username: response.data.username,
                        email: response.data.email,
                        role: response.data.role
                    }));
                    Auth.updateUserProfileUI(response.data);
                }
            }).catch(() => {
                // Fetch failure will trigger auth-failed custom event automatically in api.js
            });

            // Route from hash
            const hash = window.location.hash.replace('#', '') || 'dashboard';
            navigate(hash);
        } else {
            Auth.showAuthOverlay();
        }
    }

    function navigate(page) {
        if (!Auth.isAuthenticated()) {
            Auth.showAuthOverlay();
            return;
        }

        if (!pages[page]) page = 'dashboard';
        currentPage = page;

        // Update URL hash
        window.location.hash = page;

        // Update page title and subtitle
        const titleEl = document.getElementById('page-title');
        const subtitleEl = document.getElementById('page-subtitle');
        if (titleEl) titleEl.textContent = pages[page].title;
        if (subtitleEl) subtitleEl.textContent = pages[page].subtitle;

        // Update document title
        document.title = `${pages[page].title} — ABPulse`;

        // Update active nav
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.toggle('active', item.dataset.page === page);
        });

        // Destroy existing charts to prevent memory leaks
        Charts.destroyAll();

        // Render page
        pages[page].render();

        // Close mobile sidebar
        document.getElementById('sidebar')?.classList.remove('open');
    }

    function setupNavigation() {
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                navigate(item.dataset.page);
            });
        });

        window.addEventListener('hashchange', () => {
            const hash = window.location.hash.replace('#', '') || 'dashboard';
            if (hash !== currentPage) navigate(hash);
        });
    }

    function setupSidebarToggle() {
        const toggle = document.getElementById('sidebar-toggle');
        const sidebar = document.getElementById('sidebar');
        if (toggle && sidebar) {
            toggle.addEventListener('click', () => sidebar.classList.toggle('open'));
        }
    }

    function setupClock() {
        function updateClock() {
            const el = document.getElementById('current-time');
            if (el) {
                const now = new Date();
                el.textContent = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
            }
        }
        updateClock();
        setInterval(updateClock, 1000);
    }

    function setupRefreshButton() {
        const btn = document.getElementById('refresh-btn');
        if (btn) {
            btn.addEventListener('click', () => {
                btn.classList.add('spinning');
                Charts.destroyAll();
                pages[currentPage].render().then(() => {
                    setTimeout(() => btn.classList.remove('spinning'), 600);
                    Toast.info('Data refreshed');
                }).catch(() => {
                    btn.classList.remove('spinning');
                });
            });
        }
    }

    function setupSearch() {
        const input = document.getElementById('global-search');
        if (input) {
            let debounceTimer;
            input.addEventListener('input', () => {
                clearTimeout(debounceTimer);
                debounceTimer = setTimeout(() => {
                    const query = input.value.trim();
                    if (query.length >= 2) {
                        // Navigate to services page with search
                        navigate('services');
                        API.searchServices(query).then(res => {
                            if (res && res.data) {
                                const grid = document.getElementById('services-grid');
                                if (grid) {
                                    ServicesPage.render();
                                }
                            }
                        });
                    }
                }, 300);
            });
        }
    }

    // Initialize on DOM ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

    return { navigate, getCurrentPage: () => currentPage };
})();
