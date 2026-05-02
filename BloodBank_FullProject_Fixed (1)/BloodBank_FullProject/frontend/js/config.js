// Blood Bank System - Frontend Configuration
const CONFIG = {
    API_BASE: 'http://localhost:8070/api',
    APP_NAME: 'Blood Bank Management System'
};

// Shared API helper
async function apiCall(endpoint, method = 'GET', body = null) {
    const opts = {
        method,
        headers: { 'Content-Type': 'application/json' }
    };
    if (body) opts.body = JSON.stringify(body);
    try {
        const res = await fetch(CONFIG.API_BASE + endpoint, opts);
        return await res.json();
    } catch (e) {
        console.error('API Error:', e);
        return { success: false, message: 'Connection error. Make sure backend is running on port 8070.' };
    }
}

function showToast(msg, type = 'success') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = msg;
    document.body.appendChild(toast);
    setTimeout(() => toast.classList.add('show'), 10);
    setTimeout(() => { toast.classList.remove('show'); setTimeout(() => toast.remove(), 400); }, 3500);
}

function setSession(key, value) { sessionStorage.setItem(key, JSON.stringify(value)); }
function getSession(key) { const v = sessionStorage.getItem(key); return v ? JSON.parse(v) : null; }
function clearSession() { sessionStorage.clear(); }
