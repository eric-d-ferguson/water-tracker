package dev.ericferguson.watertracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickAddTest {
    @Test
    fun defaultsAreTheUnitsButtonsInMl() {
        assertEquals(listOf(237, 355, 473, 591), QuickAdd.defaultsMl(VolumeUnit.OZ))
        assertEquals(listOf(250, 350, 500, 750), QuickAdd.defaultsMl(VolumeUnit.ML))
    }

    @Test
    fun encodeAndDecodeRoundTrip() {
        val amounts = listOf(100, 250, 1000)
        assertEquals(amounts, QuickAdd.decode(QuickAdd.encode(amounts)))
    }

    @Test
    fun decodeRejectsMissingOrInvalidLists() {
        assertNull(QuickAdd.decode(null))
        assertNull(QuickAdd.decode(""))
        assertNull(QuickAdd.decode("250"))
        assertNull(QuickAdd.decode("1,2,3,4,5,6"))
        assertNull(QuickAdd.decode("250,abc"))
        assertNull(QuickAdd.decode("250,0"))
    }

    @Test
    fun replaceKeepsSmallestFirst() {
        assertEquals(listOf(100, 350, 500), QuickAdd.replace(listOf(250, 350, 500), 0, 100))
        assertEquals(listOf(350, 500, 900), QuickAdd.replace(listOf(250, 350, 500), 0, 900))
    }

    @Test
    fun addStopsAtFive() {
        assertEquals(listOf(100, 250, 500), QuickAdd.add(listOf(250, 500), 100))
        val five = listOf(1, 2, 3, 4, 5)
        assertEquals(five, QuickAdd.add(five, 6))
    }

    @Test
    fun removeStopsAtTwo() {
        assertEquals(listOf(250, 750), QuickAdd.remove(listOf(250, 500, 750), 1))
        val two = listOf(250, 500)
        assertEquals(two, QuickAdd.remove(two, 0))
    }
}
