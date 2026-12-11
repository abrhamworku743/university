import { startPage } from '../page.js';
import { get, post, put, del } from '../api.js';
import { icon } from '../icons.js';
import { esc, toast, skeletonRows, emptyState, errorState, openModal, confirmDialog, setLoading, clearErrors, showFieldErrors } from '../ui.js';

startPage({ title: 'Incident Categories', roles: ['ADMIN'] }, async (user, root) => {
  root.innerHTML = `<div class="page-head"><div><h1>Incident categories</h1><p>Categories students choose when reporting. Deactivate a category to hide it without losing history.</p></div>
    <button class="btn btn-primary" id="add-cat" type="button">${icon('plus')}New category</button></div><div id="area"></div>`;
  const area = root.querySelector('#area');

  async function load() {
    area.innerHTML = skeletonRows(6);
    try {
      const list = await get('/api/admin/categories');
      if (!list.length) { area.innerHTML = `<div class="card">${emptyState('No categories', 'Create the first category.', 'tag')}</div>`; return; }
      area.innerHTML = `<div class="table-wrap"><table class="table-stack"><thead><tr><th>Name</th><th>Description</th><th>Incidents</th><th>Status</th><th class="right">Actions</th></tr></thead><tbody>
        ${list.map((c) => `<tr>
          <td data-label="Name"><strong>${esc(c.name)}</strong></td>
          <td data-label="Description">${c.description ? esc(c.description) : '<span class="faint">&mdash;</span>'}</td>
          <td data-label="Incidents">${c.incidentCount}</td>
          <td data-label="Status"><span class="badge acc-${c.active ? 'ACTIVE' : 'INACTIVE'}">${c.active ? 'Active' : 'Inactive'}</span></td>
          <td data-label="Actions" class="right"><div class="row end">
            <button class="btn btn-sm" type="button" data-edit="${c.id}">${icon('edit')}Edit</button>
            <button class="btn btn-sm" type="button" data-toggle="${c.id}">${c.active ? 'Deactivate' : 'Activate'}</button>
            <button class="btn btn-sm btn-danger" type="button" data-del="${c.id}" data-name="${esc(c.name)}">${icon('trash')}Delete</button>
          </div></td></tr>`).join('')}</tbody></table></div>`;
      const byId = Object.fromEntries(list.map((c) => [String(c.id), c]));
      area.querySelectorAll('[data-edit]').forEach((b) => b.addEventListener('click', () => dialog(byId[b.dataset.edit])));
      area.querySelectorAll('[data-toggle]').forEach((b) => b.addEventListener('click', async () => {
        const c = byId[b.dataset.toggle];
        try { await put('/api/admin/categories/' + c.id, { name: c.name, description: c.description, active: !c.active }); toast('Category updated.', 'success'); load(); }
        catch (e) { toast(e.message, 'error'); }
      }));
      area.querySelectorAll('[data-del]').forEach((b) => b.addEventListener('click', async () => {
        if (!(await confirmDialog({ title: 'Delete category', message: `Delete "${b.dataset.name}"? This only works for categories with no incidents.`, confirmText: 'Delete', danger: true }))) return;
        try { await del('/api/admin/categories/' + b.dataset.del); toast('Category deleted.', 'success'); load(); }
        catch (e) { toast(e.message, 'error'); }
      }));
    } catch (e) {
      area.innerHTML = `<div class="card">${errorState(e.message)}</div>`;
      area.querySelector('#retry').addEventListener('click', load);
    }
  }

  function dialog(c) {
    const m = openModal(`<h2>${c ? 'Edit category' : 'New category'}</h2>
      <form id="c-form" class="stack" novalidate><div id="c-msg"></div>
        <div class="field"><label for="c-name">Name <span class="req">*</span></label><input class="input" id="c-name" name="name" maxlength="100" value="${esc(c ? c.name : '')}"><div class="field-error"></div></div>
        <div class="field"><label for="c-desc">Description</label><input class="input" id="c-desc" name="description" maxlength="255" value="${esc(c && c.description ? c.description : '')}"><div class="field-error"></div></div>
        <label class="check"><input type="checkbox" name="active" ${!c || c.active ? 'checked' : ''}> Active (available to students)</label>
        <div class="modal-actions"><button class="btn" type="button" data-close>Cancel</button><button class="btn btn-primary" type="submit">Save</button></div>
      </form>`);
    const f = m.el.querySelector('#c-form');
    f.addEventListener('submit', async (e) => {
      e.preventDefault(); clearErrors(f);
      const body = { name: f.name.value, description: f.description.value, active: f.active.checked };
      const btn = f.querySelector('button[type=submit]'); setLoading(btn, true);
      try { c ? await put('/api/admin/categories/' + c.id, body) : await post('/api/admin/categories', body); m.close(); toast('Category saved.', 'success'); load(); }
      catch (err) { if (!showFieldErrors(f, err.errors)) m.el.querySelector('#c-msg').innerHTML = `<div class="alert alert-error">${esc(err.message)}</div>`; setLoading(btn, false); }
    });
  }

  root.querySelector('#add-cat').addEventListener('click', () => dialog(null));
  await load();
});
