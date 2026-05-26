/**
 * ABPulse API Client
 * Centralized HTTP client for communicating with the Spring Boot backend.
 * Handles base URL configuration, error handling, and response parsing.
 */
const API = (() => {
    const BASE_URL = window.ABPULSE_API_URL || 
        (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1' || window.location.hostname === '::1'
            ? 'http://localhost:8080/api/v1'
            : '/api/v1');

    async function request(endpoint, options = {}) {
        const url = `${BASE_URL}${endpoint}`;
        
        const token = localStorage.getItem('abpulse_token');
        const authHeaders = token ? { 'Authorization': `Bearer ${token}` } : {};

        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...authHeaders,
                ...options.headers,
            },
            ...options,
        };

        try {
            const response = await fetch(url, config);
            
            if (response.status === 401) {
                localStorage.removeItem('abpulse_token');
                localStorage.removeItem('abpulse_user');
                window.dispatchEvent(new CustomEvent('auth-failed'));
            }

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || `HTTP ${response.status}`);
            }

            return data;
        } catch (error) {
            if (error.name === 'TypeError' && error.message.includes('fetch')) {
                console.warn('API unreachable, using demo mode');
                return null;
            }
            throw error;
        }
    }

    return {
        // Dashboard
        getDashboardOverview: () => request('/dashboard/overview'),
        getResponseTimeTrends: (hours = 24) => request(`/dashboard/response-time-trends?hours=${hours}`),

        // Services
        getServices: () => request('/services'),
        getServiceById: (id) => request(`/services/${id}`),
        createService: (data) => request('/services', { method: 'POST', body: JSON.stringify(data) }),
        updateService: (id, data) => request(`/services/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
        deleteService: (id) => request(`/services/${id}`, { method: 'DELETE' }),
        searchServices: (query) => request(`/services/search?query=${encodeURIComponent(query)}`),
        getServicesByStatus: (status) => request(`/services/status/${status}`),
        getServicesByEnvironment: (env) => request(`/services/environment/${env}`),
        getHealthMap: () => request('/services/health-map'),

        // Health Checks
        getHealthChecks: (serviceId, limit = 50) => request(`/health-checks/service/${serviceId}?limit=${limit}`),
        getHealthHistory: (serviceId, hours = 24) => request(`/health-checks/service/${serviceId}/history?hours=${hours}`),
        getLatestHealthCheck: (serviceId) => request(`/health-checks/service/${serviceId}/latest`),
        getHealthStats: (serviceId) => request(`/health-checks/service/${serviceId}/stats`),
        getResponseTimeTrend: (serviceId, hours = 24) => request(`/health-checks/service/${serviceId}/response-time-trend?hours=${hours}`),

        // Incidents
        getIncidents: () => request('/incidents'),
        getIncidentById: (id) => request(`/incidents/${id}`),
        createIncident: (data) => request('/incidents', { method: 'POST', body: JSON.stringify(data) }),
        getActiveIncidents: () => request('/incidents/active'),
        getIncidentsByService: (serviceId) => request(`/incidents/service/${serviceId}`),
        addTimelineEvent: (id, event) => request(`/incidents/${id}/timeline`, { method: 'POST', body: JSON.stringify(event) }),
        resolveIncident: (id) => request(`/incidents/${id}/resolve`, { method: 'PUT' }),
        deleteIncident: (id) => request(`/incidents/${id}`, { method: 'DELETE' }),

        // Alerts
        getAlerts: () => request('/alerts'),
        getAlertById: (id) => request(`/alerts/${id}`),
        createAlert: (data) => request('/alerts', { method: 'POST', body: JSON.stringify(data) }),
        updateAlert: (id, data) => request(`/alerts/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
        toggleAlert: (id) => request(`/alerts/${id}/toggle`, { method: 'PUT' }),
        getActiveAlerts: () => request('/alerts/active'),
        getTriggeredAlerts: () => request('/alerts/triggered'),
        deleteAlert: (id) => request(`/alerts/${id}`, { method: 'DELETE' }),

        // Teams
        getTeams: () => request('/teams'),
        getTeamById: (id) => request(`/teams/${id}`),
        createTeam: (data) => request('/teams', { method: 'POST', body: JSON.stringify(data) }),
        updateTeam: (id, data) => request(`/teams/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
        addTeamMember: (teamId, member) => request(`/teams/${teamId}/members`, { method: 'POST', body: JSON.stringify(member) }),
        removeTeamMember: (teamId, memberId) => request(`/teams/${teamId}/members/${memberId}`, { method: 'DELETE' }),
        deleteTeam: (id) => request(`/teams/${id}`, { method: 'DELETE' }),

        getMetrics: (serviceId, hours = 24) => request(`/metrics/service/${serviceId}?hours=${hours}`),
        getLatestMetrics: (serviceId) => request(`/metrics/service/${serviceId}/latest`),
        getResourceTrends: (serviceId, hours = 24) => request(`/metrics/service/${serviceId}/resources?hours=${hours}`),
        getAggregatedMetrics: (hours = 24) => request(`/metrics/aggregated?hours=${hours}`),

        // Authentication
        login: (credentials) => request('/auth/login', { method: 'POST', body: JSON.stringify(credentials) }),
        register: (data) => request('/auth/register', { method: 'POST', body: JSON.stringify(data) }),
        logout: () => request('/auth/logout', { method: 'POST' }),
        getCurrentUser: () => request('/auth/me'),
    };
})();
