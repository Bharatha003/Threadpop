/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/JavaScript.js to edit this template
 */

const NOTIFY_ICONS = {
    success: 'fa-check',
    error: 'fa-xmark',
    warning: 'fa-triangle-exclamation',
    info: 'fa-info'
};

const NOTIFY_DURATION = 3500;
const NOTIFY_KEY = 'pendingNotifications';

// ---- storage helpers (keep toasts alive across page changes) ----
function readPending() {
    try {
        return JSON.parse(sessionStorage.getItem(NOTIFY_KEY)) || [];
    } catch (e) {
        return [];
    }
}

function writePending(list) {
    try {
        sessionStorage.setItem(NOTIFY_KEY, JSON.stringify(list));
    } catch (e) { /* storage blocked: toast still shows on this page */
    }
}

function savePending(item) {
    const list = readPending().filter(n => n.id !== item.id);
    list.push(item);
    writePending(list);
}

function removePending(id) {
    writePending(readPending().filter(n => n.id !== id));
}

// ---- main function ----
function notify(type, title, message = '', opts = {}) {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        document.body.appendChild(container);
    }

    const id = opts.id || (Date.now() + '-' + Math.random().toString(36).slice(2));
    const duration = opts.duration || NOTIFY_DURATION;

    // remember it until it finishes, so a redirect doesn't lose it
    savePending({id, type, title, message, expires: Date.now() + duration});

    const toast = document.createElement('div');
    toast.className = `toast-note ${type}`;
    toast.setAttribute('role', 'alert');

    toast.innerHTML = `
        <div class="toast-icon"><i class="fas ${NOTIFY_ICONS[type] || NOTIFY_ICONS.info}"></i></div>
        <div class="toast-body">
            <div class="toast-title"></div>
            <div class="toast-msg"></div>
        </div>
        <button class="toast-close" aria-label="Close"><i class="fas fa-times"></i></button>
        <div class="toast-progress" style="animation-duration:${duration}ms"></div>`;

    // textContent keeps user-supplied text from being treated as HTML
    toast.querySelector('.toast-title').textContent = title;
    const msgEl = toast.querySelector('.toast-msg');
    if (message)
        msgEl.textContent = message;
    else
        msgEl.remove();

    container.appendChild(toast);

    let timer = setTimeout(close, duration);

    function close() {
        clearTimeout(timer);
        removePending(id);
        toast.classList.add('hide');
        toast.addEventListener('animationend', () => toast.remove(), {once: true});
    }

    toast.querySelector('.toast-close').addEventListener('click', close);

    // Pause auto-dismiss while hovering
    toast.addEventListener('mouseenter', () => {
        clearTimeout(timer);
        toast.querySelector('.toast-progress').style.animationPlayState = 'paused';
    });
    toast.addEventListener('mouseleave', () => {
        toast.querySelector('.toast-progress').style.animationPlayState = 'running';
        timer = setTimeout(close, 1200);
    });
}

// ---- on every page load: show toasts that were cut off by a redirect ----
(function restorePending() {
    function run() {
        const now = Date.now();
        const list = readPending();
        const alive = list.filter(n => n.expires > now);
        writePending(alive); // drop expired ones

        alive.forEach(n => {
            notify(n.type, n.title, n.message, {
                id: n.id,
                duration: n.expires - now
            });
        });
    }
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', run);
    } else {
        run();
    }
})();

// Shortcuts
const notifySuccess = (t, m) => notify('success', t, m);
const notifyError = (t, m) => notify('error', t, m);
const notifyWarning = (t, m) => notify('warning', t, m);
const notifyInfo = (t, m) => notify('info', t, m);