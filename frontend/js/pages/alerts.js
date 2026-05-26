/**
 * ABPulse — Alerts Page
 * Alert rule management with toggle switches, threshold display,
 * and channel configuration.
 */
const AlertsPage = (() => {
    let allAlerts = [];

    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="alerts-page" style="animation: page-enter 0.4s ease">
                <div class="section-header">
                    <div>
                        <div class="section-title">Alert Rules</div>
                        <div class="section-subtitle">Configure threshold-based alerts for your services</div>
                    </div>
                    <button class="btn btn-primary" onclick="AlertsPage.openCreateModal()">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                        Create Alert
                    </button>
                </div>

                <!-- Alert Stats -->
                <div class="kpi-grid" style="grid-template-columns:repeat(3,1fr);margin-bottom:var(--space-xl)" id="alert-stats"></div>

                <div id="alerts-list" style="display:flex;flex-direction:column;gap:var(--space-md)">
                    <div class="skeleton" style="height:80px"></div>
                    <div class="skeleton" style="height:80px"></div>
                    <div class="skeleton" style="height:80px"></div>
                </div>
            </div>
        `;

        await loadAlerts();
    }

    async function loadAlerts() {
        try {
            const res = await API.getAlerts();
            if (res && res.data) {
                allAlerts = res.data;
                renderAlertStats();
                renderAlerts();
            }
        } catch (e) {
            console.error('Alerts load error:', e);
        }
    }

    function renderAlertStats() {
        const stats = document.getElementById('alert-stats');
        if (!stats) return;

        const active = allAlerts.filter(a => a.active).length;
        const totalTriggers = allAlerts.reduce((sum, a) => sum + (a.triggerCount || 0), 0);

        stats.innerHTML = `
            <div class="kpi-card green"><div class="kpi-label">Active Rules</div><div class="kpi-value">${active}</div></div>
            <div class="kpi-card purple"><div class="kpi-label">Total Rules</div><div class="kpi-value">${allAlerts.length}</div></div>
            <div class="kpi-card amber"><div class="kpi-label">Total Triggers</div><div class="kpi-value">${totalTriggers}</div></div>
        `;
    }

    function renderAlerts() {
        const container = document.getElementById('alerts-list');
        if (!container) return;

        if (allAlerts.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No alert rules configured yet</p></div>';
            return;
        }

        container.innerHTML = allAlerts.map(alert => {
            const conditionMap = { GT: '>', LT: '<', EQ: '=' };
            const metricLabels = {
                response_time: 'Response Time',
                error_rate: 'Error Rate',
                cpu_usage: 'CPU Usage',
                memory_usage: 'Memory Usage',
            };
            const unit = alert.metric === 'response_time' ? 'ms' : '%';

            return `
                <div class="alert-card">
                    <div class="toggle ${alert.active ? 'active' : ''}" onclick="AlertsPage.toggleAlert('${alert.id}', event)" title="${alert.active ? 'Disable' : 'Enable'} alert"></div>
                    <div class="alert-info">
                        <div class="alert-name">${alert.name}</div>
                        <div class="alert-condition">${metricLabels[alert.metric] || alert.metric} ${conditionMap[alert.condition] || alert.condition} ${alert.threshold}${unit}</div>
                        <div style="font-size:0.75rem;color:var(--text-tertiary);margin-top:4px">${alert.serviceName}</div>
                        <div class="alert-meta">
                            ${(alert.channels || []).map(ch => `<span class="alert-channel">${ch}</span>`).join('')}
                            <span class="alert-trigger-count">Triggered ${alert.triggerCount || 0} times</span>
                            ${alert.lastTriggeredAt ? `<span class="alert-trigger-count">Last: ${timeAgo(alert.lastTriggeredAt)}</span>` : ''}
                        </div>
                    </div>
                    <button class="btn btn-sm btn-danger" onclick="AlertsPage.deleteAlert('${alert.id}')" title="Delete alert">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/></svg>
                    </button>
                </div>
            `;
        }).join('');
    }

    async function toggleAlert(id, event) {
        event.stopPropagation();
        try {
            await API.toggleAlert(id);
            const alert = allAlerts.find(a => a.id === id);
            if (alert) alert.active = !alert.active;
            renderAlerts();
            Toast.success(`Alert ${allAlerts.find(a => a.id === id)?.active ? 'enabled' : 'disabled'}`);
        } catch (e) {
            Toast.error('Failed to toggle alert');
        }
    }

    function openCreateModal() {
        API.getServices().then(res => {
            const services = res?.data || [];
            Modal.open({
                title: 'Create Alert Rule',
                body: `
                    <div class="form-group">
                        <label class="form-label">Alert Name</label>
                        <input class="form-input" id="alert-name" placeholder="e.g., High Latency Warning">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Service</label>
                        <select class="form-select" id="alert-service">
                            ${services.map(s => `<option value="${s.id}" data-name="${s.name}">${s.name}</option>`).join('')}
                        </select>
                    </div>
                    <div style="display:grid;grid-template-columns:1fr 1fr 1fr;gap:var(--space-md)">
                        <div class="form-group">
                            <label class="form-label">Metric</label>
                            <select class="form-select" id="alert-metric">
                                <option value="response_time">Response Time</option>
                                <option value="error_rate">Error Rate</option>
                                <option value="cpu_usage">CPU Usage</option>
                                <option value="memory_usage">Memory Usage</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Condition</label>
                            <select class="form-select" id="alert-condition">
                                <option value="GT">Greater Than</option>
                                <option value="LT">Less Than</option>
                                <option value="EQ">Equal To</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">Threshold</label>
                            <input class="form-input" id="alert-threshold" type="number" placeholder="500">
                        </div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Notification Channels</label>
                        <div style="display:flex;gap:var(--space-sm);flex-wrap:wrap">
                            <label style="display:flex;align-items:center;gap:6px;font-size:0.85rem;cursor:pointer">
                                <input type="checkbox" value="SLACK" class="alert-channel-cb" checked> Slack
                            </label>
                            <label style="display:flex;align-items:center;gap:6px;font-size:0.85rem;cursor:pointer">
                                <input type="checkbox" value="EMAIL" class="alert-channel-cb" checked> Email
                            </label>
                            <label style="display:flex;align-items:center;gap:6px;font-size:0.85rem;cursor:pointer">
                                <input type="checkbox" value="SMS" class="alert-channel-cb"> SMS
                            </label>
                            <label style="display:flex;align-items:center;gap:6px;font-size:0.85rem;cursor:pointer">
                                <input type="checkbox" value="WEBHOOK" class="alert-channel-cb"> Webhook
                            </label>
                        </div>
                    </div>
                `,
                actions: [
                    { label: 'Cancel', class: 'btn-secondary' },
                    { label: 'Create Alert', class: 'btn-primary', handler: createAlert, closeOnClick: false },
                ],
            });
        });
    }

    async function createAlert() {
        const name = document.getElementById('alert-name')?.value;
        const serviceSelect = document.getElementById('alert-service');
        const serviceId = serviceSelect?.value;
        const serviceName = serviceSelect?.options[serviceSelect.selectedIndex]?.dataset?.name;
        const metric = document.getElementById('alert-metric')?.value;
        const condition = document.getElementById('alert-condition')?.value;
        const threshold = parseFloat(document.getElementById('alert-threshold')?.value);
        const channels = [...document.querySelectorAll('.alert-channel-cb:checked')].map(cb => cb.value);

        if (!name || !serviceId || isNaN(threshold)) {
            Toast.warning('Name, service, and threshold are required');
            return;
        }

        try {
            await API.createAlert({ name, serviceId, serviceName, metric, condition, threshold, channels });
            Toast.success('Alert rule created');
            Modal.close();
            await loadAlerts();
        } catch (e) {
            Toast.error('Failed to create alert: ' + e.message);
        }
    }

    async function deleteAlert(id) {
        try {
            await API.deleteAlert(id);
            allAlerts = allAlerts.filter(a => a.id !== id);
            renderAlertStats();
            renderAlerts();
            Toast.success('Alert deleted');
        } catch (e) {
            Toast.error('Failed to delete alert');
        }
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

    return { render, toggleAlert, openCreateModal, deleteAlert };
})();
