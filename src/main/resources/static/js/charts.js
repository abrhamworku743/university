// Dependency-free SVG charts (no inline styles, CSP friendly).
import { esc } from './ui.js';

export function donut(items, { total, centerLabel = 'Total' } = {}) {
  const sum = total ?? items.reduce((a, b) => a + b.value, 0);
  const r = 58, c = 2 * Math.PI * r;
  let offset = 0;
  const segs = sum === 0
    ? `<circle cx="80" cy="80" r="${r}" fill="none" stroke="#233354" stroke-width="22"/>`
    : items.filter((i) => i.value > 0).map((i) => {
      const len = (i.value / sum) * c;
      const seg = `<circle cx="80" cy="80" r="${r}" fill="none" stroke="${i.color}" stroke-width="22"
        stroke-dasharray="${len.toFixed(2)} ${(c - len).toFixed(2)}" stroke-dashoffset="${(-offset).toFixed(2)}" transform="rotate(-90 80 80)"/>`;
      offset += len;
      return seg;
    }).join('');
  const legend = items.map((i) => `<div><span class="sw" data-color="${i.color}"></span><span>${esc(i.label)}</span><span class="n">${i.value}</span></div>`).join('');
  return `<div class="chart-box">
    <svg class="chart" viewBox="0 0 160 160" width="160" height="160" role="img" aria-label="${esc(centerLabel)} chart">
      ${segs}
      <text x="80" y="78" text-anchor="middle" font-size="26" font-weight="700" fill="#eef3fb">${sum}</text>
      <text x="80" y="96" text-anchor="middle" font-size="11">${esc(centerLabel)}</text>
    </svg>
    <div class="legend">${legend}</div></div>`;
}

/** Legend swatch colours cannot be inline styles under CSP; apply them from data-color. */
export function paintLegend(root) {
  root.querySelectorAll('.sw[data-color]').forEach((s) => { s.style.background = s.dataset.color; });
}

export function barList(items) {
  const max = Math.max(1, ...items.map((i) => i.value));
  if (!items.length) return '';
  return `<div class="bars">${items.map((i) => `
    <div class="bar-row">
      <div class="meta"><span title="${esc(i.label)}">${esc(i.label)}</span><strong>${i.value}</strong></div>
      <div class="bar"><span data-w="${((i.value / max) * 100).toFixed(1)}"></span></div>
    </div>`).join('')}</div>`;
}

export function columns(items) {
  const w = 480, h = 190, pad = 28, base = h - 30;
  const max = Math.max(1, ...items.map((i) => i.count));
  const step = (w - pad * 2) / items.length;
  const bw = Math.min(46, step * 0.55);
  const grid = [0, 0.5, 1].map((f) => {
    const y = base - f * (base - 20);
    return `<line class="grid-line" x1="${pad}" x2="${w - pad}" y1="${y}" y2="${y}"/><text x="${pad - 6}" y="${y + 4}" text-anchor="end">${Math.round(max * f)}</text>`;
  }).join('');
  const bars = items.map((i, idx) => {
    const bh = (i.count / max) * (base - 20);
    const x = pad + idx * step + (step - bw) / 2;
    return `<rect x="${x.toFixed(1)}" y="${(base - bh).toFixed(1)}" width="${bw.toFixed(1)}" height="${Math.max(bh, 2).toFixed(1)}" rx="6" fill="url(#colGrad)"/>
      <text x="${(x + bw / 2).toFixed(1)}" y="${(base - bh - 6).toFixed(1)}" text-anchor="middle" fill="#eef3fb">${i.count}</text>
      <text x="${(x + bw / 2).toFixed(1)}" y="${h - 10}" text-anchor="middle">${esc(i.month.split(' ')[0])}</text>`;
  }).join('');
  return `<svg class="chart" viewBox="0 0 ${w} ${h}" width="100%" role="img" aria-label="Incidents per month">
    <defs><linearGradient id="colGrad" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#38bdf8"/><stop offset="1" stop-color="#1d4ed8"/></linearGradient></defs>
    ${grid}${bars}</svg>`;
}
