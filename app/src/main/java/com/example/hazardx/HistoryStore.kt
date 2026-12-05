package com.example.hazardx

import android.content.Context
import com.example.hazardx.ai.DetectionResult
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max

// =============================================================
// DATA
// =============================================================

/** One kind of hazard seen during a live session. */
data class HistoryHazard(
    val className: String,
    val events: Int,            // how many separate times it appeared
    val bestConfidence: Float   // highest confidence seen (0..1)
)

/** One live-detection session (from START to STOP). */
data class HistoryEntry(
    val id: Long,
    val startMs: Long,
    val endMs: Long,
    val hazards: List<HistoryHazard>
) {
    val totalEvents: Int get() = hazards.sumOf { it.events }
}

// =============================================================
// STORAGE (saved on the phone, survives closing the app)
// =============================================================

object HistoryStore {

    private const val PREFS = "hazardx_history"
    private const val KEY = "live_entries"
    private const val MAX_ENTRIES = 200

    fun load(context: Context): List<HistoryEntry> {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()

        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                val hz = o.getJSONArray("hazards")
                HistoryEntry(
                    id = o.getLong("id"),
                    startMs = o.getLong("start"),
                    endMs = o.getLong("end"),
                    hazards = (0 until hz.length()).map { j ->
                        val h = hz.getJSONObject(j)
                        HistoryHazard(
                            className = h.getString("name"),
                            events = h.getInt("events"),
                            bestConfidence = h.getDouble("best").toFloat()
                        )
                    }
                )
            }.sortedByDescending { it.startMs }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun add(context: Context, entry: HistoryEntry) {
        save(context, (listOf(entry) + load(context)).take(MAX_ENTRIES))
    }

    fun delete(context: Context, id: Long) {
        save(context, load(context).filter { it.id != id })
    }

    fun clear(context: Context) {
        save(context, emptyList())
    }

    private fun save(context: Context, entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach { e ->
            array.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("start", e.startMs)
                    put("end", e.endMs)
                    put("hazards", JSONArray().apply {
                        e.hazards.forEach { h ->
                            put(
                                JSONObject().apply {
                                    put("name", h.className)
                                    put("events", h.events)
                                    put("best", h.bestConfidence.toDouble())
                                }
                            )
                        }
                    })
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, array.toString())
            .apply()
    }
}

// =============================================================
// SESSION RECORDER (used by the Live Detection screen)
// =============================================================

/**
 * Collects what the live camera sees between START and STOP and turns it
 * into ONE history entry, instead of saving every single frame.
 */
class LiveSessionRecorder {

    companion object {
        // A hazard must be seen in at least this many frames to be recorded
        // (ignores one-frame flickers).
        private const val MIN_FRAMES = 3

        // A hazard counts as "gone" after this many frames without it, so
        // the same pothole is not counted again when it flickers.
        private const val FRAMES_UNTIL_GONE = 5
    }

    private var startMs = 0L
    private val framesSeen = mutableMapOf<String, Int>()
    private val events = mutableMapOf<String, Int>()
    private val best = mutableMapOf<String, Float>()
    private val active = mutableSetOf<String>()
    private val missing = mutableMapOf<String, Int>()

    fun start() {
        reset()
        startMs = System.currentTimeMillis()
    }

    fun add(results: List<DetectionResult>) {
        if (startMs == 0L) return

        val current = results.map { it.className }.toSet()

        for (name in current) {
            framesSeen[name] = (framesSeen[name] ?: 0) + 1
            if (name !in active) {
                events[name] = (events[name] ?: 0) + 1
                active.add(name)
            }
            missing[name] = 0
        }

        for (name in active.toList()) {
            if (name !in current) {
                val count = (missing[name] ?: 0) + 1
                missing[name] = count
                if (count >= FRAMES_UNTIL_GONE) active.remove(name)
            }
        }

        for (r in results) {
            best[r.className] = max(best[r.className] ?: 0f, r.confidence)
        }
    }

    /** Saves the session if anything was found. Returns true if saved. */
    fun finish(context: Context): Boolean {
        if (startMs == 0L) return false

        val hazards = framesSeen
            .filter { it.value >= MIN_FRAMES }
            .map { (name, _) ->
                HistoryHazard(name, events[name] ?: 1, best[name] ?: 0f)
            }
            .sortedByDescending { it.events }

        val start = startMs
        val end = System.currentTimeMillis()
        reset()

        if (hazards.isEmpty() || !AppPreferences.saveResults) return false

        HistoryStore.add(context, HistoryEntry(start, start, end, hazards))
        return true
    }

    private fun reset() {
        startMs = 0L
        framesSeen.clear()
        events.clear()
        best.clear()
        active.clear()
        missing.clear()
    }
}