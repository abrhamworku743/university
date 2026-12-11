import { get } from '../api.js';
import { HOME } from '../shell.js';
import { icon } from '../icons.js';
import { esc } from '../ui.js';

document.querySelectorAll('[data-icon]').forEach((el) => {
  el.innerHTML = icon(el.dataset.icon);
});

(async () => {
  try {
    const user = await get('/api/auth/me');
    const target = HOME[user.role] || '/login.html';
    const navActions = document.getElementById('nav-actions');
    const heroActions = document.getElementById('hero-actions');
    if (navActions) {
      navActions.innerHTML = `
        <span class="small muted hide-sm">${esc(user.fullName)}</span>
        <a class="btn btn-primary" href="${target}">${icon('dashboard')}Open Dashboard</a>`;
    }
    if (heroActions) {
      heroActions.innerHTML = `
        <a class="btn btn-primary" href="${target}">${icon('dashboard')}Go to ${esc(user.roleLabel)} Dashboard</a>
        ${user.role === 'USER' ? `<a class="btn" href="/user/submit-incident.html">${icon('plus')}Report an Incident</a>` : ''}`;
    }
  } catch (e) {
    // Public visitor: keep default Sign in / Student registration actions visible.
  }
})();
