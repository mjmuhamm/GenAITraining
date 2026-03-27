package com.example.genaitraining.ui.main

import com.example.genaitraining.ui.main.Screen.Hotels
import com.example.genaitraining.ui.main.Screen.Lifts
import com.example.genaitraining.ui.main.Screen.Trails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ScreenTest {

    @Test
    fun `screen objects should expose expected routes titles and icons`() {
        assertEquals("lifts", Lifts.route)
        assertEquals("Lifts", Lifts.title)
        assertNotNull(Lifts.icon)

        assertEquals("trails", Trails.route)
        assertEquals("Trails", Trails.title)
        assertNotNull(Trails.icon)

        assertEquals("hotels", Hotels.route)
        assertEquals("Hotels", Hotels.title)
        assertNotNull(Hotels.icon)
    }
}
