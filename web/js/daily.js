// Calendar keys for the boards and the daily challenge. Mirrors app/.../game/DailyChallenge.kt (keep both
// in step; the tests pin the same sample values). Days are UTC calendar days ("YYYYMMDD"), so every player
// shares the same day and firestore.rules can check it; a week is keyed by its Monday.

function utcDayKey(epochMillis) {
  const d = new Date(epochMillis);
  return `${d.getUTCFullYear()}${String(d.getUTCMonth() + 1).padStart(2, '0')}${String(d.getUTCDate()).padStart(2, '0')}`;
}

/** The Monday (UTC) of the week holding epochMillis, as "YYYYMMDD". */
function utcWeekKey(epochMillis) {
  const d = new Date(epochMillis);
  const back = (d.getUTCDay() + 6) % 7; // getUTCDay: Sunday = 0
  return utcDayKey(Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate() - back));
}

/** 32-bit FNV-1a over the key's characters, as a signed int (same value as the Kotlin Int). */
function fnv1a(text) {
  let hash = 0x811C9DC5 | 0;
  for (let i = 0; i < text.length; i++) {
    hash ^= text.charCodeAt(i);
    hash = Math.imul(hash, 0x01000193);
  }
  return hash | 0;
}

/** Mulberry32, the seeded generator the app's SeededRandom uses: random() -> [0, 1). */
function seededRandom(seed) {
  let a = seed | 0;
  return () => {
    a = (a + 0x6D2B79F5) | 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

/**
 * One day's challenge: everybody gets the same city, character and dice seed, so the same moves meet
 * the same road. cityIds / rideIds default to the catalog order (CITIES, CARS).
 */
function dailyChallenge(dayKey, cityIds, rideIds) {
  const cities = cityIds || CITIES.map((c) => c.id);
  const rides = rideIds || CARS.map((c) => c.id);
  const hash = fnv1a(dayKey);
  return {
    dayKey,
    cityId: cities[(hash >>> 0) % cities.length],
    rideId: rides[(hash >>> 8) % rides.length],
    seed: hash,
  };
}
