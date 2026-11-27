package com.jarvispro.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class OrbStateTest {

    @Test
    fun idleWhenOnlineAndNothingIsHappening() {
        assertEquals(
            OrbState.IDLE,
            deriveOrbState(isOnline = true, isListening = false, isThinking = false, isSpeaking = false, hasError = false),
        )
    }

    @Test
    fun offlineWhenNoConnectionAndNoActivity() {
        assertEquals(
            OrbState.OFFLINE,
            deriveOrbState(isOnline = false, isListening = false, isThinking = false, isSpeaking = false, hasError = false),
        )
    }

    @Test
    fun errorTakesPriorityOverOffline() {
        assertEquals(
            OrbState.ERROR,
            deriveOrbState(isOnline = false, isListening = false, isThinking = false, isSpeaking = false, hasError = true),
        )
    }

    @Test
    fun speakingTakesPriorityOverListeningAndThinking() {
        assertEquals(
            OrbState.SPEAKING,
            deriveOrbState(isOnline = true, isListening = true, isThinking = true, isSpeaking = true, hasError = false),
        )
    }

    @Test
    fun listeningTakesPriorityOverThinking() {
        assertEquals(
            OrbState.LISTENING,
            deriveOrbState(isOnline = true, isListening = true, isThinking = true, isSpeaking = false, hasError = false),
        )
    }
}
