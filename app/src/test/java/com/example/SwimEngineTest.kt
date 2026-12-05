package com.example

import com.example.data.SampleMeetData
import com.example.engine.*
import com.example.model.*
import com.example.util.TimeFormatters
import org.junit.Assert.*
import org.junit.Test

class SwimEngineTest {

    @Test
    fun timeParserAndFormatter_handleStandardAndShorthandInputs() {
        assertEquals(54_320L, TimeFormatters.parseSwimTimeMs("54.32"))
        assertEquals(62_450L, TimeFormatters.parseSwimTimeMs("1:02.45"))
        assertEquals(62_450L, TimeFormatters.parseSwimTimeMs("10245"))
        assertNull(TimeFormatters.parseSwimTimeMs("NT"))
        assertEquals("54.32", TimeFormatters.formatSwimTime(54_320L))
        assertEquals("1:02.45", TimeFormatters.formatSwimTime(62_450L))
        assertEquals("NT", TimeFormatters.formatSwimTime(null))
    }

    @Test
    fun seedingEngine_assignsCenterOutLanesAndCircleSeedsTopHeats() {
        assertEquals(listOf(4, 5, 3, 6, 2, 7, 1, 8), SeedingEngine.centerOutLaneOrder(8))

        val event = SwimEvent(
            id = "ev_test",
            eventNumber = 9,
            sessionId = "s1",
            distanceMeters = 100,
            stroke = Stroke.FREESTYLE,
            gender = Gender.MEN,
            ageGroupCode = "SENIOR",
            heatFormat = HeatFormat.HEATS_FINALS
        )
        val entries = (1..18).map { i ->
            SwimEntry(
                id = "e_$i",
                eventId = "ev_test",
                clubId = "club_aqua",
                swimmerId = "sw_$i",
                entryTimeMs = 47_000L + (i * 400L)
            )
        }

        val seeded = SeedingEngine.seedEvent(event, entries, 8, SeedingStrategy.CIRCLE_SEED_FINALS)
        assertEquals(3, seeded.heats.size)
        // Fastest entry (e_1) must be in Heat 3 Lane 4 (center lane of final heat)
        val heat3Lane4 = seeded.heats[2].lanes.find { it.laneNumber == 4 }
        assertEquals("e_1", heat3Lane4?.entryId)
        // Second fastest (e_2) should circle seed into Heat 2 Lane 4
        val heat2Lane4 = seeded.heats[1].lanes.find { it.laneNumber == 4 }
        assertEquals("e_2", heat2Lane4?.entryId)
    }

    @Test
    fun resultsEngine_calculatesTiesBrokenRecordsAndParsesElectronicFeed() {
        val ws = SampleMeetData.createSampleWorkspace()
        val ev1 = ws.events.first { it.id == "ev_1" }
        val finalA = ev1.heats.first { it.roundType == FinalRoundType.FINAL_A }

        // Entry e1_1 swam 47.24 breaking MR (47.65)
        val winner = finalA.lanes.find { it.entryId == "e1_1" }!!
        assertEquals(1, winner.place)
        assertTrue(winner.brokenRecords.contains(RecordLevel.MEET))

        // Entries e1_3 and e1_4 tied at 48.11 for 3rd place
        val tieA = finalA.lanes.find { it.entryId == "e1_3" }!!
        val tieB = finalA.lanes.find { it.entryId == "e1_4" }!!
        assertEquals(3, tieA.place)
        assertEquals(3, tieB.place)

        // Test electronic timing packet parser
        val packet = "TIMING|SOURCE=OMEGA_ARES21|EVENT=3|ROUND=TF|HEAT=1|L4=1:05.12(30.40,1:05.12)|RT4=0.62|L5=DQ:SW7.6"
        val parsed = ResultsAndTimingEngine.parseTimingPayload(packet).getOrThrow()
        assertEquals(1, parsed.size)
        assertEquals(3, parsed[0].eventNumber)
        assertEquals(65_120L, parsed[0].laneResults.first { it.laneNumber == 4 }.resultTimeMs)
        assertEquals(EntryStatus.DQ, parsed[0].laneResults.first { it.laneNumber == 5 }.status)
    }

    @Test
    fun scoringEngine_andReportGenerator_produceValidStandingsAndExports() {
        val ws = SampleMeetData.createSampleWorkspace()
        val (standings, highPoints) = ScoringEngine.computeStandings(ws)
        assertTrue(standings.isNotEmpty())
        assertTrue(standings.first().totalPoints > 0.0)
        assertTrue(highPoints.isNotEmpty())

        val lenex = ReportGenerator.generateLenexLikeXml(ws)
        assertTrue(lenex.contains("<LENEX version=\"3.0\">"))
        val json = ReportGenerator.exportWorkspaceJson(ws)
        val roundTrip = ReportGenerator.importWorkspaceJson(json).getOrThrow()
        assertEquals(ws.meet.name, roundTrip.meet.name)
    }

    @Test
    fun appUpdateChecker_comparesSemanticVersionsCorrectly() {
        assertEquals("1.0.3", AppUpdateChecker.normalizeVersion("v1.0.3"))
        assertEquals("2.1.0", AppUpdateChecker.normalizeVersion("V2.1.0-rc1"))
        assertTrue(AppUpdateChecker.isNewerVersion("v1.0.3", "1.0.2"))
        assertTrue(AppUpdateChecker.isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(AppUpdateChecker.isNewerVersion("2.0.0", "1.9.9"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.0.2", "1.0.2"))
        assertFalse(AppUpdateChecker.isNewerVersion("1.0.1", "1.0.2"))
    }
}
