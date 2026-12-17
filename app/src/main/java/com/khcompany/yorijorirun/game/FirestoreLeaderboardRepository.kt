package com.khcompany.yorijorirun.game

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** The board's Firestore collection (shared with the web version). */
internal const val LEADERBOARD_COLLECTION = "scores_yorijorirun"
internal const val RUNS_COLLECTION = "runs_yorijorirun"
internal const val WEEKLY_COLLECTION = "weekly_yorijorirun"
internal const val DAILY_COLLECTION = "daily_yorijorirun"

private const val TAG = "Leaderboard"

/** How long a run start may wait for the server before the run goes on without one. */
private const val START_RUN_TIMEOUT_MS = 10_000L

/**
 * Global leaderboards backed by Firestore, shared with the web build (web/js/leaderboard.js) and guarded by
 * firestore.rules: all time, this week (weekly_yorijorirun/{monday}/scores) and the daily challenge
 * (daily_yorijorirun/{day}/scores). A score's document id is its run's id.
 */
class FirestoreLeaderboardRepository : LeaderboardRepository {
    private val db = FirebaseFirestore.getInstance()

    private fun collectionFor(board: Board): CollectionReference = when (board.kind) {
        BoardKind.ALL_TIME -> db.collection(LEADERBOARD_COLLECTION)
        BoardKind.WEEKLY -> db.collection(WEEKLY_COLLECTION).document(board.key).collection("scores")
        BoardKind.DAILY -> db.collection(DAILY_COLLECTION).document(board.key).collection("scores")
    }

    override suspend fun fetchTopScores(board: Board, limit: Int): List<LeaderboardEntry> {
        val snapshot = collectionFor(board)
            .orderBy("score", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .get()
            .await()
        return snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name") ?: return@mapNotNull null
            val score = doc.getLong("score")?.toInt() ?: return@mapNotNull null
            LeaderboardEntry(name, score, doc.getString("ride"))
        }
    }

    override suspend fun startRun(ride: String, dayKey: String?): String? {
        val doc = db.collection(RUNS_COLLECTION).document()
        val data = hashMapOf(
            "startedAt" to FieldValue.serverTimestamp(),
            "ride" to ride,
            "day" to (dayKey ?: ""),
        )
        return try {
            withTimeoutOrNull(START_RUN_TIMEOUT_MS) { doc.set(data).await() }?.let { doc.id }
        } catch (e: Exception) {
            Log.w(TAG, "startRun failed", e)
            null
        }
    }

    override suspend fun submitScore(name: String, score: Int, ride: String, runId: String?, boards: List<Board>) {
        val cleanName = LeaderboardRules.cleanName(name)
        var firstError: Exception? = null
        var landed = 0
        for (board in boards) {
            try {
                if (runId != null) {
                    try {
                        val data = hashMapOf(
                            "name" to cleanName,
                            "score" to score,
                            "ride" to ride,
                            "at" to FieldValue.serverTimestamp(),
                        )
                        collectionFor(board).document(runId).set(data).await()
                        landed++
                        continue
                    } catch (e: Exception) {
                        // Rules not updated yet, or the run never reached the server: fall back below.
                        if (board.kind != BoardKind.ALL_TIME) throw e
                        Log.w(TAG, "run-backed score refused, sending a plain one", e)
                    }
                }
                if (board.kind == BoardKind.ALL_TIME) {
                    collectionFor(board).add(hashMapOf("name" to cleanName, "score" to score)).await()
                    landed++
                }
            } catch (e: Exception) {
                Log.e(TAG, "submitScore to ${board.kind} failed", e)
                if (firstError == null) firstError = e
            }
        }
        // Only a score that landed nowhere is an error for the player (one board refusing is logged above).
        if (landed == 0) firstError?.let { throw it }
    }

    override suspend fun rankOf(board: Board, score: Int): BoardRank {
        // firestore.rules lets a count through only with the RANK_COUNT_CAP limit.
        val cap = LeaderboardRules.RANK_COUNT_CAP.toLong()
        val coll = collectionFor(board)
        val above = coll.whereGreaterThan("score", score).limit(cap).count().get(AggregateSource.SERVER).await().count
        val total = coll.limit(cap).count().get(AggregateSource.SERVER).await().count
        return LeaderboardRules.rankFrom(above.toInt(), total.toInt())
    }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}
