package com.drdisagree.inventor.tech.cloud.drive.presentation.files

import androidx.compose.ui.unit.dp
import com.drdisagree.inventor.tech.cloud.drive.presentation.files.components.fitGridColumns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilesGridFitTest {

    @Test
    fun `a wide window fills with small tiles instead of three columns`() {
        assertEquals(9, fitGridColumns(1440.dp, gridSize = 3))
    }

    @Test
    fun `zooming out adds columns and zooming in removes them`() {
        val window = 1440.dp
        assertTrue(fitGridColumns(window, 6) > fitGridColumns(window, 3))
        assertTrue(fitGridColumns(window, 3) > fitGridColumns(window, 2))
    }

    @Test
    fun `a tiny window keeps at least one column`() {
        assertEquals(1, fitGridColumns(80.dp, gridSize = 3))
    }
}
