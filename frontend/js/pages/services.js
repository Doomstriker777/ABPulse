/**
 * ABPulse — Services Page
 * Displays all monitored services with filtering, search,
 * and CRUD operations via modals.
 */
const ServicesPage = (() => {
    let allServices = [];
    let currentFilter = 'ALL';

    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="services-page" style="animation: page-enter 0.4s ease">
                <div class="section-header">
                    <div>
                        <div class="section-title">Monitored Services</div>
                        <div class="section-subtitle">Manage and monitor all your infrastructure endpoints</div>
                    </div>
                    <button class="btn btn-primary" onclick="ServicesPage.openCreateModal()">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                        Add Service
                    </button>
                </div>

                <div class="filter-tabs" id="env-filter-tabs">
                    <button class="filter-tab active" onclick="ServicesPage.filterByEnv('ALL', this)">All</button>
                    <button class="filter-tab" onclick="ServicesPage.filterByEnv('PRODUCTION', this)">Production</button>
                    <button class="filter-tab" onclick="ServicesPage.filterByEnv('STAGING', this)">Staging</button>
                    <button class="filter-tab" onclick="ServicesPage.filterByEnv('DEVELOPMENT', this)">Development</button>
                </div>

                <div class="grid-auto" id="services-grid">
                    ${renderServiceSkeleton()}
                </div>
            </div>
        `;

        await loadServices();
    }

    function renderServiceSkeleton() {
        return Array(6).fill('').map(() => `
            <div class="service-card">
                <div class="skeleton" style="width:60%;height:16px;margin-bottom:8px"></div>
                <div class="skeleton" style="width:40%;height:12px;margin-bottom:16px"></div>
                <div class="skeleton" style="width:100%;height:60px"></div>
            </div>
        `).join('');
    }

    async function loadServices() {
        try {
            const res = await API.getServices();
            if (res && res.data) {
                allServices = res.data;
                renderServices(allServices);
            }
        } catch (e) {
            console.error('Services load error:', e);
            document.getElementById('services-grid').innerHTML = '<div class="empty-state"><p>Unable to load services. Make sure the backend is running.</p></div>';
        }
    }

    function renderServices(services) {
        const grid = document.getElementById('services-grid');
        if (!grid) return;

        const filtered = currentFilter === 'ALL' ? services : services.filter(s => s.environment === currentFilter);

        if (filtered.length === 0) {
            grid.innerHTML = '<div class="empty-state" style="grid-column:1/-1"><p>No services found for this filter.</p></div>';
            return;
        }

        grid.innerHTML = filtered.map(svc => `
            <div class="service-card" onclick="ServicesPage.viewServiceDetail('${svc.id}')">
                <div class="service-card-header">
                    <div>
                        <div class="service-name">${svc.name}</div>
                        <div class="service-url">${svc.url}</div>
                    </div>
                    <span class="status-badge ${svc.status.toLowerCase()}">${svc.status}</span>
                </div>
                <p style="font-size:0.8rem;color:var(--text-secondary);margin:var(--space-sm) 0;line-height:1.5;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">
                    ${svc.description || ''}
                </p>
                <div class="service-meta">
                    <span class="service-type-badge">${svc.type}</span>
                    <span class="service-tag">${svc.environment}</span>
                    ${(svc.tags || []).slice(0, 2).map(t => `<span class="service-tag">${t}</span>`).join('')}
                </div>
                <div class="service-stats">
                    <div>
                        <div class="service-stat-label">Uptime</div>
                        <div class="service-stat-value" style="color:${svc.uptimePercentage >= 99 ? 'var(--status-up)' : svc.uptimePercentage >= 95 ? 'var(--status-degraded)' : 'var(--status-down)'}">
                            ${(svc.uptimePercentage || 0).toFixed(1)}%
                        </div>
                    </div>
                    <div>
                        <div class="service-stat-label">Type</div>
                        <div class="service-stat-value">${svc.type}</div>
                    </div>
                    <div>
                        <div class="service-stat-label">Check Interval</div>
                        <div class="service-stat-value">${svc.healthCheckIntervalSeconds || 300}s</div>
                    </div>
                </div>
            </div>
        `).join('');
    }

    function filterByEnv(env, btn) {
        currentFilter = env;
        // Update active tab
        document.querySelectorAll('#env-filter-tabs .filter-tab').forEach(t => t.classList.remove('active'));
        if (btn) btn.classList.add('active');
        renderServices(allServices);
    }

    async function viewServiceDetail(id) {
        try {
            const [serviceRes, statsRes, metricsRes] = await Promise.all([
                API.getServiceById(id),
                API.getHealthStats(id),
                API.getLatestMetrics(id),
            ]);

            const svc = serviceRes?.data;
            const stats = statsRes?.data;
            const metrics = metricsRes?.data;

            if (!svc) return;

            Modal.open({
                title: svc.name,
                body: `
                    <div style="margin-bottom:var(--space-lg)">
                        <span class="status-badge ${svc.status.toLowerCase()}">${svc.status}</span>
                        <span class="service-type-badge" style="margin-left:8px">${svc.type}</span>
                        <span class="service-tag" style="margin-left:8px">${svc.environment}</span>
                    </div>
                    <p style="color:var(--text-secondary);font-size:0.85rem;line-height:1.6;margin-bottom:var(--space-lg)">
                        ${svc.description || 'No description'}
                    </p>
                    <div style="font-family:monospace;font-size:0.8rem;color:var(--text-tertiary);padding:10px 14px;background:var(--bg-glass);border-radius:var(--radius-md);margin-bottom:var(--space-lg);word-break:break-all;">
                        ${svc.url}
                    </div>
                    ${stats ? `
                    <div style="display:grid;grid-template-columns:repeat(2,1fr);gap:var(--space-md);margin-bottom:var(--space-lg)">
                        <div class="analytics-stat">
                            <div class="analytics-stat-value">${stats.uptimePercentage || 0}%</div>
                            <div class="analytics-stat-label">Uptime (24h)</div>
                        </div>
                        <div class="analytics-stat">
                            <div class="analytics-stat-value">${stats.avgResponseTimeMs || 0}ms</div>
                            <div class="analytics-stat-label">Avg Response</div>
                        </div>
                        <div class="analytics-stat">
                            <div class="analytics-stat-value">${stats.totalChecks24h || 0}</div>
                            <div class="analytics-stat-label">Total Checks</div>
                        </div>
                        <div class="analytics-stat">
                            <div class="analytics-stat-value">${stats.downCount || 0}</div>
                            <div class="analytics-stat-label">Failed Checks</div>
                        </div>
                    </div>
                    ` : ''}
                    ${metrics ? `
                    <div style="display:grid;grid-template-columns:repeat(2,1fr);gap:var(--space-md)">
                        <div>
                            <div style="font-size:0.75rem;color:var(--text-tertiary);margin-bottom:4px">CPU Usage</div>
                            <div class="progress-bar"><div class="progress-fill ${metrics.cpuUsage > 80 ? 'red' : metrics.cpuUsage > 60 ? 'amber' : 'cyan'}" style="width:${metrics.cpuUsage}%"></div></div>
                            <div style="font-size:0.8rem;font-weight:600;margin-top:4px">${metrics.cpuUsage}%</div>
                        </div>
                        <div>
                            <div style="font-size:0.75rem;color:var(--text-tertiary);margin-bottom:4px">Memory Usage</div>
                            <div class="progress-bar"><div class="progress-fill ${metrics.memoryUsage > 80 ? 'red' : metrics.memoryUsage > 60 ? 'amber' : 'green'}" style="width:${metrics.memoryUsage}%"></div></div>
                            <div style="font-size:0.8rem;font-weight:600;margin-top:4px">${metrics.memoryUsage}%</div>
                        </div>
                    </div>
                    ` : ''}
                `,
                actions: [
                    { label: 'Delete', class: 'btn-danger', handler: () => deleteService(svc.id) },
                    { label: 'Close', class: 'btn-secondary' },
                ],
            });
        } catch (e) {
            Toast.error('Failed to load service details');
        }
    }

    function openCreateModal() {
        Modal.open({
            title: 'Add New Service',
            body: `
                <div class="form-group">
                    <label class="form-label">Service Name</label>
                    <input class="form-input" id="svc-name" placeholder="e.g., Payment Gateway API">
                </div>
                <div class="form-group">
                    <label class="form-label">URL</label>
                    <input class="form-input" id="svc-url" placeholder="https://api.example.com/health">
                </div>
                <div class="form-group">
                    <label class="form-label">Description</label>
                    <textarea class="form-textarea" id="svc-desc" placeholder="What does this service do?"></textarea>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:var(--space-md)">
                    <div class="form-group">
                        <label class="form-label">Type</label>
                        <select class="form-select" id="svc-type">
                            <option value="API">API</option>
                            <option value="MICROSERVICE">Microservice</option>
                            <option value="DATABASE">Database</option>
                            <option value="WEB">Web</option>
                            <option value="CDN">CDN</option>
                            <option value="CACHE">Cache</option>
                            <option value="ML_SERVICE">ML Service</option>
                            <option value="MESSAGE_QUEUE">Message Queue</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Environment</label>
                        <select class="form-select" id="svc-env">
                            <option value="PRODUCTION">Production</option>
                            <option value="STAGING">Staging</option>
                            <option value="DEVELOPMENT">Development</option>
                        </select>
                    </div>
                </div>
            `,
            actions: [
                { label: 'Cancel', class: 'btn-secondary' },
                { label: 'Create Service', class: 'btn-primary', handler: createService, closeOnClick: false },
            ],
        });
    }

    async function createService() {
        const name = document.getElementById('svc-name')?.value;
        const url = document.getElementById('svc-url')?.value;
        const desc = document.getElementById('svc-desc')?.value;
        const type = document.getElementById('svc-type')?.value;
        const env = document.getElementById('svc-env')?.value;

        if (!name || !url) {
            Toast.warning('Name and URL are required');
            return;
        }

        try {
            await API.createService({ name, url, description: desc, type, environment: env, tags: [] });
            Toast.success('Service created successfully');
            Modal.close();
            await loadServices();
        } catch (e) {
            Toast.error('Failed to create service: ' + e.message);
        }
    }

    async function deleteService(id) {
        try {
            await API.deleteService(id);
            Toast.success('Service deleted');
            Modal.close();
            await loadServices();
        } catch (e) {
            Toast.error('Failed to delete service');
        }
    }

    return { render, filterByEnv, viewServiceDetail, openCreateModal };
})();
