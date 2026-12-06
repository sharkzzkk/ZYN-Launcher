package com.zyn.launcher.keyboard

import org.junit.Assert.assertEquals
import org.junit.Test

/** What a key press does to the text of the field is pure, so it is checked here. */
class KeyboardTextTest {
    @Test
    fun insertAppendsToTheDraft() {
        assertEquals("hello", KeyboardText.insert("hell", "o"))
    }

    @Test
    fun theDraftNeverGrowsPastItsLimit() {
        val long = "a".repeat(KeyboardText.MaxDraftChars + 100)
        assertEquals(KeyboardText.MaxDraftChars, KeyboardText.insert(long, "b").length)
    }

    @Test
    fun deleteRemovesOneCharacterOnly() {
        assertEquals("hell", KeyboardText.deleteLast("hello"))
        assertEquals("", KeyboardText.deleteLast("a"))
        assertEquals("", KeyboardText.deleteLast(""))
    }

    @Test
    fun deleteKeepsSurrogatePairsTogether() {
        assertEquals("a", KeyboardText.deleteLast("a\uD83D\uDE00"))
    }

    @Test
    fun thePartialWordIsTheWordBeingTyped() {
        assertEquals("wor", KeyboardText.partialWord("hello wor"))
        assertEquals("", KeyboardText.partialWord("hello "))
        assertEquals("", KeyboardText.partialWord(""))
    }

    @Test
    fun aSuggestionReplacesTheWordBeingTyped() {
        assertEquals("hello world ", KeyboardText.applySuggestion("hello wor", "world"))
        assertEquals("hello world ", KeyboardText.applySuggestion("hello ", "world"))
    }

    @Test
    fun aSuggestionKeepsTheCapitalisationOfTheTypedWord() {
        assertEquals("Hello World ", KeyboardText.applySuggestion("Hello Wo", "world"))
    }
}
