package dev.ericferguson.watertracker.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeFormatTest {
    @Test
    fun systemFollowsThePhone() {
        assertTrue(TimeFormat.SYSTEM.is24Hour(systemIs24Hour = true))
        assertFalse(TimeFormat.SYSTEM.is24Hour(systemIs24Hour = false))
    }

    @Test
    fun explicitChoicesIgnoreThePhone() {
        assertFalse(TimeFormat.H12.is24Hour(systemIs24Hour = true))
        assertTrue(TimeFormat.H24.is24Hour(systemIs24Hour = false))
    }
}
