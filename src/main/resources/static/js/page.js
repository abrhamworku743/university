// Small helper used by every authenticated page script.
import { initPage } from './shell.js';
export async function startPage(opts, run) {
  const user = await initPage(opts);
  const root = document.getElementById('page');
  await run(user, root);
}
