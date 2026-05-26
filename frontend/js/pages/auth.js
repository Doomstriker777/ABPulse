/**
 * ABPulse Authentication Manager
 * Handles UI interactions, login/signup API submissions, session state updates, and logout.
 */
const Auth = (() => {
    // Elements
    const authContainer = document.getElementById('auth-container');
    const loginForm = document.getElementById('login-form');
    const signupForm = document.getElementById('signup-form');
    const showSignup = document.getElementById('show-signup');
    const showLogin = document.getElementById('show-login');
    const authSubtitle = document.getElementById('auth-subtitle');
    const logoutBtn = document.getElementById('nav-logout');

    // User Profile Sidebar Elements
    const userProfileEl = document.getElementById('user-profile');
    const userAvatarEl = document.getElementById('user-avatar');
    const userDisplayNameEl = document.getElementById('user-display-name');
    const userRoleEl = document.getElementById('user-role-badge');

    function init() {
        setupToggles();
        setupForms();
        setupLogout();

        // Listen for global auth failure events (e.g. from api.js on 401 response)
        window.addEventListener('auth-failed', () => {
            showAuthOverlay();
            Toast.error('Your session has expired. Please sign in again.');
        });
    }

    function setupToggles() {
        if (showSignup) {
            showSignup.addEventListener('click', (e) => {
                e.preventDefault();
                loginForm.classList.add('hidden');
                signupForm.classList.remove('hidden');
                authSubtitle.textContent = 'Create an account to access the platform';
            });
        }

        if (showLogin) {
            showLogin.addEventListener('click', (e) => {
                e.preventDefault();
                signupForm.classList.add('hidden');
                loginForm.classList.remove('hidden');
                authSubtitle.textContent = 'Sign in to monitor real-time services';
            });
        }
    }

    function setupForms() {
        if (loginForm) {
            loginForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                const username = document.getElementById('login-username').value.trim();
                const password = document.getElementById('login-password').value;

                if (!username || !password) {
                    Toast.warning('Username and password are required');
                    return;
                }

                try {
                    const response = await API.login({ username, password });
                    if (response && response.success) {
                        handleAuthSuccess(response.data);
                        Toast.success('Welcome back, ' + response.data.username);
                    }
                } catch (err) {
                    Toast.error(err.message || 'Login failed');
                }
            });
        }

        if (signupForm) {
            signupForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                const username = document.getElementById('signup-username').value.trim();
                const email = document.getElementById('signup-email').value.trim();
                const password = document.getElementById('signup-password').value;
                const role = document.getElementById('signup-role').value;

                if (!username || !email || !password || !role) {
                    Toast.warning('All fields are required');
                    return;
                }

                if (password.length < 6) {
                    Toast.warning('Password must be at least 6 characters');
                    return;
                }

                try {
                    const response = await API.register({ username, email, password, role });
                    if (response && response.success) {
                        handleAuthSuccess(response.data);
                        Toast.success('Account created! Welcome, ' + response.data.username);
                    }
                } catch (err) {
                    Toast.error(err.message || 'Registration failed');
                }
            });
        }
    }

    function setupLogout() {
        if (logoutBtn) {
            logoutBtn.addEventListener('click', async (e) => {
                e.preventDefault();
                try {
                    await API.logout();
                } catch (err) {
                    console.error('Logout request failed', err);
                } finally {
                    localStorage.removeItem('abpulse_token');
                    localStorage.removeItem('abpulse_user');
                    showAuthOverlay();
                    Toast.info('Logged out successfully');
                }
            });
        }
    }

    function handleAuthSuccess(data) {
        localStorage.setItem('abpulse_token', data.token);
        localStorage.setItem('abpulse_user', JSON.stringify({
            userId: data.userId,
            username: data.username,
            email: data.email,
            role: data.role
        }));

        hideAuthOverlay();
        updateUserProfileUI(data);

        // Reset forms
        if (loginForm) loginForm.reset();
        if (signupForm) signupForm.reset();
        
        // Switch back to login view internally for next time
        if (signupForm) signupForm.classList.add('hidden');
        if (loginForm) loginForm.classList.remove('hidden');
        if (authSubtitle) authSubtitle.textContent = 'Sign in to monitor real-time services';

        // Trigger SPA dashboard initial render
        if (typeof App !== 'undefined') {
            App.navigate('dashboard');
        }
    }

    function updateUserProfileUI(user) {
        if (!user) {
            const userStr = localStorage.getItem('abpulse_user');
            user = userStr ? JSON.parse(userStr) : null;
        }

        if (user && userProfileEl) {
            userProfileEl.style.display = 'block';
            if (userDisplayNameEl) userDisplayNameEl.textContent = user.username;
            if (userAvatarEl) userAvatarEl.textContent = user.username.charAt(0).toUpperCase();
            
            if (userRoleEl) {
                userRoleEl.textContent = user.role;
                userRoleEl.className = 'severity-badge ' + getRoleBadgeClass(user.role);
            }
        } else if (userProfileEl) {
            userProfileEl.style.display = 'none';
        }
    }

    function getRoleBadgeClass(role) {
        switch (role) {
            case 'ADMIN': return 'critical';
            case 'SRE': return 'high';
            case 'DEVELOPER': return 'low';
            default: return 'medium';
        }
    }

    function showAuthOverlay() {
        if (authContainer) {
            authContainer.classList.remove('hidden');
        }
        updateUserProfileUI(null);
    }

    function hideAuthOverlay() {
        if (authContainer) {
            authContainer.classList.add('hidden');
        }
    }

    function isAuthenticated() {
        return !!localStorage.getItem('abpulse_token');
    }

    // Initialize immediately
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        init();
    }

    return {
        isAuthenticated,
        showAuthOverlay,
        hideAuthOverlay,
        updateUserProfileUI
    };
})();
