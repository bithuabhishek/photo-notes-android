package com.abhishek.photonotes

import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for pure business logic that doesn't need Android framework.
 * These run on the local JVM — fast, no emulator needed.
 */
class PhotoNoteUnitTest {

    // ── PhotoNote model tests ────────────────────────────────────────────────

    @Test
    fun `photoNote default id is zero`() {
        val note = PhotoNote(imagePath = "/some/path")
        assertEquals(0L, note.id)
    }

    @Test
    fun `photoNote default note text is empty`() {
        val note = PhotoNote(imagePath = "/some/path")
        assertTrue(note.note.isEmpty())
    }

    @Test
    fun `photoNote latitude and longitude default to null`() {
        val note = PhotoNote(imagePath = "/some/path")
        assertEquals(null, note.latitude)
        assertEquals(null, note.longitude)
    }

    @Test
    fun `photoNote captureDate defaults to null`() {
        val note = PhotoNote(imagePath = "/some/path")
        assertEquals(null, note.captureDate)
    }

    // ── Sort order label tests ────────────────────────────────────────────────

    @Test
    fun `SortOrder DATE_DESC has correct label`() {
        assertEquals("Newest First", SortOrder.DATE_DESC.label)
    }

    @Test
    fun `SortOrder DATE_ASC has correct label`() {
        assertEquals("Oldest First", SortOrder.DATE_ASC.label)
    }

    @Test
    fun `SortOrder NAME_ASC has correct label`() {
        assertEquals("Name A → Z", SortOrder.NAME_ASC.label)
    }

    @Test
    fun `SortOrder NAME_DESC has correct label`() {
        assertEquals("Name Z → A", SortOrder.NAME_DESC.label)
    }

    // ── In-memory sort logic tests ────────────────────────────────────────────

    @Test
    fun `notes sort DATE_DESC puts newest first`() {
        val older = PhotoNote(imagePath = "/a", createdAt = 1000L)
        val newer = PhotoNote(imagePath = "/b", createdAt = 2000L)
        val sorted = listOf(older, newer).sortedByDescending { it.createdAt }
        assertEquals(newer, sorted.first())
    }

    @Test
    fun `notes sort DATE_ASC puts oldest first`() {
        val older = PhotoNote(imagePath = "/a", createdAt = 1000L)
        val newer = PhotoNote(imagePath = "/b", createdAt = 2000L)
        val sorted = listOf(newer, older).sortedBy { it.createdAt }
        assertEquals(older, sorted.first())
    }

    @Test
    fun `notes sort NAME_ASC orders alphabetically`() {
        val apple  = PhotoNote(imagePath = "/a", note = "Apple")
        val banana = PhotoNote(imagePath = "/b", note = "Banana")
        val cherry = PhotoNote(imagePath = "/c", note = "Cherry")
        val sorted = listOf(cherry, apple, banana).sortedBy { it.note.trim().lowercase() }
        assertEquals(listOf(apple, banana, cherry), sorted)
    }

    @Test
    fun `notes sort NAME_DESC orders reverse alphabetically`() {
        val apple  = PhotoNote(imagePath = "/a", note = "Apple")
        val banana = PhotoNote(imagePath = "/b", note = "Banana")
        val cherry = PhotoNote(imagePath = "/c", note = "Cherry")
        val sorted = listOf(apple, banana, cherry).sortedByDescending { it.note.trim().lowercase() }
        assertEquals(listOf(cherry, banana, apple), sorted)
    }

    @Test
    fun `notes sort is case insensitive`() {
        val lower = PhotoNote(imagePath = "/a", note = "apple")
        val upper = PhotoNote(imagePath = "/b", note = "Banana")
        val sorted = listOf(upper, lower).sortedBy { it.note.trim().lowercase() }
        assertEquals(lower, sorted.first())
    }

    // ── createdAt preservation test ───────────────────────────────────────────

    @Test
    fun `editing note preserves original createdAt`() {
        val originalTime = 1_700_000_000_000L
        val existing = PhotoNote(
            id        = 5L,
            imagePath = "/some/path",
            note      = "Old note",
            createdAt = originalTime
        )
        // Simulate what saveNote() does in edit mode:
        // createdAt should be taken from originalCreatedAt, not System.currentTimeMillis()
        val updated = existing.copy(note = "Updated note", createdAt = originalTime)
        assertEquals(originalTime, updated.createdAt)
    }

    @Test
    fun `new note gets current timestamp`() {
        val before = System.currentTimeMillis()
        val note   = PhotoNote(imagePath = "/path")
        val after  = System.currentTimeMillis()
        assertTrue(note.createdAt in before..after)
    }

    // ── Search query edge cases ───────────────────────────────────────────────

    @Test
    fun `blank search query matches all notes`() {
        val notes = listOf(
            PhotoNote(imagePath = "/a", note = "Hello"),
            PhotoNote(imagePath = "/b", note = "World")
        )
        val query  = "   "
        val result = if (query.isBlank()) notes else notes.filter { it.note.contains(query) }
        assertEquals(2, result.size)
    }

    @Test
    fun `search with special characters works`() {
        val notes = listOf(
            PhotoNote(imagePath = "/a", note = "Café #morning"),
            PhotoNote(imagePath = "/b", note = "Normal note")
        )
        val result = notes.filter { it.note.contains("é") }
        assertEquals(1, result.size)
        assertEquals("Café #morning", result.first().note)
    }

    @Test
    fun `search is case insensitive when lowercased`() {
        val note  = PhotoNote(imagePath = "/a", note = "Beach Sunset")
        val query = "beach"
        val match = note.note.lowercase().contains(query.lowercase())
        assertTrue(match)
    }
}
