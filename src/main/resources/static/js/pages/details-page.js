import { startPage } from '../page.js';
import { mountIncidentDetail } from '../incident-detail.js';

const cfg = {
  user: { title: 'Incident Details', roles: ['USER'], active: '/user/my-reports.html', back: '/user/my-reports.html', label: 'My reports' },
  officer: { title: 'Incident Details', roles: ['OFFICER'], active: '/officer/assigned-incidents.html', back: '/officer/assigned-incidents.html', label: 'Assigned incidents' },
  admin: { title: 'Incident Details', roles: ['ADMIN'], active: '/admin/incidents.html', back: '/admin/incidents.html', label: 'Incident management' }
};
const c = cfg[document.body.dataset.kind];
startPage({ title: c.title, roles: c.roles, active: c.active }, (user, root) =>
  mountIncidentDetail({ user, root, backHref: c.back, backLabel: c.label }));
