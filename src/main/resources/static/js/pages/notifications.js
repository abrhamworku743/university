import { startPage } from '../page.js';
import { get, post, del, query } from '../api.js';
import { icon } from '../icons.js';
import { esc, relTime, fmtDateTime, toast, skeletonRows, emptyState, errorState, renderPager, confirmDialog } from '../ui.js';
import { DETAIL, refreshUnread } from '../shell.js';

startPage({ title: 'Notifications', roles: ['USER', 'OFFICER', 'ADMIN'] }, async (user, root) => {
  const state = { page: 0, size: 10, unreadOnly: false };
  root.innerHTML = `<div class="page-head"><div><h1>Notifications</h1><p>Updates about incident submissions, assignments and status changes.</p></div>
    <div class="row wrap"><label class="check"><input type="checkbox" id="unread-only"> Unread only</label>
    <button class="btn" type="button" id="read-all">${icon('check')}Mark all as read</button>
    <button class="btn btn-danger" type="button" id="delete-all">${icon('trash')}Delete all</button></div></div>
    <div id="area"></div><div id="pager"></div>`;
  const area = root.querySelector('#area');
  const pager = root.querySelector('#pager');

  async function load() {
    area.innerHTML = `<div class="card">${skeletonRows(5)}</div>`;
    try {
      const data = await get('/api/notifications' + query({ unreadOnly: state.unreadOnly, page: state.page, size: state.size }));
      if (!data.items.length) {
        area.innerHTML = `<div class="card">${emptyState(state.unreadOnly ? 'No unread notifications' : 'No notifications yet', 'You are all caught up.', 'bell')}</div>`;
        pager.innerHTML = '';
        return;
      }
      area.innerHTML = `<div class="card" id="nlist">${data.items.map((n) => `
        <div class="notif ${n.read ? '' : 'unread'}" data-id="${n.id}">
          <span class="pip" aria-hidden="true"></span>
          <div class="body"><div>${esc(n.message)}</div><div class="faint small" title="${esc(fmtDateTime(n.createdAt))}">${esc(relTime(n.createdAt))}</div></div>
          <div class="row">
            ${n.incidentId ? `<a class="btn btn-sm" href="${DETAIL[user.role]}?id=${n.incidentId}" data-open="${n.id}" data-read="${n.read}">Open</a>` : ''}
            ${n.read ? '' : `<button class="btn btn-sm btn-ghost" type="button" data-mark="${n.id}">Mark read</button>`}
            <button class="btn btn-sm btn-danger" type="button" data-del="${n.id}" aria-label="Delete notification" title="Delete">${icon('trash')}</button>
          </div></div>`).join('')}</div>`;
      area.querySelectorAll('[data-mark]').forEach((b) => b.addEventListener('click', async () => {
        try { await post(`/api/notifications/${b.dataset.mark}/read`); refreshUnread(); load(); } catch (e) { toast(e.message, 'error'); }
      }));
      area.querySelectorAll('[data-del]').forEach((b) => b.addEventListener('click', async () => {
        try {
          await del(`/api/notifications/${b.dataset.del}`);
          toast('Notification deleted.', 'success');
          refreshUnread();
          load();
        } catch (e) { toast(e.message, 'error'); }
      }));
      area.querySelectorAll('[data-open]').forEach((a) => a.addEventListener('click', async (e) => {
        if (a.dataset.read === 'true') return;
        e.preventDefault();
        try { await post(`/api/notifications/${a.dataset.open}/read`); } catch (err) { /* open anyway */ }
        window.location.href = a.getAttribute('href');
      }));
      renderPager(pager, data, (p) => { state.page = p; load(); });
    } catch (e) {
      area.innerHTML = `<div class="card">${errorState(e.message)}</div>`;
      area.querySelector('#retry').addEventListener('click', load);
    }
  }

  root.querySelector('#unread-only').addEventListener('change', (e) => { state.unreadOnly = e.target.checked; state.page = 0; load(); });
  root.querySelector('#read-all').addEventListener('click', async () => {
    try { await post('/api/notifications/read-all'); toast('All notifications marked as read.', 'success'); refreshUnread(); load(); }
    catch (e) { toast(e.message, 'error'); }
  });
  root.querySelector('#delete-all').addEventListener('click', async () => {
    if (!(await confirmDialog({
      title: 'Delete all notifications',
      message: 'Remove all of your notifications? This cannot be undone.',
      confirmText: 'Delete all',
      danger: true
    }))) return;
    try {
      await del('/api/notifications');
      toast('All notifications deleted.', 'success');
      state.page = 0;
      refreshUnread();
      load();
    } catch (e) { toast(e.message, 'error'); }
  });
  await load();
});
