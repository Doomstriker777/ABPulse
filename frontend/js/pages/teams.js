/**
 * ABPulse — Teams Page
 * Team and member management with department grouping,
 * member avatars, and role badges.
 */
const TeamsPage = (() => {
    let allTeams = [];

    async function render() {
        const container = document.getElementById('page-container');
        container.innerHTML = `
            <div class="teams-page" style="animation: page-enter 0.4s ease">
                <div class="section-header">
                    <div>
                        <div class="section-title">Engineering Teams</div>
                        <div class="section-subtitle">Manage teams and their service responsibilities</div>
                    </div>
                    <button class="btn btn-primary" onclick="TeamsPage.openCreateModal()">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                        Create Team
                    </button>
                </div>

                <div class="grid-auto" id="teams-grid">
                    <div class="skeleton" style="height:200px"></div>
                    <div class="skeleton" style="height:200px"></div>
                    <div class="skeleton" style="height:200px"></div>
                </div>
            </div>
        `;

        await loadTeams();
    }

    async function loadTeams() {
        try {
            const res = await API.getTeams();
            if (res && res.data) {
                allTeams = res.data;
                renderTeams();
            }
        } catch (e) {
            console.error('Teams load error:', e);
        }
    }

    function renderTeams() {
        const grid = document.getElementById('teams-grid');
        if (!grid) return;

        if (allTeams.length === 0) {
            grid.innerHTML = '<div class="empty-state" style="grid-column:1/-1"><p>No teams found</p></div>';
            return;
        }

        grid.innerHTML = allTeams.map(team => `
            <div class="team-card">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;margin-bottom:var(--space-md)">
                    <div>
                        <div style="font-size:1.05rem;font-weight:700;margin-bottom:4px">${team.name}</div>
                        <div style="font-size:0.78rem;color:var(--accent-purple);font-weight:600">${team.department || 'Engineering'}</div>
                    </div>
                    <div style="display:flex;gap:4px">
                        <button class="btn btn-sm btn-secondary" onclick="TeamsPage.openAddMemberModal('${team.id}')" title="Add Member">+</button>
                        <button class="btn btn-sm btn-danger" onclick="TeamsPage.deleteTeam('${team.id}')" title="Delete Team">
                            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"/><path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/></svg>
                        </button>
                    </div>
                </div>
                <p style="font-size:0.82rem;color:var(--text-secondary);line-height:1.5;margin-bottom:var(--space-md)">
                    ${team.description || ''}
                </p>
                <div style="display:flex;gap:var(--space-md);margin-bottom:var(--space-md)">
                    <div style="font-size:0.75rem">
                        <span style="color:var(--text-tertiary)">Members:</span>
                        <span style="font-weight:700;color:var(--accent-cyan)">${(team.members || []).length}</span>
                    </div>
                    <div style="font-size:0.75rem">
                        <span style="color:var(--text-tertiary)">Services:</span>
                        <span style="font-weight:700;color:var(--accent-purple)">${team.serviceCount || 0}</span>
                    </div>
                </div>
                <div class="team-members">
                    ${(team.members || []).map(member => `
                        <div class="member-chip" title="${member.email || ''}">
                            <div class="member-avatar">${getInitials(member.name)}</div>
                            <div>
                                <div style="font-weight:600;font-size:0.8rem">${member.name}</div>
                                <div class="member-role">${member.role}</div>
                            </div>
                            <button onclick="TeamsPage.removeMember('${team.id}', '${member.id}', event)" style="color:var(--text-tertiary);font-size:1rem;line-height:1;margin-left:4px" title="Remove">&times;</button>
                        </div>
                    `).join('')}
                </div>
            </div>
        `).join('');
    }

    function openCreateModal() {
        Modal.open({
            title: 'Create Team',
            body: `
                <div class="form-group">
                    <label class="form-label">Team Name</label>
                    <input class="form-input" id="team-name" placeholder="e.g., Platform Engineering">
                </div>
                <div class="form-group">
                    <label class="form-label">Department</label>
                    <select class="form-select" id="team-dept">
                        <option value="Engineering">Engineering</option>
                        <option value="Operations">Operations</option>
                        <option value="Data">Data</option>
                        <option value="Security">Security</option>
                        <option value="QA">QA</option>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label">Description</label>
                    <textarea class="form-textarea" id="team-desc" placeholder="Team description..."></textarea>
                </div>
            `,
            actions: [
                { label: 'Cancel', class: 'btn-secondary' },
                { label: 'Create Team', class: 'btn-primary', handler: createTeam, closeOnClick: false },
            ],
        });
    }

    function openAddMemberModal(teamId) {
        Modal.open({
            title: 'Add Team Member',
            body: `
                <div class="form-group">
                    <label class="form-label">Full Name</label>
                    <input class="form-input" id="member-name" placeholder="e.g., John Doe">
                </div>
                <div class="form-group">
                    <label class="form-label">Role</label>
                    <input class="form-input" id="member-role" placeholder="e.g., Senior Engineer">
                </div>
                <div class="form-group">
                    <label class="form-label">Email</label>
                    <input class="form-input" id="member-email" type="email" placeholder="john@abpulse.io">
                </div>
            `,
            actions: [
                { label: 'Cancel', class: 'btn-secondary' },
                { label: 'Add Member', class: 'btn-primary', handler: () => addMember(teamId), closeOnClick: false },
            ],
        });
    }

    async function createTeam() {
        const name = document.getElementById('team-name')?.value;
        const department = document.getElementById('team-dept')?.value;
        const description = document.getElementById('team-desc')?.value;

        if (!name) {
            Toast.warning('Team name is required');
            return;
        }

        try {
            await API.createTeam({ name, department, description, members: [] });
            Toast.success('Team created');
            Modal.close();
            await loadTeams();
        } catch (e) {
            Toast.error('Failed to create team: ' + e.message);
        }
    }

    async function addMember(teamId) {
        const name = document.getElementById('member-name')?.value;
        const role = document.getElementById('member-role')?.value;
        const email = document.getElementById('member-email')?.value;

        if (!name || !role) {
            Toast.warning('Name and role are required');
            return;
        }

        try {
            await API.addTeamMember(teamId, { name, role, email });
            Toast.success('Member added');
            Modal.close();
            await loadTeams();
        } catch (e) {
            Toast.error('Failed to add member: ' + e.message);
        }
    }

    async function removeMember(teamId, memberId, event) {
        event.stopPropagation();
        try {
            await API.removeTeamMember(teamId, memberId);
            Toast.success('Member removed');
            await loadTeams();
        } catch (e) {
            Toast.error('Failed to remove member');
        }
    }

    async function deleteTeam(id) {
        try {
            await API.deleteTeam(id);
            allTeams = allTeams.filter(t => t.id !== id);
            renderTeams();
            Toast.success('Team deleted');
        } catch (e) {
            Toast.error('Failed to delete team');
        }
    }

    function getInitials(name) {
        if (!name) return '?';
        return name.split(' ').map(w => w[0]).join('').substring(0, 2).toUpperCase();
    }

    return { render, openCreateModal, openAddMemberModal, removeMember, deleteTeam };
})();
