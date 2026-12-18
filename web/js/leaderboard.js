// Global Firestore leaderboards — mirrors app/src/main/java/.../game/FirestoreLeaderboardRepository.kt
// and Leaderboard.kt (same collections, field names and qualifying rule), so a score set from the web
// build lands on the same boards as the Android app: all time (scores_yorijorirun), this week
// (weekly_yorijorirun/{monday}/scores) and the daily challenge (daily_yorijorirun/{day}/scores).
// firestore.rules checks each score against a run registered when it started (runs_yorijorirun).
//
// The Web app registered in the game's own Firebase project (yorijori-run, separate from Lane
// Dash). These values are public by design — every web page that uses Firebase ships them;
// the leaderboard is protected by firestore.rules, not by hiding this config.
const FIREBASE_CONFIG = {
  apiKey: 'AIzaSyD1lOvE8bhC-Bs6Yq2Dqyss-9h_-LpvbbM',
  authDomain: 'yorijori-run.firebaseapp.com',
  projectId: 'yorijori-run',
  storageBucket: 'yorijori-run.firebasestorage.app',
  messagingSenderId: '992177570584',
  appId: '1:992177570584:web:77dd6428e721287a9b146d',
};

firebase.initializeApp(FIREBASE_CONFIG);
const leaderboardDb = firebase.firestore();
const SCORES_COLLECTION = 'scores_yorijorirun';
const RUNS_COLLECTION = 'runs_yorijorirun';
const WEEKLY_COLLECTION = 'weekly_yorijorirun';
const DAILY_COLLECTION = 'daily_yorijorirun';
const LEADERBOARD_TOP = 10;
/** Rank counts stop here (firestore.rules rankCap(), LeaderboardRules.RANK_COUNT_CAP). */
const RANK_COUNT_CAP = 1000;
const START_RUN_TIMEOUT_MS = 10000;

/** Boards: { kind: 'ALL_TIME' } | { kind: 'WEEKLY', key: monday } | { kind: 'DAILY', key: day }. */
const BOARD_ALL_TIME = { kind: 'ALL_TIME', key: '' };
function weeklyBoard(now = Date.now()) { return { kind: 'WEEKLY', key: utcWeekKey(now) }; }
function dailyBoard(dayKey) { return { kind: 'DAILY', key: dayKey }; }

/** The board's collection path (for the REST count below). */
function boardPath(board) {
  if (board.kind === 'WEEKLY') return `${WEEKLY_COLLECTION}/${board.key}/scores`;
  if (board.kind === 'DAILY') return `${DAILY_COLLECTION}/${board.key}/scores`;
  return SCORES_COLLECTION;
}

function boardCollection(board) {
  if (board.kind === 'WEEKLY') return leaderboardDb.collection(WEEKLY_COLLECTION).doc(board.key).collection('scores');
  if (board.kind === 'DAILY') return leaderboardDb.collection(DAILY_COLLECTION).doc(board.key).collection('scores');
  return leaderboardDb.collection(SCORES_COLLECTION);
}

function cleanScoreName(name) {
  return name.trim().slice(0, 12) || 'PLAYER';
}

async function fetchTopScores(board = BOARD_ALL_TIME, limit = LEADERBOARD_TOP) {
  const snapshot = await boardCollection(board)
    .orderBy('score', 'desc')
    .limit(limit)
    .get();
  const entries = [];
  snapshot.forEach(doc => {
    const data = doc.data();
    if (typeof data.name === 'string' && typeof data.score === 'number') {
      entries.push({ name: data.name, score: data.score, ride: typeof data.ride === 'string' ? data.ride : null });
    }
  });
  return entries;
}

/**
 * Registers a starting run on the server and resolves to its id, or null if the server couldn't be
 * reached in time. dayKey is the daily challenge's day, null for a normal run.
 */
async function startRun(ride, dayKey) {
  const ref = leaderboardDb.collection(RUNS_COLLECTION).doc();
  const write = ref.set({
    startedAt: firebase.firestore.FieldValue.serverTimestamp(),
    ride,
    day: dayKey || '',
  }).then(() => ref.id);
  const timeout = new Promise(resolve => setTimeout(() => resolve(null), START_RUN_TIMEOUT_MS));
  try {
    return await Promise.race([write, timeout]);
  } catch (e) {
    console.warn('startRun failed', e);
    return null;
  }
}

