/**
 * ABPulse — Analytics Page
 * Advanced data visualizations including response time heatmap,
 * error rate trends, CPU/memory charts, radar comparisons,
 * and uptime leaderboard.
 */
const AnalyticsPage = (() => {
    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="analytics-page" style="animation: page-enter 0.4s ease">
                <div class="section-header">
                    <div>
                        <div class="section-title">Performance Analytics</div>
                        <div class="section-subtitle">Deep dive into infrastructure metrics and trends</div>
                    </div>
                    <div class="filter-tabs" style="margin-bottom:0">
                        <button class="filter-tab active" onclick="AnalyticsPage.changeRange(12, this)">12h</button>
                        <button class="filter-tab" onclick="AnalyticsPage.changeRange(24, this)">24h</button>
                        <button class="filter-tab" onclick="AnalyticsPage.changeRange(48, this)">48h</button>
                    </div>
                </div>

                <!-- Summary Stats -->
                <div class="analytics-summary" id="analytics-summary">
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                    <div class="analytics-stat"><div class="skeleton" style="width:60px;height:32px;margin:0 auto"></div><div class="analytics-stat-label" style="margin-top:8px">Loading...</div></div>
                </div>

                <!-- Charts Row 1: Response Time + Error Rate -->
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Response Time Distribution</div>
                        </div>
                        <div class="chart-container"><canvas id="analytics-response-bar"></canvas></div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Error Rate by Service</div>
                        </div>
                        <div class="chart-container"><canvas id="analytics-error-bar"></canvas></div>
                    </div>
                </div>

                <!-- Charts Row 2: CPU/Memory Trends + Service Radar -->
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">CPU & Memory Usage Trends</div>
                        </div>
                        <div class="chart-container chart-container-lg"><canvas id="analytics-resource-chart"></canvas></div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Service Performance Radar</div>
                        </div>
                        <div class="chart-container chart-container-lg"><canvas id="analytics-radar-chart"></canvas></div>
                    </div>
                </div>

                <!-- Charts Row 3: Traffic Distribution + Throughput -->
                <div class="grid-2">
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Traffic Distribution</div>
                        </div>
                        <div class="chart-container"><canvas id="analytics-traffic-doughnut"></canvas></div>
                    </div>
                    <div class="card">
                        <div class="card-header">
                            <div class="card-title">Throughput Comparison</div>
                        </div>
                        <div class="chart-container"><canvas id="analytics-throughput-bar"></canvas></div>
                    </div>
                </div>

                <!-- Uptime Leaderboard -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">Uptime Leaderboard</div>
                    </div>
                    <div id="uptime-leaderboard"></div>
                </div>
            </div>
        `;

        await loadAnalytics(24);
    }

    let currentHours = 24;

    async function loadAnalytics(hours) {
        currentHours = hours;
        try {
            const [metricsRes, servicesRes] = await Promise.all([
                API.getAggregatedMetrics(hours),
                API.getServices(),
            ]);

            const metrics = metricsRes?.data;
            const services = servicesRes?.data || [];

            if (metrics) {
                renderSummaryStats(metrics);
                renderResponseTimeBar(metrics);
                renderErrorRateBar(metrics);
                renderResourceChart(metrics);
                renderRadarChart(metrics);
                renderTrafficDoughnut(metrics);
                renderThroughputBar(metrics);
            }

            if (services.length > 0) {
                renderUptimeLeaderboard(services);
            }
        } catch (e) {
            console.error('Analytics load error:', e);
        }
    }

    function renderSummaryStats(metrics) {
        const container = document.getElementById('analytics-summary');
        if (!container) return;

        const breakdown = metrics.serviceBreakdown || [];
        const topService = breakdown.sort((a, b) => b.totalRequests - a.totalRequests)[0];

        container.innerHTML = `
            <div class="analytics-stat">
                <div class="analytics-stat-value">${metrics.avgCpuUsage || 0}%</div>
                <div class="analytics-stat-label">Avg CPU Usage</div>
            </div>
            <div class="analytics-stat">
                <div class="analytics-stat-value">${metrics.avgMemoryUsage || 0}%</div>
                <div class="analytics-stat-label">Avg Memory Usage</div>
            </div>
            <div class="analytics-stat">
                <div class="analytics-stat-value">${formatNumber(metrics.totalRequests || 0)}</div>
                <div class="analytics-stat-label">Total Requests</div>
            </div>
            <div class="analytics-stat">
                <div class="analytics-stat-value">${formatNumber(metrics.totalErrors || 0)}</div>
                <div class="analytics-stat-label">Total Errors</div>
            </div>
            <div class="analytics-stat">
                <div class="analytics-stat-value">${metrics.errorRate || 0}%</div>
                <div class="analytics-stat-label">Error Rate</div>
            </div>
            <div class="analytics-stat">
                <div class="analytics-stat-value">${metrics.avgResponseTime || 0}ms</div>
                <div class="analytics-stat-label">Avg Response Time</div>
            </div>
        `;
    }

    function renderResponseTimeBar(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).sort((a, b) => b.avgResponseTime - a.avgResponseTime);
        Charts.createBarChart('analytics-response-bar',
            breakdown.map(s => truncate(s.serviceName, 15)),
            [{ label: 'Avg Response Time (ms)', data: breakdown.map(s => s.avgResponseTime) }],
            { horizontal: true }
        );
    }

    function renderErrorRateBar(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).map(s => ({
            ...s,
            errorRate: s.totalRequests > 0 ? Math.round(s.totalErrors / s.totalRequests * 10000) / 100 : 0,
        })).sort((a, b) => b.errorRate - a.errorRate);

        Charts.createBarChart('analytics-error-bar',
            breakdown.map(s => truncate(s.serviceName, 15)),
            [{ label: 'Error Rate (%)', data: breakdown.map(s => s.errorRate), colors: breakdown.map(s => s.errorRate > 3 ? '#ef4444cc' : s.errorRate > 1 ? '#f59e0bcc' : '#10b981cc') }]
        );
    }

    function renderResourceChart(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).sort((a, b) => a.serviceName.localeCompare(b.serviceName));
        const labels = breakdown.map(s => truncate(s.serviceName, 12));

        Charts.createBarChart('analytics-resource-chart', labels, [
            { label: 'CPU %', data: breakdown.map(s => s.avgCpu), colors: breakdown.map(() => '#06b6d4aa'), borderColor: breakdown.map(() => '#06b6d4') },
            { label: 'Memory %', data: breakdown.map(s => s.avgMemory), colors: breakdown.map(() => '#8b5cf6aa'), borderColor: breakdown.map(() => '#8b5cf6') },
        ]);
    }

    function renderRadarChart(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).slice(0, 5);
        if (breakdown.length === 0) return;

        // Normalize metrics to 0-100 scale for radar
        const maxRT = Math.max(...breakdown.map(s => s.avgResponseTime)) || 1;
        const maxReq = Math.max(...breakdown.map(s => s.totalRequests)) || 1;
        const maxErr = Math.max(...breakdown.map(s => s.totalErrors)) || 1;

        const labels = ['Response Time', 'CPU Usage', 'Memory Usage', 'Request Volume', 'Reliability'];

        const datasets = breakdown.slice(0, 3).map(s => ({
            label: truncate(s.serviceName, 20),
            data: [
                Math.round((1 - s.avgResponseTime / maxRT) * 100),
                Math.round((100 - s.avgCpu)),
                Math.round((100 - s.avgMemory)),
                Math.round((s.totalRequests / maxReq) * 100),
                Math.round((1 - (s.totalErrors / (s.totalRequests || 1))) * 100),
            ],
        }));

        Charts.createRadarChart('analytics-radar-chart', labels, datasets);
    }

    function renderTrafficDoughnut(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).sort((a, b) => b.totalRequests - a.totalRequests);
        Charts.createDoughnutChart('analytics-traffic-doughnut',
            breakdown.map(s => truncate(s.serviceName, 18)),
            breakdown.map(s => s.totalRequests),
            { colors: ['#06b6d4', '#8b5cf6', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#ec4899', '#14b8a6', '#f97316', '#6366f1'], cutout: '60%' }
        );
    }

    function renderThroughputBar(metrics) {
        const breakdown = (metrics.serviceBreakdown || []).sort((a, b) => b.totalRequests - a.totalRequests);
        Charts.createBarChart('analytics-throughput-bar',
            breakdown.map(s => truncate(s.serviceName, 12)),
            [{ label: 'Request Volume', data: breakdown.map(s => s.totalRequests) }]
        );
    }

    function renderUptimeLeaderboard(services) {
        const container = document.getElementById('uptime-leaderboard');
        if (!container) return;

        const sorted = [...services].sort((a, b) => (b.uptimePercentage || 0) - (a.uptimePercentage || 0));

        container.innerHTML = sorted.map((svc, i) => {
            const rankClass = i === 0 ? 'gold' : i === 1 ? 'silver' : i === 2 ? 'bronze' : '';
            const uptime = svc.uptimePercentage || 0;
            const barColor = uptime >= 99.9 ? 'green' : uptime >= 99 ? 'cyan' : uptime >= 95 ? 'amber' : 'red';

            return `
                <div class="leaderboard-item">
                    <div class="leaderboard-rank ${rankClass}">${i + 1}</div>
                    <div class="leaderboard-info">
                        <div class="leaderboard-name">${svc.name}</div>
                        <div class="leaderboard-detail">${svc.type} · ${svc.environment}</div>
                        <div class="progress-bar" style="margin-top:6px;width:200px">
                            <div class="progress-fill ${barColor}" style="width:${uptime}%"></div>
                        </div>
                    </div>
                    <div class="leaderboard-value" style="color:${uptime >= 99 ? 'var(--status-up)' : uptime >= 95 ? 'var(--status-degraded)' : 'var(--status-down)'}">
                        ${uptime.toFixed(2)}%
                    </div>
                </div>
            `;
        }).join('');
    }

    function changeRange(hours, btn) {
        document.querySelectorAll('.analytics-page .filter-tab').forEach(t => t.classList.remove('active'));
        if (btn) btn.classList.add('active');
        loadAnalytics(hours);
    }

    function formatNumber(num) {
        if (num >= 1000000) return (num / 1000000).toFixed(1) + 'M';
        if (num >= 1000) return (num / 1000).toFixed(1) + 'K';
        return num.toString();
    }

    function truncate(str, len) {
        return str && str.length > len ? str.substring(0, len) + '…' : str;
    }

    return { render, changeRange };
})();
