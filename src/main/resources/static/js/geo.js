// Browser geolocation helper: forces fresh high-accuracy fix, samples briefly for better accuracy,
// and parses Google Maps URLs, decimal coordinates, or DMS strings (e.g. 11°36'00.0"N 37°24'00.0"E).

export function detectAccuratePosition({ targetAccuracyM = 50, maxWaitMs = 6000, timeoutMs = 12000 } = {}) {
  return new Promise((resolve, reject) => {
    if (!navigator.geolocation) {
      reject(new Error('Geolocation is not supported in this browser.'));
      return;
    }

    let best = null;
    let settled = false;
    let watchId = null;
    let settleTimer = null;
    let hardTimer = null;

    const finish = (pos, err) => {
      if (settled) return;
      settled = true;
      if (watchId !== null) navigator.geolocation.clearWatch(watchId);
      if (settleTimer) clearTimeout(settleTimer);
      if (hardTimer) clearTimeout(hardTimer);
      if (pos) resolve(pos);
      else reject(err || new Error('Unable to detect location.'));
    };

    watchId = navigator.geolocation.watchPosition(
      (pos) => {
        if (!best || pos.coords.accuracy < best.coords.accuracy) {
          best = pos;
        }
        if (pos.coords.accuracy <= targetAccuracyM) {
          finish(best, null);
        } else if (!settleTimer) {
          // Give the browser a short window to refine a coarse initial Wi-Fi/IP fix.
          settleTimer = setTimeout(() => finish(best, null), maxWaitMs);
        }
      },
      (err) => {
        if (best) finish(best, null);
        else finish(null, err);
      },
      { enableHighAccuracy: true, maximumAge: 0, timeout: timeoutMs }
    );

    hardTimer = setTimeout(() => {
      if (best) finish(best, null);
      else finish(null, new Error('Location request timed out.'));
    }, timeoutMs + 500);
  });
}

export function formatAccuracy(meters) {
  if (meters == null || !Number.isFinite(meters)) return 'unknown accuracy';
  return meters >= 1000
    ? `±${(meters / 1000).toFixed(1)} km`
    : `±${Math.round(meters)} m`;
}

export function parseGoogleMapsCoords(raw) {
  if (!raw) return null;
  const s = raw.trim();
  const patterns = [
    /@(-?\d{1,2}(?:\.\d+)?),\s*(-?\d{1,3}(?:\.\d+)?)/,
    /[?&](?:q|query|ll|destination)=(-?\d{1,2}(?:\.\d+)?),\s*(-?\d{1,3}(?:\.\d+)?)/,
    /!3d(-?\d{1,2}(?:\.\d+)?)!4d(-?\d{1,3}(?:\.\d+)?)/,
    /^(-?\d{1,2}(?:\.\d+)?)\s*,\s*(-?\d{1,3}(?:\.\d+)?)$/
  ];
  for (const re of patterns) {
    const m = s.match(re);
    if (m) {
      const lat = Number(m[1]);
      const lng = Number(m[2]);
      if (isValidLatLng(lat, lng)) return { lat, lng };
    }
  }
  const dms = s.match(/(\d{1,2})°(\d{1,2})'(\d{1,2}(?:\.\d+)?)"\s*([NS])[\s,+]+(\d{1,3})°(\d{1,2})'(\d{1,2}(?:\.\d+)?)"\s*([EW])/i);
  if (dms) {
    const lat = dmsToDecimal(dms[1], dms[2], dms[3], dms[4]);
    const lng = dmsToDecimal(dms[5], dms[6], dms[7], dms[8]);
    if (isValidLatLng(lat, lng)) return { lat, lng };
  }
  return null;
}

function dmsToDecimal(deg, min, sec, dir) {
  const val = Number(deg) + Number(min) / 60 + Number(sec) / 3600;
  return (dir.toUpperCase() === 'S' || dir.toUpperCase() === 'W') ? -val : val;
}

function isValidLatLng(lat, lng) {
  return Number.isFinite(lat) && Number.isFinite(lng) && lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180;
}
