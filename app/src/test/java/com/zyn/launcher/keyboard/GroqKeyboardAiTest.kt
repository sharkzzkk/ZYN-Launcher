package com.zyn.launcher.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroqKeyboardAiTest {
    @Test
    fun acceptsGroqChatCompletionsEndpoint() {
        assertTrue(GroqKeyboardAi.isValidEndpoint(GroqKeyboardAi.DEFAULT_ENDPOINT))
    }

    @Test
    fun acceptsCustomHttpsCompatibleEndpoint() {
        assertTrue(GroqKeyboardAi.isValidEndpoint("https://proxy.example.com/v1/chat/completions"))
    }

    @Test
    fun rejectsHttpWrongPathCredentialsAndQueryStrings() {
        assertFalse(GroqKeyboardAi.isValidEndpoint("http://api.groq.com/openai/v1/chat/completions"))
        assertFalse(GroqKeyboardAi.isValidEndpoint("https://api.groq.com/openai/v1/completions"))
        assertFalse(GroqKeyboardAi.isValidEndpoint("https://user:secret@api.groq.com/v1/chat/completions"))
        assertFalse(GroqKeyboardAi.isValidEndpoint("https://api.groq.com/v1/chat/completions?key=secret"))
        assertFalse(GroqKeyboardAi.isValidEndpoint("not a URL"))
    }
}
