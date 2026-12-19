package com.musicflow.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicflowDestinationTest {

    @Test
    fun bottomNavigationHasFourDestinationsInOrder() {
        val routes = MusicflowDestination.entries.map { it.route }
        assertEquals(listOf("home", "search", "library", "profile"), routes)
    }

    @Test
    fun routesAreUnique() {
        val routes = MusicflowDestination.entries.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun everyDestinationHasLabelAndIcon() {
        assertTrue(MusicflowDestination.entries.all { it.labelRes != 0 && it.iconRes != 0 })
    }
}