/**
 * Adds the score to each board. With a runId the entries are run-backed; without one (or if the rules
 * refuse it) only the all-time board takes it, as a plain {name, score}. Resolves to the stored name.
 */
async function submitScore(name, score, ride, runId, boards = [BOARD_ALL_TIME]) {
  const cleanName = cleanScoreName(name);
  let firstError = null;
  let landed = 0;
  for (const board of boards) {
    try {
      if (runId) {
        try {
          await boardCollection(board).doc(runId).set({
            name: cleanName, score, ride, at: firebase.firestore.FieldValue.serverTimestamp(),
          });
          landed++;
          continue;
        } catch (e) {
          if (board.kind !== 'ALL_TIME') throw e;
          console.warn('run-backed score refused, sending a plain one', e);
        }
      }
      if (board.kind === 'ALL_TIME') {
        await boardCollection(board).add({ name: cleanName, score });
        landed++;
      }
    } catch (e) {
      console.error('submitScore to ' + board.kind + ' failed', e);
      firstError = firstError || e;
    }
  }
  // Only a score that landed nowhere is an error for the player (one board refusing is logged above).
  if (firstError && landed === 0) throw firstError;
  return cleanName;
}

/** True if score would land inside a board whose top entries are top — mirrors LeaderboardRules.qualifies. */
function qualifiesForTop(top, score, limit = LEADERBOARD_TOP) {
  return score > 0 && (top.length < limit || score > top[top.length - 1].score);
}

/** Points missing to enter a full top, or null — mirrors LeaderboardRules.pointsToTop. */
function pointsToTop(top, score, limit = LEADERBOARD_TOP) {
  return top.length >= limit && score <= top[top.length - 1].score ? top[top.length - 1].score - score + 1 : null;
}

/** Rank from the count of strictly higher scores and the board size (LeaderboardRules.rankFrom). */
function rankFrom(above, total) {
  const rank = above + 1;
  return { rank, total: Math.max(total, rank), capped: above >= RANK_COUNT_CAP };
}

/**
 * "Top x%": rank as a share of the board, rounded up, 1..100 (LeaderboardRules.topPercent).
 * Null when the board size reached RANK_COUNT_CAP: the count stopped there, so the share would be inflated.
 */
function topPercent(r) {
  if (r.total >= RANK_COUNT_CAP) return null;
  return Math.min(100, Math.max(1, Math.ceil((r.rank * 100) / r.total)));
}

/** True when the "my rank" line should show: a best the top list doesn't show (LeaderboardRules.showsMyRank). */
function showsMyRank(top, myBest, limit = LEADERBOARD_TOP) {
  return myBest > 0 && top.length >= limit && myBest < top[top.length - 1].score;
}

// The compat SDK has no count(): the rank count goes through Firestore's REST API (the same rules
// apply, with the RANK_COUNT_CAP limit they ask for).
async function countOnBoard(board, above) {
  const path = boardPath(board);
  const cut = path.lastIndexOf('/');
  const parent = cut < 0 ? '' : '/' + path.slice(0, cut);
  const collectionId = path.slice(cut + 1);
  const url = `https://firestore.googleapis.com/v1/projects/${FIREBASE_CONFIG.projectId}/databases/(default)/documents${parent}:runAggregationQuery?key=${FIREBASE_CONFIG.apiKey}`;
  const structuredQuery = { from: [{ collectionId }], limit: RANK_COUNT_CAP };
  if (above != null) {
    structuredQuery.where = { fieldFilter: { field: { fieldPath: 'score' }, op: 'GREATER_THAN', value: { integerValue: String(above) } } };
  }
  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ structuredAggregationQuery: { structuredQuery, aggregations: [{ alias: 'n', count: {} }] } }),
  });
  if (!res.ok) throw new Error('count failed ' + res.status);
  const rows = await res.json();
  const row = rows.find((r) => r.result);
  return Number((row && row.result.aggregateFields && row.result.aggregateFields.n && row.result.aggregateFields.n.integerValue) || 0);
}

/** Where score would rank on the board: { rank, total, capped }. */
async function rankOnBoard(board, score) {
  const [above, total] = await Promise.all([countOnBoard(board, score), countOnBoard(board, null)]);
  return rankFrom(above, total);
}
