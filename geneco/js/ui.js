/**
 * Shared UI helpers: navigation state, toast notifications, modal dialogs, HTML escaping.
 */
(function () {
  function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function showToast(message, type = 'success') {
    let container = document.getElementById('toastContainer');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toastContainer';
      container.className = 'toast-container';
      document.body.appendChild(container);
    }

    const icon = type === 'error'
      ? 'fa-exclamation-circle'
      : (type === 'info' ? 'fa-info-circle' : 'fa-check-circle');

    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `<i class="fas ${icon}"></i><span>${escapeHtml(message)}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
      toast.style.opacity = '0';
      toast.style.transform = 'translateY(10px)';
      toast.style.transition = 'all 0.25s ease';
      setTimeout(() => toast.remove(), 260);
    }, 3800);
  }

  function openModal({ title, bodyHtml, onMount }) {
    closeModal();
    const backdrop = document.createElement('div');
    backdrop.id = 'genecoModalBackdrop';
    backdrop.className = 'modal-backdrop';
    backdrop.innerHTML = `
      <div class="modal-dialog" role="dialog" aria-modal="true">
        <div class="modal-header">
          <h3>${escapeHtml(title)}</h3>
          <button type="button" class="modal-close" aria-label="Close modal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
      </div>
    `;

    backdrop.addEventListener('click', (e) => {
      if (e.target === backdrop) closeModal();
    });
    backdrop.querySelector('.modal-close').addEventListener('click', closeModal);
    document.body.appendChild(backdrop);

    if (typeof onMount === 'function') {
      onMount(backdrop.querySelector('.modal-dialog'));
    }
  }

  function closeModal() {
    const existing = document.getElementById('genecoModalBackdrop');
    if (existing) existing.remove();
  }

  function initHeader() {
    const mobileBtn = document.getElementById('mobileMenuBtn');
    const mainNav = document.getElementById('mainNavWrap');
    const headerActions = document.getElementById('headerActions');

    if (mobileBtn && mainNav) {
      mobileBtn.addEventListener('click', () => {
        mainNav.classList.toggle('show');
        if (headerActions) headerActions.classList.toggle('show');
      });
    }

    renderAuthHeader();
  }

  function renderAuthHeader() {
    const headerActions = document.getElementById('headerActions');
    if (!headerActions || !window.GenEcoAPI) return;

    const user = window.GenEcoAPI.getCurrentUser();
    if (user && user.name) {
      const initials = user.name
        .split(/\s+/)
        .map((n) => n[0])
        .slice(0, 2)
        .join('')
        .toUpperCase();
      const firstName = user.name.split(/\s+/)[0];

      headerActions.innerHTML = `
        <div class="user-pill">
          <div class="user-avatar">${escapeHtml(initials || 'GE')}</div>
          <span class="user-name">Hi, ${escapeHtml(firstName)}</span>
        </div>
        <button class="btn btn-login btn-sm" id="logoutBtn" type="button">Sign Out</button>
      `;

      const logoutBtn = document.getElementById('logoutBtn');
      if (logoutBtn) {
        logoutBtn.addEventListener('click', () => {
          window.GenEcoAPI.clearSession();
          showToast('Signed out safely. See you soon!', 'info');
          renderAuthHeader();
        });
      }
    } else {
      headerActions.innerHTML = `
        <a class="btn btn-login" href="login.html">Log In</a>
        <a class="btn btn-signup" href="login.html?tab=signup">Join Free</a>
      `;
    }
  }

  function formatDate(isoOrDate) {
    if (!isoOrDate) return 'Recently';
    const d = new Date(isoOrDate);
    if (Number.isNaN(d.getTime())) return 'Recently';
    return d.toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  }

  document.addEventListener('DOMContentLoaded', initHeader);

  window.GenEcoUI = {
    escapeHtml,
    showToast,
    openModal,
    closeModal,
    renderAuthHeader,
    formatDate
  };
})();
