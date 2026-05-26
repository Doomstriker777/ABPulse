/**
 * ABPulse Modal & Toast System
 * Provides reusable modal dialogs and toast notifications.
 */
const Modal = (() => {
    const overlay = document.getElementById('modal-overlay');
    const modal = document.getElementById('modal');
    const title = document.getElementById('modal-title');
    const body = document.getElementById('modal-body');
    const footer = document.getElementById('modal-footer');
    const closeBtn = document.getElementById('modal-close');

    function open(config) {
        title.textContent = config.title || '';
        body.innerHTML = config.body || '';
        footer.innerHTML = '';

        if (config.footer) {
            footer.innerHTML = config.footer;
        } else if (config.actions) {
            config.actions.forEach(action => {
                const btn = document.createElement('button');
                btn.className = `btn ${action.class || 'btn-secondary'}`;
                btn.textContent = action.label;
                btn.onclick = () => {
                    if (action.handler) action.handler();
                    if (action.closeOnClick !== false) close();
                };
                footer.appendChild(btn);
            });
        }

        overlay.classList.add('active');
        document.body.style.overflow = 'hidden';
    }

    function close() {
        overlay.classList.remove('active');
        document.body.style.overflow = '';
    }

    if (closeBtn) closeBtn.onclick = close;
    if (overlay) overlay.onclick = (e) => { if (e.target === overlay) close(); };

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape' && overlay && overlay.classList.contains('active')) close();
    });

    return { open, close };
})();

const Toast = (() => {
    const container = document.getElementById('toast-container');

    function show(message, type = 'info', duration = 3000) {
        if (!container) return;
        const icons = {
            success: '✓',
            error: '✕',
            warning: '⚠',
            info: 'ℹ',
        };

        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        toast.innerHTML = `<span style="font-weight:700;font-size:1rem;">${icons[type] || 'ℹ'}</span><span>${message}</span>`;
        container.appendChild(toast);

        setTimeout(() => {
            if (toast.parentNode) toast.remove();
        }, duration);
    }

    return { show, success: (m) => show(m, 'success'), error: (m) => show(m, 'error'), warning: (m) => show(m, 'warning'), info: (m) => show(m, 'info') };
})();
