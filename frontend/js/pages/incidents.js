/**
 * ABPulse — Incidents Page
 * Incident lifecycle management with timeline visualization,
 * severity filtering, and resolution workflow.
 */
const IncidentsPage = (() => {
    let allIncidents = [];
    let currentFilter = 'ALL';

    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="incidents-page" style="animation: page-enter 0.4s ease">
                <div class="section-header">
                    <div>
                        <div class="section-title">Incident Management</div>
                        <div class="section-subtitle">Track, investigate, and resolve operational incidents</div>
                    </div>
                    <button class="btn btn-primary" onclick="IncidentsPage.openCreateModal()">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                        Report Incident
                    </button>
                </div>

                <div class="filter-tabs" id="incident-filter-tabs">
                    <button class="filter-tab active" onclick="IncidentsPage.filterByStatus('ALL', this)">All</button>
                    <button class="filter-tab" onclick="IncidentsPage.filterByStatus('ACTIVE', this)">Active</button>
                    <button class="filter-tab" onclick="IncidentsPage.filterByStatus('RESOLVED', this)">Resolved</button>
                </div>

                <!-- Incident Stats -->
                <div class="kpi-grid" style="grid-template-columns:repeat(4,1fr);margin-bottom:var(--space-xl)" id="incident-stats">
                </div>

                <div id="incidents-list">
                    <div class="skeleton" style="height:100px;margin-bottom:var(--space-md)"></div>
                    <div class="skeleton" style="height:100px;margin-bottom:var(--space-md)"></div>
                    <div class="skeleton" style="height:100px"></div>
                </div>
            </div>
        `;

        await loadIncidents();
    }

    async function loadIncidents() {
        try {
            const res = await API.getIncidents();
            if (res && res.data) {
                allIncidents = res.data;
                renderIncidentStats();
                renderIncidents();
            }
        } catch (e) {
            console.error('Incidents load error:', e);
        }
    }

    function renderIncidentStats() {
        const stats = document.getElementById('incident-stats');
        if (!stats) return;

        const active = allIncidents.filter(i => i.status !== 'RESOLVED').length;
        const critical = allIncidents.filter(i => i.severity === 'CRITICAL').length;
        const resolved = allIncidents.filter(i => i.status === 'RESOLVED').length;
        const avgDuration = allIncidents.filter(i => i.durationMinutes > 0).reduce((sum, i) => sum + i.durationMinutes, 0) / (resolved || 1);

        stats.innerHTML = `
            <div class="kpi-card red"><div class="kpi-label">Active</div><div class="kpi-value">${active}</div></div>
            <div class="kpi-card amber"><div class="kpi-label">Critical</div><div class="kpi-value">${critical}</div></div>
            <div class="kpi-card green"><div class="kpi-label">Resolved</div><div class="kpi-value">${resolved}</div></div>
            <div class="kpi-card purple"><div class="kpi-label">Avg Resolution</div><div class="kpi-value">${Math.round(avgDuration)}<span style="font-size:0.8rem">m</span></div></div>
        `;
    }

    function renderIncidents() {
        const container = document.getElementById('incidents-list');
        if (!container) return;

        let filtered = allIncidents;
        if (currentFilter === 'ACTIVE') filtered = allIncidents.filter(i => i.status !== 'RESOLVED');
        else if (currentFilter === 'RESOLVED') filtered = allIncidents.filter(i => i.status === 'RESOLVED');

        if (filtered.length === 0) {
            container.innerHTML = '<div class="empty-state"><p>No incidents found</p></div>';
            return;
        }

        container.innerHTML = filtered.map(inc => `
            <div class="incident-card ${inc.severity.toLowerCase()}" onclick="IncidentsPage.viewIncident('${inc.id}')">
                <div class="incident-header">
                    <div>
                        <div class="incident-title">${inc.title}</div>
                        <div style="font-size:0.78rem;color:var(--text-tertiary);margin-top:2px">
                            ${inc.serviceName} · Created ${timeAgo(inc.createdAt)}
                            ${inc.assignedTo ? ` · Assigned to ${inc.assignedTo}` : ''}
                        </div>
                    </div>
                    <div style="display:flex;gap:8px;align-items:center;flex-shrink:0">
                        <span class="severity-badge ${inc.severity.toLowerCase()}">${inc.severity}</span>
                    </div>
                </div>
                <div class="incident-desc">${inc.description || ''}</div>
                <div class="incident-footer">
                    <span class="status-badge ${getIncidentStatusClass(inc.status)}">${inc.status.replace('_',' ')}</span>
                    ${inc.durationMinutes ? `<span>Duration: ${inc.durationMinutes}m</span>` : ''}
                    <span>Timeline: ${(inc.timeline || []).length} events</span>
                </div>
            </div>
        `).join('');
    }

    async function viewIncident(id) {
        try {
            const res = await API.getIncidentById(id);
            if (!res || !res.data) return;
            const inc = res.data;

            Modal.open({
                title: inc.title,
                body: `
                    <div style="margin-bottom:var(--space-lg);display:flex;gap:8px;align-items:center;flex-wrap:wrap">
                        <span class="severity-badge ${inc.severity.toLowerCase()}">${inc.severity}</span>
                        <span class="status-badge ${getIncidentStatusClass(inc.status)}">${inc.status}</span>
                        <span style="font-size:0.78rem;color:var(--text-tertiary)">${inc.serviceName}</span>
                    </div>
                    <p style="color:var(--text-secondary);font-size:0.85rem;line-height:1.6;margin-bottom:var(--space-xl)">
                        ${inc.description || 'No description'}
                    </p>
                    <div style="font-size:0.85rem;font-weight:700;margin-bottom:var(--space-md)">Timeline</div>
                    <div class="timeline">
                        ${(inc.timeline || []).map(event => `
                            <div class="timeline-item">
                                <div class="timeline-dot ${event.action === 'RESOLVED' ? 'resolved' : ''}"></div>
                                <div class="timeline-action">${event.action}</div>
                                <div class="timeline-desc">${event.description}</div>
                                <div class="timeline-meta">
                                    <span>${event.performedBy || 'System'}</span>
                                    <span>${timeAgo(event.timestamp)}</span>
                                </div>
                            </div>
                        `).join('')}
                    </div>
                `,
                actions: [
                    ...(inc.status !== 'RESOLVED' ? [{ label: 'Resolve', class: 'btn-primary', handler: () => resolveIncident(inc.id) }] : []),
                    { label: 'Delete', class: 'btn-danger', handler: () => deleteIncident(inc.id) },
                    { label: 'Close', class: 'btn-secondary' },
                ],
            });
        } catch (e) {
            Toast.error('Failed to load incident details');
        }
    }

    function openCreateModal() {
        // First, get services for the dropdown
        API.getServices().then(res => {
            const services = res?.data || [];
            Modal.open({
                title: 'Report New Incident',
                body: `
                    <div class="form-group">
                        <label class="form-label">Title</label>
                        <input class="form-input" id="inc-title" placeholder="Brief description of the incident">
                    </div>
                    <div class="form-group">
                        <label class="form-label">Affected Service</label>
                        <select class="form-select" id="inc-service">
                            ${services.map(s => `<option value="${s.id}" data-name="${s.name}">${s.name}</option>`).join('')}
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Severity</label>
                        <select class="form-select" id="inc-severity">
                            <option value="CRITICAL">Critical</option>
                            <option value="HIGH">High</option>
                            <option value="MEDIUM" selected>Medium</option>
                            <option value="LOW">Low</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Description</label>
                        <textarea class="form-textarea" id="inc-desc" placeholder="Detailed description of the incident..."></textarea>
                    </div>
                `,
                actions: [
                    { label: 'Cancel', class: 'btn-secondary' },
                    { label: 'Create Incident', class: 'btn-primary', handler: createIncident, closeOnClick: false },
                ],
            });
        });
    }

    async function createIncident() {
        const title = document.getElementById('inc-title')?.value;
        const serviceSelect = document.getElementById('inc-service');
        const serviceId = serviceSelect?.value;
        const serviceName = serviceSelect?.options[serviceSelect.selectedIndex]?.dataset?.name;
        const severity = document.getElementById('inc-severity')?.value;
        const description = document.getElementById('inc-desc')?.value;

        if (!title || !serviceId) {
            Toast.warning('Title and service are required');
            return;
        }

        try {
            await API.createIncident({ title, serviceId, serviceName, severity, description, timeline: [] });
            Toast.success('Incident created');
            Modal.close();
            await loadIncidents();
        } catch (e) {
            Toast.error('Failed to create incident: ' + e.message);
        }
    }

    async function resolveIncident(id) {
        try {
            await API.resolveIncident(id);
            Toast.success('Incident resolved');
            Modal.close();
            await loadIncidents();
        } catch (e) {
            Toast.error('Failed to resolve incident');
        }
    }

    async function deleteIncident(id) {
        try {
            await API.deleteIncident(id);
            Toast.success('Incident deleted');
            Modal.close();
            await loadIncidents();
        } catch (e) {
            Toast.error('Failed to delete incident');
        }
    }

    function filterByStatus(status, btn) {
        currentFilter = status;
        document.querySelectorAll('#incident-filter-tabs .filter-tab').forEach(t => t.classList.remove('active'));
        if (btn) btn.classList.add('active');
        renderIncidents();
    }

    function getIncidentStatusClass(status) {
        const map = { OPEN: 'down', INVESTIGATING: 'degraded', IDENTIFIED: 'degraded', MONITORING: 'maintenance', RESOLVED: 'up' };
        return map[status] || 'maintenance';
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

    return { render, viewIncident, openCreateModal, filterByStatus };
})();
