const apiUrl = '/api/jobs';
const ACCESS_TOKEN_KEY = 'jobapp_access_token';
const REFRESH_TOKEN_KEY = 'jobapp_refresh_token';

const jobsBody = document.getElementById('jobsBody');
const jobForm = document.getElementById('jobForm');
const messageEl = document.getElementById('message');
const formTitle = document.getElementById('formTitle');
const saveBtn = document.getElementById('saveBtn');
const cancelBtn = document.getElementById('cancelBtn');
const logoutBtn = document.getElementById('logoutBtn');

let refreshPromise = null;

function getAccessToken() {
    return localStorage.getItem(ACCESS_TOKEN_KEY);
}

function getRefreshToken() {
    return localStorage.getItem(REFRESH_TOKEN_KEY);
}

function setTokens(accessToken, refreshToken) {
    if (accessToken) {
        localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
    }
    if (refreshToken) {
        localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    }
}

function clearTokens() {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
}

function redirectToLogin() {
    clearTokens();
    window.location.href = '/login.html';
}

function authHeaders(extra = {}) {
    return { ...extra, 'Authorization': 'Bearer ' + getAccessToken() };
}

async function refreshAccessToken() {
    if (refreshPromise) {
        return refreshPromise;
    }

    refreshPromise = (async () => {
        const refreshToken = getRefreshToken();
        if (!refreshToken) {
            return false;
        }
        try {
            const response = await fetch('/api/auth/refresh', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ refreshToken })
            });
            if (!response.ok) {
                return false;
            }
            const data = await response.json();
            setTokens(data.accessToken, data.refreshToken);
            return true;
        } catch (error) {
            return false;
        } finally {
            refreshPromise = null;
        }
    })();

    return refreshPromise;
}

async function apiFetch(url, options = {}) {
    options.headers = authHeaders(options.headers || {});
    let response = await fetch(url, options);

    if (response.status === 401) {
        const refreshed = await refreshAccessToken();
        if (refreshed) {
            options.headers = authHeaders(options.headers || {});
            response = await fetch(url, options);
        }
        if (response.status === 401) {
            redirectToLogin();
        }
    } else if (response.status === 403) {
        redirectToLogin();
    }

    return response;
}

function showMessage(text, type = 'success') {
    messageEl.textContent = text;
    messageEl.className = 'msg ' + type;
}

function clearMessage() {
    messageEl.textContent = '';
    messageEl.className = 'msg';
}

function getFormData() {
    const techStackValue = document.getElementById('postTechStack').value;
    const techStack = techStackValue.split(',').map(item => item.trim()).filter(item => item.length > 0);
    return {
        postProfile: document.getElementById('postProfile').value.trim(),
        postDesc: document.getElementById('postDesc').value.trim(),
        reqExperience: parseInt(document.getElementById('reqExperience').value, 10),
        postTechStack: techStack
    };
}

function resetForm() {
    jobForm.reset();
    document.getElementById('postId').value = '';
    formTitle.textContent = 'Add Job';
    saveBtn.textContent = 'Add Job';
    cancelBtn.style.display = 'none';
}

async function loadJobs() {
    jobsBody.innerHTML = '<tr><td colspan="6">Loading...</td></tr>';
    try {
        const response = await apiFetch(apiUrl);
        if (!response.ok) {
            throw new Error('Failed to load jobs');
        }
        const jobs = await response.json();
        renderJobs(jobs);
    } catch (error) {
        jobsBody.innerHTML = '<tr><td colspan="6">Could not load jobs.</td></tr>';
        showMessage(error.message, 'error');
    }
}

function renderJobs(jobs) {
    if (!jobs || jobs.length === 0) {
        jobsBody.innerHTML = '<tr><td colspan="6">No jobs found.</td></tr>';
        return;
    }

    jobsBody.innerHTML = '';
    jobs.forEach(job => {
        const tr = document.createElement('tr');
        const tech = Array.isArray(job.postTechStack) ? job.postTechStack.join(', ') : '';
        tr.innerHTML = `
            <td>${job.postId}</td>
            <td>${escapeHtml(job.postProfile)}</td>
            <td>${escapeHtml(job.postDesc)}</td>
            <td>${job.reqExperience}</td>
            <td>${escapeHtml(tech)}</td>
            <td class="actions">
                <button class="btn" data-action="edit" data-id="${job.postId}">Edit</button>
                <button class="btn btn-danger" data-action="delete" data-id="${job.postId}">Delete</button>
            </td>
        `;
        jobsBody.appendChild(tr);
    });
}

function escapeHtml(text) {
    if (text === null || text === undefined) return '';
    return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}

async function saveJob(event) {
    event.preventDefault();
    clearMessage();

    const postId = document.getElementById('postId').value;
    const data = getFormData();
    const isEdit = postId !== '';
    const url = isEdit ? `${apiUrl}/${postId}` : apiUrl;
    const method = isEdit ? 'PUT' : 'POST';

    try {
        const response = await apiFetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });

        if (!response.ok) {
            const text = await response.text();
            throw new Error(text || 'Failed to save job');
        }

        showMessage(isEdit ? 'Job updated successfully.' : 'Job added successfully.', 'success');
        resetForm();
        loadJobs();
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

async function editJob(id) {
    clearMessage();
    try {
        const response = await apiFetch(`${apiUrl}/${id}`);
        if (!response.ok) {
            throw new Error('Could not load job details');
        }
        const job = await response.json();
        document.getElementById('postId').value = job.postId;
        document.getElementById('postProfile').value = job.postProfile;
        document.getElementById('postDesc').value = job.postDesc;
        document.getElementById('reqExperience').value = job.reqExperience;
        document.getElementById('postTechStack').value = Array.isArray(job.postTechStack) ? job.postTechStack.join(', ') : '';
        formTitle.textContent = 'Edit Job';
        saveBtn.textContent = 'Update Job';
        cancelBtn.style.display = 'inline-block';
        window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

async function deleteJob(id) {
    const confirmDelete = window.confirm('Are you sure you want to delete this job?');
    if (!confirmDelete) return;

    clearMessage();
    try {
        const response = await apiFetch(`${apiUrl}/${id}`, { method: 'DELETE' });
        if (!response.ok) {
            throw new Error('Failed to delete job');
        }
        showMessage('Job deleted successfully.', 'success');
        if (document.getElementById('postId').value === String(id)) {
            resetForm();
        }
        loadJobs();
    } catch (error) {
        showMessage(error.message, 'error');
    }
}

jobsBody.addEventListener('click', (event) => {
    const button = event.target.closest('button');
    if (!button) return;
    const id = button.getAttribute('data-id');
    const action = button.getAttribute('data-action');
    if (action === 'edit') editJob(id);
    if (action === 'delete') deleteJob(id);
});

jobForm.addEventListener('submit', saveJob);
cancelBtn.addEventListener('click', () => { resetForm(); clearMessage(); });

logoutBtn.addEventListener('click', async () => {
    const refreshToken = getRefreshToken();
    try {
        await fetch('/api/auth/logout', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken })
        });
    } catch (error) {
        // Ignore network errors; local tokens are cleared below regardless.
    }
    clearTokens();
    window.location.href = '/login.html?logout=true';
});

async function init() {
    if (!getAccessToken() && getRefreshToken()) {
        const refreshed = await refreshAccessToken();
        if (!refreshed) {
            redirectToLogin();
            return;
        }
    }
    if (!getAccessToken()) {
        redirectToLogin();
        return;
    }
    loadJobs();
}

init();
