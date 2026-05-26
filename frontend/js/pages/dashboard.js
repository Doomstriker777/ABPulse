/**
 * ABPulse — Dashboard Page
 * Main overview page with KPI cards, service health grid,
 * response time charts, and recent incidents feed.
 */
const DashboardPage = (() => {
    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="dashboard-page" style="animation: page-enter 0.4s ease">
                <!-- KPI Cards -->
                <div class="kpi-grid" id="kpi-grid">
                    ${renderKpiSkeleton()}
                </div>

                <!-- Charts Row -->
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <div>
                                <div class="card-title">Response Time Trends</div>
                                <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">Avg / P95 / P99 over 24 hours</div>
                            </div>
                            <div class="filter-tabs" style="margin-bottom:0">
                                <button class="filter-tab active" onclick="DashboardPage.changeTrendRange(12)">12h</button>
                                <button class="filter-tab" onclick="DashboardPage.changeTrendRange(24)">24h</button>
                            </div>
                        </div>
                        <div class="chart-container"><canvas id="response-time-chart"></canvas></div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <div>
                                <div class="card-title">Service Status Distribution</div>
                                <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">Current status of all services</div>
                            </div>
                        </div>
                        <div class="chart-container" style="height:240px"><canvas id="status-doughnut-chart"></canvas></div>
                    </div>
                </div>

                <!-- Service Health Grid + Recent Incidents -->
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <div>
                                <div class="card-title">Service Health Map</div>
                                <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">Real-time status of all endpoints</div>
                            </div>
                        </div>
                        <div class="health-grid" id="health-grid"></div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <div>
                                <div class="card-title">Active Incidents</div>
                                <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">Incidents requiring attention</div>
                            </div>
                            <button class="btn btn-sm btn-secondary" onclick="App.navigate('incidents')">View All</button>
                        </div>
                        <div id="recent-incidents"></div>
                    </div>
                </div>

                <!-- Request Volume Chart -->
                <div class="card" style="margin-bottom: var(--space-xl)">
                    <div class="card-header">
                        <div>
                            <div class="card-title">Request Volume & Error Rate</div>
                            <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">Traffic and errors over the last 24 hours</div>
                        </div>
                    </div>
                    <div class="chart-container"><canvas id="request-volume-chart"></canvas></div>
                </div>
            </div>
        `;

        await loadDashboardData();
    }

    function renderKpiSkeleton() {
        return Array(6).fill('').map(() => `
            <div class="kpi-card">
                <div class="skeleton" style="width:36px;height:36px;margin-bottom:12px;border-radius:8px"></div>
                <div class="skeleton" style="width:80px;height:12px;margin-bottom:8px"></div>
                <div class="skeleton" style="width:60px;height:28px"></div>
            </div>
        `).join('');
    }

    async function loadDashboardData() {
        try {
            const [overview, trends, incidents] = await Promise.all([
                API.getDashboardOverview(),
                API.getResponseTimeTrends(24),
                API.getActiveIncidents(),
            ]);

            if (overview && overview.data) renderKPIs(overview.data);
            if (overview && overview.data) renderStatusChart(overview.data);
            if (overview && overview.data) renderHealthGrid(overview.data);
            if (trends && trends.data) renderResponseTimeChart(trends.data);
            if (trends && trends.data) renderRequestVolumeChart(trends.data);
            if (incidents && incidents.data) renderRecentIncidents(incidents.data);

            // Update incident badge
            if (incidents && incidents.data) {
                const badge = document.getElementById('incident-badge');
                if (badge && incidents.data.length > 0) {
                    badge.textContent = incidents.data.length;
                    badge.style.display = 'inline';
                }
            }
        } catch (e) {
            console.error('Dashboard load error:', e);
            renderDemoData();
        }
    }

    function renderKPIs(data) {
        const grid = document.getElementById('kpi-grid');
        if (!grid) return;

        grid.innerHTML = `
            <div class="kpi-card cyan">
                <div class="kpi-icon cyan">🖥️</div>
                <div class="kpi-label">Total Services</div>
                <div class="kpi-value">${data.totalServices || 0}</div>
                <div class="kpi-change positive">↑ ${data.servicesUp || 0} operational</div>
            </div>
            <div class="kpi-card green">
                <div class="kpi-icon green">⬆️</div>
                <div class="kpi-label">Uptime</div>
                <div class="kpi-value">${(data.overallUptimePercentage || 0).toFixed(1)}%</div>
                <div class="kpi-change ${data.overallUptimePercentage >= 99 ? 'positive' : 'negative'}">${data.overallUptimePercentage >= 99 ? '✓ Healthy' : '⚠ Below target'}</div>
            </div>
            <div class="kpi-card purple">
                <div class="kpi-icon purple">⚡</div>
                <div class="kpi-label">Avg Response Time</div>
                <div class="kpi-value">${(data.avgResponseTime || 0).toFixed(0)}<span style="font-size:0.9rem;font-weight:500">ms</span></div>
                <div class="kpi-change neutral">Across all services</div>
            </div>
            <div class="kpi-card red">
                <div class="kpi-icon red">🔥</div>
                <div class="kpi-label">Active Incidents</div>
                <div class="kpi-value">${data.activeIncidents || 0}</div>
                <div class="kpi-change ${data.activeIncidents > 0 ? 'negative' : 'positive'}">${data.activeIncidents > 0 ? 'Needs attention' : 'All clear'}</div>
            </div>
            <div class="kpi-card blue">
                <div class="kpi-icon blue">📊</div>
                <div class="kpi-label">Requests (24h)</div>
                <div class="kpi-value">${formatNumber(data.totalRequests24h || 0)}</div>
                <div class="kpi-change neutral">${formatNumber(data.totalErrors24h || 0)} errors</div>
            </div>
            <div class="kpi-card amber">
                <div class="kpi-icon amber">🔔</div>
                <div class="kpi-label">Active Alerts</div>
                <div class="kpi-value">${data.activeAlerts || 0}<span style="font-size:0.85rem;font-weight:500;color:var(--text-tertiary)"> / ${data.totalAlerts || 0}</span></div>
                <div class="kpi-change neutral">Alert rules configured</div>
            </div>
        `;
    }

    function renderStatusChart(data) {
        Charts.createDoughnutChart('status-doughnut-chart',
            ['Up', 'Down', 'Degraded', 'Maintenance'],
            [data.servicesUp || 0, data.servicesDown || 0, data.servicesDegraded || 0, data.servicesMaintenance || 0],
            { colors: ['#10b981', '#ef4444', '#f59e0b', '#6366f1'] }
        );
    }

    function renderHealthGrid(data) {
        const grid = document.getElementById('health-grid');
        if (!grid || !data.servicesByType) return;

        // We'll use the health map API for proper data
        API.getHealthMap().then(res => {
            if (!res || !res.data) return;
            grid.innerHTML = res.data.map(svc => `
                <div class="health-tile ${svc.status.toLowerCase()}" onclick="App.navigate('services')" title="${svc.serviceName}: ${svc.status}">
                    <div style="font-size:1.2rem">${getStatusEmoji(svc.status)}</div>
                    <div class="health-tile-name">${svc.serviceName}</div>
                </div>
            `).join('');
        }).catch(() => {
            grid.innerHTML = '<div class="empty-state"><p>Unable to load health map</p></div>';
        });
    }

    function renderResponseTimeChart(data) {
        if (!data || data.length === 0) return;
        const labels = data.map(d => formatTime(d.timestamp));
        Charts.createLineChart('response-time-chart', labels, [
            { label: 'Avg Response Time', data: data.map(d => d.avgResponseTime), color: '#06b6d4', fill: true },
            { label: 'P95 Latency', data: data.map(d => d.p95ResponseTime), color: '#8b5cf6' },
            { label: 'P99 Latency', data: data.map(d => d.p99ResponseTime), color: '#f59e0b' },
        ]);
    }

    function renderRequestVolumeChart(data) {
        if (!data || data.length === 0) return;
        const labels = data.map(d => formatTime(d.timestamp));
        Charts.createBarChart('request-volume-chart', labels, [
            { label: 'Requests', data: data.map(d => d.totalRequests), colors: data.map(() => '#3b82f6aa'), borderColor: data.map(() => '#3b82f6') },
            { label: 'Errors', data: data.map(d => d.totalErrors), colors: data.map(() => '#ef4444aa'), borderColor: data.map(() => '#ef4444') },
        ]);
    }

    function renderRecentIncidents(incidents) {
        const container = document.getElementById('recent-incidents');
        if (!container) return;

        if (!incidents || incidents.length === 0) {
            container.innerHTML = '<div class="empty-state" style="padding:var(--space-lg)"><p>🎉 No active incidents</p></div>';
            return;
        }

        container.innerHTML = incidents.slice(0, 4).map(inc => `
            <div class="incident-card ${inc.severity.toLowerCase()}" onclick="App.navigate('incidents')">
                <div class="incident-header">
                    <div>
                        <div class="incident-title">${inc.title}</div>
                        <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:2px;">${inc.serviceName}</div>
                    </div>
                    <span class="severity-badge ${inc.severity.toLowerCase()}">${inc.severity}</span>
                </div>
                <div class="incident-footer">
                    <span class="status-badge ${getIncidentStatusClass(inc.status)}">${inc.status}</span>
                    <span>Created ${timeAgo(inc.createdAt)}</span>
                </div>
            </div>
        `).join('');
    }

    function renderDemoData() {
        const grid = document.getElementById('kpi-grid');
        if (grid) {
            grid.innerHTML = `
                <div class="kpi-card cyan"><div class="kpi-icon cyan">🖥️</div><div class="kpi-label">Total Services</div><div class="kpi-value">10</div><div class="kpi-change positive">↑ 8 operational</div></div>
                <div class="kpi-card green"><div class="kpi-icon green">⬆️</div><div class="kpi-label">Uptime</div><div class="kpi-value">99.2%</div><div class="kpi-change positive">✓ Healthy</div></div>
                <div class="kpi-card purple"><div class="kpi-icon purple">⚡</div><div class="kpi-label">Avg Response Time</div><div class="kpi-value">145<span style="font-size:0.9rem;font-weight:500">ms</span></div><div class="kpi-change neutral">Across all services</div></div>
                <div class="kpi-card red"><div class="kpi-icon red">🔥</div><div class="kpi-label">Active Incidents</div><div class="kpi-value">2</div><div class="kpi-change negative">Needs attention</div></div>
                <div class="kpi-card blue"><div class="kpi-icon blue">📊</div><div class="kpi-label">Requests (24h)</div><div class="kpi-value">1.2M</div><div class="kpi-change neutral">3.2K errors</div></div>
                <div class="kpi-card amber"><div class="kpi-icon amber">🔔</div><div class="kpi-label">Active Alerts</div><div class="kpi-value">5<span style="font-size:0.85rem;font-weight:500;color:var(--text-tertiary)"> / 6</span></div><div class="kpi-change neutral">Alert rules configured</div></div>
            `;
        }
    }

    function changeTrendRange(hours) {
        API.getResponseTimeTrends(hours).then(res => {
            if (res && res.data) renderResponseTimeChart(res.data);
        });
    }

    // Helper functions
    function formatNumber(num) {
        if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
        if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
        return num.toString();
    }

    function formatTime(timestamp) {
        if (!timestamp) return '';
        const d = new Date(timestamp);
        return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    }

    function timeAgo(dateStr) {
        if (!dateStr) return '';
        const now = new Date();
        const past = new Date(dateStr);
        const diffMs = now - past;
        const diffMins = Math.floor(diffMs / 60000);
        if (diffMins < 60) return `${diffMins}m ago`;
        const diffHrs = Math.floor(diffMins / 60);
        if (diffHrs < 24) return `${diffHrs}h ago`;
        return `${Math.floor(diffHrs / 24)}d ago`;
    }

    function getStatusEmoji(status) {
        const map = { UP: '🟢', DOWN: '🔴', DEGRADED: '🟡', MAINTENANCE: '🟣', UNKNOWN: '⚪' };
        return map[status] || '⚪';
    }

    function getIncidentStatusClass(status) {
        const map = { OPEN: 'down', INVESTIGATING: 'degraded', IDENTIFIED: 'degraded', MONITORING: 'maintenance', RESOLVED: 'up' };
        return map[status] || 'maintenance';
    }

    return { render, changeTrendRange };
})();
