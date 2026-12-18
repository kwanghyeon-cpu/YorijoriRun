// Checks firestore.rules on the local Firestore emulator (nothing is deployed). From the repo root:
//   firebase emulators:exec --only firestore --project demo-yorijori "node tools/rules-test/test.mjs"
// (JAVA_HOME can be Android Studio's jbr.)
const base = 'http://127.0.0.1:8982/v1/projects/demo-yorijori/databases/(default)/documents';
const str = (v) => ({ stringValue: v });
const int = (v) => ({ integerValue: String(v) });
const post = (url, body) => fetch(url, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) });

let fail = 0;
const check = (label, got, want) => { if (got !== want) { fail++; console.log('FAIL', label, 'got', got); } };

const utcDay = (ms) => new Date(ms).toISOString().slice(0, 10).replace(/-/g, '');
const today = utcDay(Date.now());
const monday = utcDay(Date.now() - ((new Date().getUTCDay() + 6) % 7) * 864e5);

// A run started now, then scores for it (the speed check allows 1000 right away).
async function startRun(day = '') {
  const r = await post(`${base}/runs_yorijorirun?mask.fieldPaths=ride`, {
    fields: { ride: str('jogging'), day: str(day) },
  });
  // startedAt must be the server time: use a commit with a transform instead.
  return r;
}
async function commitRun(id, day = '') {
  const r = await post(`${base}:commit`, {
    writes: [{
      update: { name: `projects/demo-yorijori/databases/(default)/documents/runs_yorijorirun/${id}`, fields: { ride: str('jogging'), day: str(day) } },
      updateTransforms: [{ fieldPath: 'startedAt', setToServerValue: 'REQUEST_TIME' }],
    }],
  });
  return r.status === 200;
}
async function commitScore(path, score) {
  const r = await post(`${base}:commit`, {
    writes: [{
      update: { name: `projects/demo-yorijori/databases/(default)/documents/${path}`, fields: { name: str('KIM'), score: int(score), ride: str('jogging') } },
      updateTransforms: [{ fieldPath: 'at', setToServerValue: 'REQUEST_TIME' }],
    }],
  });
  return r.status === 200;
}

check('plain run doc without server time', (await startRun()).status === 200, false);
check('run start', await commitRun('run1'), true);
check('all-time score', await commitScore('scores_yorijorirun/run1', 500), true);
check('weekly score', await commitScore(`weekly_yorijorirun/${monday}/scores/run1`, 500), true);
// Last week's board stays open 170 h from its Monday: 2 h of grace into this week, then closed.
const mondayMs = Date.parse(monday.replace(/(\d{4})(\d\d)(\d\d)/, '$1-$2-$3'));
const lastMonday = utcDay(mondayMs - 7 * 864e5);
const inGrace = Date.now() < mondayMs - 7 * 864e5 + 170 * 3600e3;
check(`weekly last week (grace ${inGrace ? 'open' : 'over'})`, await commitScore(`weekly_yorijorirun/${lastMonday}/scores/run1`, 500), inGrace);
check('weekly two weeks ago', await commitScore(`weekly_yorijorirun/${utcDay(mondayMs - 14 * 864e5)}/scores/run1`, 500), false);
check('weekly next week', await commitScore(`weekly_yorijorirun/${utcDay(mondayMs + 7 * 864e5)}/scores/run1`, 500), false);
check('too fast score', await commitScore('scores_yorijorirun/run1x', 5000), false);
check('daily run start', await commitRun('run2', today), true);
check('daily score', await commitScore(`daily_yorijorirun/${today}/scores/run2`, 500), true);
check('daily score for a normal run', await commitScore(`daily_yorijorirun/${today}/scores/run1`, 500), false);

// Reads: top lists up to 50; counts only with the rank cap (1000) as their limit.
const parentOf = (coll) => (coll.includes('/') ? '/' + coll.slice(0, coll.lastIndexOf('/')) : '');
const idOf = (coll) => coll.slice(coll.lastIndexOf('/') + 1);
const list = async (coll, limit) => (await post(`${base}${parentOf(coll)}:runQuery`, {
  structuredQuery: { from: [{ collectionId: idOf(coll) }], orderBy: [{ field: { fieldPath: 'score' }, direction: 'DESCENDING' }], ...(limit ? { limit } : {}) },
})).status === 200;
const count = async (coll, limit, above) => {
  const structuredQuery = { from: [{ collectionId: idOf(coll) }], ...(limit ? { limit } : {}) };
  if (above != null) structuredQuery.where = { fieldFilter: { field: { fieldPath: 'score' }, op: 'GREATER_THAN', value: int(above) } };
  const r = await post(`${base}${parentOf(coll)}:runAggregationQuery`, { structuredAggregationQuery: { structuredQuery, aggregations: [{ alias: 'n', count: {} }] } });
  if (r.status !== 200) return null;
  const rows = await r.json();
  return Number(rows.find((x) => x.result)?.result?.aggregateFields?.n?.integerValue ?? 0);
};

for (const coll of ['scores_yorijorirun', `weekly_yorijorirun/${monday}/scores`, `daily_yorijorirun/${today}/scores`]) {
  check(`${coll} list 10`, await list(coll, 10), true);
  check(`${coll} list 100`, await list(coll, 100), false);
  check(`${coll} list without limit`, await list(coll, 0), false);
  check(`${coll} count with cap`, await count(coll, 1000, 100), 1);
  check(`${coll} total with cap`, await count(coll, 1000, null), 1);
  check(`${coll} count without cap`, await count(coll, 0, 100), null);
  check(`${coll} count above cap`, await count(coll, 2000, 100), null);
  check(`${coll} count at the old 10,000 cap`, await count(coll, 10000, 100), null);
}
check('runs are not readable', await list('runs_yorijorirun', 10), false);

console.log(fail ? `${fail} failures` : 'all rules cases pass');
process.exit(fail ? 1 : 0);
