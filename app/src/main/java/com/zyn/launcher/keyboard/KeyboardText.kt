package com.zyn.launcher.keyboard

/**
 * What a key press does to the text of the current field.
 *
 * Pure functions, so the live keyboard and the preview in the settings behave the same way and
 * the rules can be checked by unit tests.
 */
object KeyboardText {
    /** How much text of the current field is kept for the suggestions. */
    const val MaxDraftChars = 8_000

    /** Appends [text] to [draft], keeping the buffer within [MaxDraftChars]. */
    fun insert(draft: String, text: String): String = (draft + text).takeLast(MaxDraftChars)

    /** Removes the last character of [draft], surrogate pairs included. */
    fun deleteLast(draft: String): String {
        if (draft.isEmpty()) return draft
        val last = draft.codePointBefore(draft.length)
        return draft.dropLast(Character.charCount(last))
    }

    /**
     * The word that is being typed at the end of [draft]. A suggestion replaces this word;
     * a draft that ends with a space has no word in it yet.
     */
    fun partialWord(draft: String): String {
        if (draft.isEmpty() || draft.last().isWhitespace()) return ""
        return draft.takeLastWhile { it.isLetterOrDigit() || it == '\'' || it == '\u2019' || it == '-' }
    }

    /**
     * The draft after [word] replaced the word that was being typed. The capitalisation of
     * the word that was typed is kept, like on the iPhone.
     */
    fun applySuggestion(draft: String, word: String): String {
        val typed = partialWord(draft)
        val before = draft.dropLast(typed.length)
        val replacement = if (typed.firstOrNull()?.isUpperCase() == true) word.replaceFirstChar { it.titlecase() } else word
        return insert(before, "$replacement ")
    }
}
