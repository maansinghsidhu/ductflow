package com.northfield.ductflow.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleCodecTest {
    @Test
    fun sanitizeCsvCellNeutralizesFormulaPrefixes() {
        assertEquals("'=SUM(A1:A2)", ScheduleCodec.sanitizeCsvCell("=SUM(A1:A2)"))
        assertEquals("'+cmd", ScheduleCodec.sanitizeCsvCell("+cmd"))
        assertEquals("'-100", ScheduleCodec.sanitizeCsvCell("-100"))
        assertEquals("'@evil", ScheduleCodec.sanitizeCsvCell("@evil"))
        assertEquals("\"'=1+1,2\"", ScheduleCodec.sanitizeCsvCell("=1+1,2"))
        assertEquals("Great Room", ScheduleCodec.sanitizeCsvCell("Great Room"))
    }

    @Test
    fun csvExportContainsSanitizedRoomAndTrunkSummary() {
        val project = HvacProject(id = "p1", name = "=EvilProject")
        val room = RoomBlock(id = "r1", projectId = "p1", name = "Main, Suite", floorAreaSqFt = 320.0)
        val summary = ManualJEngine.calculateProjectSummary(project, listOf(room))

        val csv = ScheduleCodec.exportCsv(summary)
        assertTrue(csv.contains("'=EvilProject"))
        assertTrue(csv.contains("\"Main, Suite\""))
        assertTrue(csv.contains("TOTAL MAIN TRUNK"))
    }

    @Test
    fun jsonExportAndImportRoundTripWithBoundsChecks() {
        val project = HvacProject(id = "p1", name = "Oakridge")
        val room = RoomBlock(id = "r1", projectId = "p1", name = "Kitchen", floorAreaSqFt = 280.0)
        val json = ScheduleCodec.exportProjectJson(listOf(project), listOf(room), 1_700_000_000_000L)

        val imported = ScheduleCodec.importProjectJson(json)
        assertTrue(imported.isSuccess)
        val payload = imported.getOrThrow()
        assertEquals(1, payload.projects.size)
        assertEquals(1, payload.rooms.size)
        assertEquals("Kitchen", payload.rooms.first().name)

        val oversized = "a".repeat(ScheduleCodec.MAX_IMPORT_JSON_BYTES + 64)
        val rejected = ScheduleCodec.importProjectJson(oversized)
        assertFalse(rejected.isSuccess)
    }
}
