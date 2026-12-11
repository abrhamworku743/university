import { startPage } from '../page.js';
import { mountIncidentList } from '../incident-list.js';

const cfg = {
  user: { title: 'My Reports', roles: ['USER'], heading: 'My reports', sub: 'Every incident you have submitted.', empty: 'You have not submitted any reports yet.' },
  officer: { title: 'Assigned Incidents', roles: ['OFFICER'], heading: 'Assigned incidents', sub: 'Incidents assigned to you.', empty: 'No incidents are assigned to you.' },
  admin: { title: 'Incident Management', roles: ['ADMIN'], heading: 'Incident management', sub: 'Review, prioritise and assign every report.', empty: 'No incidents match the filters.' }
};
const kind = document.body.dataset.kind;
const c = cfg[kind];
startPage({ title: c.title, roles: c.roles }, async (user, root) => {
  root.innerHTML = `<div class="page-head"><div><h1>${c.heading}</h1><p>${c.sub}</p></div></div><div id="list-root"></div>`;
  await mountIncidentList({ user, root: root.querySelector('#list-root'), emptyText: c.empty });
});
