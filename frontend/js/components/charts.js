/**
 * ABPulse Chart Components
 * Reusable Chart.js wrappers with consistent dark theme styling.
 */
const Charts = (() => {
    const chartInstances = {};

    // Shared dark theme defaults
    const darkTheme = {
        color: '#8b8fa3',
        borderColor: 'rgba(255, 255, 255, 0.06)',
        font: { family: "'Inter', sans-serif", size: 11 },
    };

    const gridConfig = {
        color: 'rgba(255, 255, 255, 0.04)',
        drawBorder: false,
    };

    const tooltipConfig = {
        backgroundColor: 'rgba(17, 18, 27, 0.95)',
        titleColor: '#f0f1f5',
        bodyColor: '#8b8fa3',
        borderColor: 'rgba(255, 255, 255, 0.1)',
        borderWidth: 1,
        padding: 12,
        cornerRadius: 8,
        titleFont: { weight: '600', size: 12, family: "'Inter', sans-serif" },
        bodyFont: { size: 11, family: "'Inter', sans-serif" },
        displayColors: true,
        boxPadding: 4,
    };

    function destroyChart(id) {
        if (chartInstances[id]) {
            chartInstances[id].destroy();
            delete chartInstances[id];
        }
    }

    function createLineChart(canvasId, labels, datasets, options = {}) {
        destroyChart(canvasId);
        const ctx = document.getElementById(canvasId);
        if (!ctx) return null;

        const defaultDatasets = datasets.map((ds, i) => {
            const colors = ['#06b6d4', '#8b5cf6', '#3b82f6', '#10b981', '#f59e0b', '#ef4444'];
            const color = ds.color || colors[i % colors.length];
            return {
                label: ds.label,
                data: ds.data,
                borderColor: color,
                backgroundColor: ds.fill ? `${color}15` : 'transparent',
                borderWidth: 2,
                pointRadius: ds.showPoints ? 3 : 0,
                pointHoverRadius: 5,
                pointBackgroundColor: color,
                tension: 0.4,
                fill: ds.fill || false,
                ...ds,
            };
        });

        chartInstances[canvasId] = new Chart(ctx, {
            type: 'line',
            data: { labels, datasets: defaultDatasets },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                interaction: { mode: 'index', intersect: false },
                plugins: {
                    legend: { display: datasets.length > 1, labels: { ...darkTheme, usePointStyle: true, pointStyle: 'circle', padding: 16 } },
                    tooltip: tooltipConfig,
                },
                scales: {
                    x: { grid: gridConfig, ticks: { ...darkTheme, maxTicksLimit: 8, maxRotation: 0 } },
                    y: { grid: gridConfig, ticks: { ...darkTheme, maxTicksLimit: 6 }, beginAtZero: options.beginAtZero || false },
                },
                ...options,
            },
        });
        return chartInstances[canvasId];
    }

    function createBarChart(canvasId, labels, datasets, options = {}) {
        destroyChart(canvasId);
        const ctx = document.getElementById(canvasId);
        if (!ctx) return null;

        const colors = ['#06b6d4', '#8b5cf6', '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#ec4899', '#14b8a6', '#f97316', '#6366f1'];
        const defaultDatasets = datasets.map((ds, i) => ({
            label: ds.label,
            data: ds.data,
            backgroundColor: ds.colors || ds.data.map((_, j) => `${colors[j % colors.length]}cc`),
            borderColor: ds.colors || ds.data.map((_, j) => colors[j % colors.length]),
            borderWidth: 1,
            borderRadius: 6,
            borderSkipped: false,
            ...ds,
        }));

        chartInstances[canvasId] = new Chart(ctx, {
            type: options.horizontal ? 'bar' : 'bar',
            data: { labels, datasets: defaultDatasets },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                indexAxis: options.horizontal ? 'y' : 'x',
                plugins: {
                    legend: { display: datasets.length > 1, labels: { ...darkTheme, usePointStyle: true, padding: 16 } },
                    tooltip: tooltipConfig,
                },
                scales: {
                    x: { grid: gridConfig, ticks: { ...darkTheme, maxRotation: 0 } },
                    y: { grid: gridConfig, ticks: darkTheme, beginAtZero: true },
                },
                ...options,
            },
        });
        return chartInstances[canvasId];
    }

    function createDoughnutChart(canvasId, labels, data, options = {}) {
        destroyChart(canvasId);
        const ctx = document.getElementById(canvasId);
        if (!ctx) return null;

        const colors = options.colors || ['#10b981', '#ef4444', '#f59e0b', '#6366f1', '#06b6d4'];

        chartInstances[canvasId] = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels,
                datasets: [{
                    data,
                    backgroundColor: colors.map(c => `${c}cc`),
                    borderColor: colors,
                    borderWidth: 2,
                    hoverOffset: 8,
                }],
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: options.cutout || '70%',
                plugins: {
                    legend: {
                        position: 'bottom',
                        labels: { ...darkTheme, usePointStyle: true, pointStyle: 'circle', padding: 16 },
                    },
                    tooltip: tooltipConfig,
                },
                ...options,
            },
        });
        return chartInstances[canvasId];
    }

    function createRadarChart(canvasId, labels, datasets, options = {}) {
        destroyChart(canvasId);
        const ctx = document.getElementById(canvasId);
        if (!ctx) return null;

        const colors = ['#06b6d4', '#8b5cf6', '#f59e0b', '#10b981'];
        const defaultDatasets = datasets.map((ds, i) => {
            const color = ds.color || colors[i % colors.length];
            return {
                label: ds.label,
                data: ds.data,
                borderColor: color,
                backgroundColor: `${color}20`,
                borderWidth: 2,
                pointBackgroundColor: color,
                pointRadius: 3,
                ...ds,
            };
        });

        chartInstances[canvasId] = new Chart(ctx, {
            type: 'radar',
            data: { labels, datasets: defaultDatasets },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { labels: { ...darkTheme, usePointStyle: true, padding: 16 } },
                    tooltip: tooltipConfig,
                },
                scales: {
                    r: {
                        grid: { color: 'rgba(255,255,255,0.05)' },
                        angleLines: { color: 'rgba(255,255,255,0.05)' },
                        pointLabels: { ...darkTheme, font: { size: 10, family: "'Inter', sans-serif" } },
                        ticks: { display: false },
                        beginAtZero: true,
                    },
                },
                ...options,
            },
        });
        return chartInstances[canvasId];
    }

    function createAreaChart(canvasId, labels, datasets, options = {}) {
        return createLineChart(canvasId, labels, datasets.map(ds => ({ ...ds, fill: true })), options);
    }

    function destroyAll() {
        Object.keys(chartInstances).forEach(destroyChart);
    }

    return { createLineChart, createBarChart, createDoughnutChart, createRadarChart, createAreaChart, destroyChart, destroyAll };
})();
