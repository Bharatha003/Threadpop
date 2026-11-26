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

function notify(type, title, message = '') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        document.body.appendChild(container);
    }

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
        <div class="toast-progress" style="animation-duration:3500ms"></div>`;

    // textContent keeps user-supplied text from being treated as HTML
    toast.querySelector('.toast-title').textContent = title;
    const msgEl = toast.querySelector('.toast-msg');
    if (message) msgEl.textContent = message; else msgEl.remove();

    container.appendChild(toast);

    let timer = setTimeout(close, 3500);

    function close() {
        clearTimeout(timer);
        toast.classList.add('hide');
        toast.addEventListener('animationend', () => toast.remove(), { once: true });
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

// Shortcuts
const notifySuccess = (t, m) => notify('success', t, m);
const notifyError   = (t, m) => notify('error', t, m);
const notifyWarning = (t, m) => notify('warning', t, m);
const notifyInfo    = (t, m) => notify('info', t, m);