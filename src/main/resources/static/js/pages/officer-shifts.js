import { startPage } from '../page.js';
import { get, post, patch, del } from '../api.js';
import { icon } from '../icons.js';
import { esc, fmtDateTime, skeletonRows, errorState, toast, setLoading } from '../ui.js';

const PLATFORMS = ['ANDROID', 'IOS', 'WEB', 'RADIO'];

startPage({ title: 'Shifts & Devices', roles: ['OFFICER', 'ADMIN'] }, async (user, root) => {
  root.innerHTML = `<div class="page-head"><div><h1>Duty shifts &amp; responder devices</h1>
    <p>Check in or out of scheduled patrol shifts and manage alert devices.</p></div></div>
    <div id="area" class="stack">${skeletonRows(6)}</div>`;

  const area = root.querySelector('#area');

  async function load() {
    try {
      const [shifts, onDuty, devices] = await Promise.all([
        get('/api/shifts'),
        get('/api/shifts/on-duty'),
        get('/api/devices')
      ]);

      area.innerHTML = `
        <div class="card">
          <div class="card-head"><h2>On duty right now (${onDuty.length})</h2></div>
          ${onDuty.length ? `<div class="row wrap">${onDuty.map((s) => `
            <span class="badge acc-ACTIVE">${esc(s.officerName)}${s.campusLocationName ? ' &middot; ' + esc(s.campusLocationName) : ''}</span>`).join('')}</div>`
            : '<p class="muted small">No officers are currently in an active shift window.</p>'}
        </div>

        <div class="card">
          <div class="card-head"><h2>My scheduled shifts (${shifts.length})</h2></div>
          ${shifts.length ? `<div class="table-wrap"><table class="table-stack"><thead><tr><th>Officer</th><th>Zone</th><th>Start</th><th>End</th><th>Status</th><th class="right">Action</th></tr></thead><tbody>
            ${shifts.map((s) => `<tr>
              <td data-label="Officer"><strong>${esc(s.officerName)}</strong></td>
              <td data-label="Zone">${s.campusLocationName ? esc(s.campusLocationName) : '<span class="faint">General</span>'}</td>
              <td data-label="Start" class="nowrap">${fmtDateTime(s.shiftStart)}</td>
              <td data-label="End" class="nowrap">${fmtDateTime(s.shiftEnd)}</td>
              <td data-label="Status"><span class="badge acc-${s.status === 'ACTIVE' ? 'ACTIVE' : 'INACTIVE'}">${esc(s.statusLabel)}</span></td>
              <td class="right"><div class="row end">
                ${s.status === 'SCHEDULED' ? `<button class="btn btn-sm btn-primary" type="button" data-shift="${s.id}" data-to="ACTIVE">Check in</button>` : ''}
                ${s.status === 'ACTIVE' ? `<button class="btn btn-sm btn-success" type="button" data-shift="${s.id}" data-to="COMPLETED">Complete</button>` : ''}
              </div></td>
            </tr>`).join('')}</tbody></table></div>` : '<p class="muted small">No shifts assigned yet.</p>'}
        </div>

        <div class="card">
          <div class="card-head"><h2>My responder devices (${devices.length})</h2></div>
          <div class="stack-sm">
            ${devices.length ? `<div class="table-wrap"><table class="table-stack"><thead><tr><th>Device</th><th>Platform</th><th>Last seen</th><th>Status</th><th class="right">Actions</th></tr></thead><tbody>
              ${devices.map((d) => `<tr>
                <td data-label="Device"><strong>${esc(d.deviceName)}</strong></td>
                <td data-label="Platform">${esc(d.platform)}</td>
                <td data-label="Last seen" class="nowrap">${d.lastSeenAt ? fmtDateTime(d.lastSeenAt) : '&mdash;'}</td>
                <td data-label="Status"><span class="badge acc-${d.active ? 'ACTIVE' : 'INACTIVE'}">${d.active ? 'Active' : 'Inactive'}</span></td>
                <td class="right"><div class="row end">
                  <button class="btn btn-sm" type="button" data-hb="${d.id}">Ping</button>
                  ${d.active ? `<button class="btn btn-sm btn-danger" type="button" data-deact="${d.id}">Deactivate</button>` : ''}
                </div></td>
              </tr>`).join('')}</tbody></table></div>` : '<p class="muted small">No devices registered yet.</p>'}

            <form id="dev-form" class="form-grid mt-2" novalidate>
              <div class="field"><input class="input" name="deviceName" maxlength="100" placeholder="Device name (e.g. Patrol Phone) *"></div>
              <div class="field"><select name="platform">${PLATFORMS.map((p) => `<option value="${p}">${p}</option>`).join('')}</select></div>
              <div class="field full"><input class="input" name="deviceToken" maxlength="255" placeholder="Push / radio token (min 8 chars) *"></div>
              <div class="full row end"><button class="btn btn-sm btn-primary" type="submit">${icon('plus')}Register device</button></div>
            </form>
          </div>
        </div>`;

      area.querySelectorAll('[data-shift]').forEach((b) => b.addEventListener('click', async () => {
        try {
          await patch(`/api/shifts/${b.dataset.shift}/status`, { status: b.dataset.to });
          toast('Shift updated.', 'success');
          load();
        } catch (e) { toast(e.message, 'error'); }
      }));

      area.querySelectorAll('[data-hb]').forEach((b) => b.addEventListener('click', async () => {
        try {
          await post(`/api/devices/${b.dataset.hb}/heartbeat`, {});
          toast('Heartbeat recorded.', 'success');
          load();
        } catch (e) { toast(e.message, 'error'); }
      }));

      area.querySelectorAll('[data-deact]').forEach((b) => b.addEventListener('click', async () => {
        try {
          await del(`/api/devices/${b.dataset.deact}`);
          toast('Device deactivated.', 'success');
          load();
        } catch (e) { toast(e.message, 'error'); }
      }));

      area.querySelector('#dev-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const f = e.target;
        const btn = f.querySelector('button[type=submit]');
        setLoading(btn, true);
        try {
          await post('/api/devices', {
            deviceName: f.deviceName.value,
            platform: f.platform.value,
            deviceToken: f.deviceToken.value
          });
          toast('Device registered.', 'success');
          load();
        } catch (err) { toast(err.message, 'error'); setLoading(btn, false); }
      });
    } catch (e) {
      area.innerHTML = `<div class="card">${errorState(e.message)}</div>`;
      const r = area.querySelector('#retry');
      if (r) r.addEventListener('click', load);
    }
  }

  await load();
});
