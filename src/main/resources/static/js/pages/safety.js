import { startPage } from '../page.js';
import { get, query } from '../api.js';
import { icon } from '../icons.js';
import { esc, fmtDateTime, skeletonRows, errorState, toast } from '../ui.js';
import { detectAccuratePosition, formatAccuracy } from '../geo.js';

const SEVERITY_CLASS = {
  INFO: 'alert-info',
  WARNING: 'alert-warn',
  URGENT: 'alert-error'
};

startPage({ title: 'Campus Safety Hub', roles: ['USER', 'OFFICER', 'ADMIN'] }, async (user, root) => {
  root.innerHTML = `<div class="page-head"><div><h1>Campus safety &amp; contacts</h1>
    <p>Active BiT safety advisories, 24/7 emergency contacts, and campus zones.</p></div>
    <button class="btn btn-primary" id="nearest-btn" type="button">${icon('pin')}Find nearest campus zone</button></div>
    <div id="nearest-out" class="mb-2"></div>
    <div class="stack" id="hub-area">${skeletonRows(6)}</div>`;

  const area = root.querySelector('#hub-area');
  const nearestOut = root.querySelector('#nearest-out');

  async function load() {
    try {
      const [announcements, contacts, locations] = await Promise.all([
        get('/api/announcements'),
        get('/api/emergency-contacts'),
        get('/api/campus-locations')
      ]);

      area.innerHTML = `
        <div class="card">
          <div class="card-head"><h2>Safety announcements (${announcements.length})</h2></div>
          ${announcements.length ? `<div class="stack-sm">${announcements.map((a) => `
            <div class="alert ${SEVERITY_CLASS[a.severity] || 'alert-info'}">
              ${icon(a.severity === 'INFO' ? 'bell' : 'alert')}
              <div style="flex:1">
                <div class="row between wrap"><strong>${esc(a.title)}</strong>
                  <span class="small muted">${fmtDateTime(a.createdAt)}${a.campusLocationName ? ' &middot; ' + esc(a.campusLocationName) : ''}</span></div>
                <div class="mt-1">${esc(a.message)}</div>
              </div>
            </div>`).join('')}</div>`
            : '<p class="muted small">No active campus safety announcements right now.</p>'}
        </div>

        <div class="grid grid-main">
          <div class="card">
            <div class="card-head"><h2>Emergency contacts (${contacts.length})</h2></div>
            ${contacts.length ? `<div class="table-wrap"><table class="table-stack"><thead><tr><th>Unit</th><th>Phone</th><th>Hours</th></tr></thead><tbody>
              ${contacts.map((c) => `<tr>
                <td data-label="Unit"><strong>${esc(c.name)}</strong><div class="muted small">${esc(c.department)}</div></td>
                <td data-label="Phone" class="mono">${esc(c.phone)}${c.alternatePhone ? `<div class="muted small">${esc(c.alternatePhone)}</div>` : ''}</td>
                <td data-label="Hours">${c.availableHours ? esc(c.availableHours) : '24/7'}</td>
              </tr>`).join('')}</tbody></table></div>` : '<p class="muted small">No emergency contacts configured.</p>'}
          </div>

          <div class="card">
            <div class="card-head"><h2>BiT campus zones (${locations.length})</h2></div>
            ${locations.length ? `<div class="table-wrap"><table class="table-stack"><thead><tr><th>Code</th><th>Name / Zone</th><th>Coordinates</th></tr></thead><tbody>
              ${locations.map((l) => `<tr>
                <td data-label="Code" class="mono">${esc(l.code)}</td>
                <td data-label="Name"><strong>${esc(l.name)}</strong>${l.buildingOrZone ? `<div class="muted small">${esc(l.buildingOrZone)}</div>` : ''}</td>
                <td data-label="Coordinates" class="small">${l.latitude != null && l.longitude != null
                  ? `<a target="_blank" rel="noopener noreferrer" href="https://www.google.com/maps?q=${encodeURIComponent(l.latitude + ',' + l.longitude)}">${l.latitude.toFixed(4)}, ${l.longitude.toFixed(4)}</a>`
                  : '<span class="faint">&mdash;</span>'}</td>
              </tr>`).join('')}</tbody></table></div>` : '<p class="muted small">No campus locations configured.</p>'}
          </div>
        </div>`;
    } catch (e) {
      area.innerHTML = `<div class="card">${errorState(e.message)}</div>`;
      const r = area.querySelector('#retry');
      if (r) r.addEventListener('click', load);
    }
  }

  root.querySelector('#nearest-btn').addEventListener('click', async () => {
    if (!navigator.geolocation) {
      toast('Browser geolocation is not supported.', 'error');
      return;
    }
    nearestOut.innerHTML = '<div class="alert alert-info">Detecting your GPS coordinates...</div>';
    try {
      const pos = await detectAccuratePosition();
      const acc = pos.coords.accuracy;
      const res = await get('/api/campus-locations/nearest' + query({
        latitude: pos.coords.latitude,
        longitude: pos.coords.longitude
      }));
      const warn = acc > 300
        ? ` <span class="muted small">(Note: browser reported approximate network/IP accuracy ${formatAccuracy(acc)}.)</span>`
        : ` <span class="muted small">(Accuracy ${formatAccuracy(acc)})</span>`;
      nearestOut.innerHTML = `<div class="alert ${acc > 300 ? 'alert-warn' : 'alert-success'}">${icon('pin')}<span>Nearest zone: <strong>${esc(res.location.name)}</strong> (${esc(res.location.code)}) &mdash; ${res.distanceKm.toFixed(2)} km away.${warn}</span></div>`;
    } catch (err) {
      nearestOut.innerHTML = `<div class="alert alert-warn">${esc(err && err.code === 1 ? 'Location permission denied or unavailable.' : (err.message || 'Unable to detect location.'))}</div>`;
    }
  });

  await load();
});
