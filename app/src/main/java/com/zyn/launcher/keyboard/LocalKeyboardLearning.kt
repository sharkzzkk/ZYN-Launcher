package com.zyn.launcher.keyboard

import android.content.Context
import org.json.JSONArray
import java.util.Locale

/** User-controlled, on-device history for next-word suggestions. The preference file is excluded from Android backup. */
object LocalKeyboardLearning {
    private const val PREFS = "zyn_keyboard_learning"
    private const val ENABLED = "enabled"
    private const val HISTORY = "history"
    private const val MAX_SESSIONS = 100
    private const val MAX_SESSION_CHARS = 8_000
    private const val MAX_TOTAL_CHARS = 80_000
    private val wordPattern = Regex("[\\p{L}\\p{M}\\p{N}]+(?:['’\\-][\\p{L}\\p{M}\\p{N}]+)*")
    @Volatile private var cachedHistory: List<String>? = null
    @Volatile private var cachedModel: Model? = null

    private data class Model(
        val wordCounts: Map<String, Int>,
        val followingWords: Map<String, Map<String, Int>>,
    )

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(ENABLED, enabled).apply()
    }

    fun history(context: Context): List<String> {
        cachedHistory?.let { return it }
        val raw = prefs(context).getString(HISTORY, null) ?: return emptyList()
        val loaded = runCatching {
            val array = JSONArray(raw)
            List(array.length()) { array.optString(it) }.filter(String::isNotBlank)
        }.getOrDefault(emptyList())
        cachedHistory = loaded
        return loaded
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(HISTORY).apply()
        cachedHistory = emptyList()
        cachedModel = Model(emptyMap(), emptyMap())
    }

    fun saveSession(context: Context, text: String) {
        if (!isEnabled(context) || text.isBlank()) return
        val recent = (history(context) + text.takeLast(MAX_SESSION_CHARS)).takeLast(MAX_SESSIONS).toMutableList()
        var total = recent.sumOf(String::length)
        while (recent.isNotEmpty() && total > MAX_TOTAL_CHARS) total -= recent.removeAt(0).length
        val json = JSONArray().also { array -> recent.forEach(array::put) }.toString()
        prefs(context).edit().putString(HISTORY, json).apply()
        cachedHistory = recent
        cachedModel = null
    }

    /** Return up to three likely completions/next words from locally saved sessions. */
    fun suggestions(context: Context, draft: String): List<String> {
        if (!isEnabled(context) || draft.isBlank()) return emptyList()
        val model = model(context)
        if (model.wordCounts.isEmpty()) return emptyList()
        val lower = draft.lowercase(Locale.ROOT)
        val trailingSpace = lower.lastOrNull()?.isWhitespace() == true
        val words = wordPattern.findAll(lower).map { it.value }.toList()
        if (words.isEmpty()) return emptyList()
        val partial = if (trailingSpace) "" else words.last()
        val previous = when {
            trailingSpace -> words.lastOrNull()
            words.size >= 2 -> words[words.lastIndex - 1]
            else -> null
        }
        val counts = linkedMapOf<String, Int>()
        if (partial.isNotEmpty()) model.wordCounts.forEach { (word, count) ->
            if (word.startsWith(partial) && word != partial) counts[word] = count * 3
        }
        if (previous != null) model.followingWords[previous].orEmpty().forEach { (word, count) ->
            if (partial.isEmpty() || word.startsWith(partial)) counts[word] = (counts[word] ?: 0) + count
        }
        return counts.entries
            .filter { it.key != partial && (partial.isEmpty() || it.key.startsWith(partial)) }
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(3)
            .map { it.key }
    }

    private fun model(context: Context): Model {
        cachedModel?.let { return it }
        synchronized(this) {
            cachedModel?.let { return it }
            val words = mutableMapOf<String, Int>()
            val following = mutableMapOf<String, MutableMap<String, Int>>()
            history(context).forEach { session ->
                val tokens = wordPattern.findAll(session.lowercase(Locale.ROOT)).map { it.value }.toList()
                tokens.forEachIndexed { index, word ->
                    words[word] = (words[word] ?: 0) + 1
                    if (index + 1 < tokens.size) {
                        val next = tokens[index + 1]
                        val counts = following.getOrPut(word) { mutableMapOf() }
                        counts[next] = (counts[next] ?: 0) + 1
                    }
                }
            }
            return Model(words, following).also { cachedModel = it }
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
