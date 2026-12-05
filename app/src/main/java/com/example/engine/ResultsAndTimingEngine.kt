package com.example.engine

import com.example.model.*
import com.example.util.TimeFormatters
import kotlin.random.Random

object ResultsAndTimingEngine {

    /**
     * Recalculates places, automatic ties, and broken/tied records for all heats in a given roundType.
     */
    fun recalculateRoundPlacesAndRecords(
        event: SwimEvent,
        roundType: FinalRoundType,
        course: CourseType,
        entriesById: Map<String, SwimEntry>,
        records: List<SwimRecord>
    ): SwimEvent {
        val roundLanes = event.heats
            .filter { it.roundType == roundType }
            .flatMap { it.lanes }

        val eligibleForPlace = roundLanes.filter { lane ->
            val entry = entriesById[lane.entryId]
            lane.status == EntryStatus.ACTIVE &&
                lane.resultTimeMs != null &&
                entry != null &&
                entry.status == EntryStatus.ACTIVE &&
                !entry.isExhibition &&
                !entry.isTimeTrial
        }.sortedBy { it.resultTimeMs }

        // Place map by entryId with standard tie handling (1, 2, 2, 4)
        val placeMap = mutableMapOf<String, Int>()
        var lastTime: Long? = null
        var currentRank = 0
        eligibleForPlace.forEachIndexed { index, lane ->
            val time = lane.resultTimeMs!!
            if (lastTime == null || time != lastTime) {
                currentRank = index + 1
                lastTime = time
            }
            placeMap[lane.entryId] = currentRank
        }

        // Matching records for this event
        val matchingRecords = records.filter { rec ->
            rec.course == course &&
                rec.distanceMeters == event.distanceMeters &&
                rec.stroke == event.stroke &&
                rec.gender == event.gender &&
                (rec.ageGroupCode == event.ageGroupCode || rec.ageGroupCode == "OPEN" || event.ageGroupCode == "SENIOR")
        }

        val updatedHeats = event.heats.map { heat ->
            if (heat.roundType != roundType) {
                heat
            } else {
                val updatedLanes = heat.lanes.map { lane ->
                    val entry = entriesById[lane.entryId]
                    val time = lane.resultTimeMs
                    val validTimed = lane.status == EntryStatus.ACTIVE &&
                        time != null &&
                        (entry?.status ?: EntryStatus.ACTIVE) == EntryStatus.ACTIVE

                    val broken = if (validTimed && time != null && entry?.isExhibition != true) {
                        matchingRecords.filter { time < it.timeMs }.map { it.level }.distinct()
                    } else emptyList()

                    val tied = if (validTimed && time != null && entry?.isExhibition != true) {
                        matchingRecords.filter { time == it.timeMs }.map { it.level }.distinct()
                    } else emptyList()

                    lane.copy(
                        place = if (validTimed) placeMap[lane.entryId] else null,
                        brokenRecords = broken,
                        tiedRecords = tied
                    )
                }
                val anyTimed = updatedLanes.any { it.resultTimeMs != null || it.status != EntryStatus.ACTIVE }
                heat.copy(
                    lanes = updatedLanes,
                    isCompleted = anyTimed && updatedLanes.all { it.resultTimeMs != null || it.status != EntryStatus.ACTIVE }
                )
            }
        }

        val nextStatus = when {
            event.status == EventStatus.OFFICIAL || event.status == EventStatus.COMPLETED -> event.status
            updatedHeats.any { it.lanes.any { l -> l.resultTimeMs != null || l.status != EntryStatus.ACTIVE } } -> EventStatus.IN_PROGRESS
            else -> event.status
        }

        return event.copy(heats = updatedHeats, status = nextStatus)
    }

    /**
     * Generates a realistic simulated electronic timing packet (Omega/ALGE/Colorado style)
     * for the specified heat, based on seed times with realistic splits and reaction times.
     */
    fun generateSimulatedTimingPacket(
        event: SwimEvent,
        heat: Heat,
        entriesById: Map<String, SwimEntry>,
        vendorTag: String = "OMEGA_ARES21"
    ): String {
        val parts = mutableListOf(
            "TIMING",
            "SOURCE=$vendorTag",
            "EVENT=${event.eventNumber}",
            "ROUND=${heat.roundType.shortCode}",
            "HEAT=${heat.heatNumber}"
        )

        val splitLegs = (event.distanceMeters / 50).coerceAtLeast(1)
        val rng = Random(System.currentTimeMillis())

        heat.lanes.sortedBy { it.laneNumber }.forEach { lane ->
            val entry = entriesById[lane.entryId]
            val baseMs = entry?.effectiveSeedTimeMs ?: (event.distanceMeters * 580L)
            // Realistic +/- 2.5% performance variance around seed time
            val varianceFactor = 0.975 + (rng.nextDouble() * 0.05)
            val finalMs = ((baseMs * varianceFactor) / 10L).toLong() * 10L
            val reactionMs = (580L + rng.nextLong(170L))

            val splits = mutableListOf<String>()
            var cumulative = 0L
            for (leg in 1..splitLegs) {
                if (leg == splitLegs) {
                    splits.add(TimeFormatters.formatSwimTime(finalMs))
                } else {
                    val legShare = if (leg == 1) (finalMs * 0.475 / (splitLegs / 2.0)).toLong() else (finalMs - cumulative) / (splitLegs - leg + 1)
                    cumulative += ((legShare / 10L) * 10L)
                    splits.add(TimeFormatters.formatSwimTime(cumulative))
                }
            }

            val finalStr = TimeFormatters.formatSwimTime(finalMs)
            val rtStr = String.format(java.util.Locale.US, "%.2f", reactionMs / 1000.0)
            parts.add("L${lane.laneNumber}=$finalStr(${splits.joinToString(",")})")
            parts.add("RT${lane.laneNumber}=$rtStr")
        }

        return parts.joinToString("|")
    }

    data class ParsedLaneTiming(
        val laneNumber: Int,
        val resultTimeMs: Long? = null,
        val splitsMs: List<Long> = emptyList(),
        val reactionTimeMs: Long? = null,
        val status: EntryStatus = EntryStatus.ACTIVE,
        val dqCode: String? = null
    )

    data class ParsedTimingFeed(
        val source: String,
        val eventNumber: Int?,
        val roundShortCode: String?,
        val heatNumber: Int?,
        val laneResults: List<ParsedLaneTiming>
    )

    /**
     * Parses either Omega/ALGE pipe-delimited timing packets OR CSV lines:
     * Pipe format: TIMING|SOURCE=OMEGA_ARES21|EVENT=3|ROUND=TF|HEAT=1|L4=53.84(25.91,53.84)|RT4=0.64|L5=DQ:SW7.6
     * CSV format: eventNumber,heatNumber,lane,time,splits(; separated),status,dqCode
     */
    fun parseTimingPayload(payload: String): Result<List<ParsedTimingFeed>> {
        val trimmed = payload.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Timing payload is empty"))

        return runCatching {
            if (trimmed.startsWith("TIMING|") || "|" in trimmed) {
                val feeds = trimmed.lines().filter { it.isNotBlank() }.map { line ->
                    parsePipeLine(line.trim())
                }
                feeds
            } else {
                parseCsvLines(trimmed)
            }
        }
    }

    private fun parsePipeLine(line: String): ParsedTimingFeed {
        val tokens = line.split("|")
        var source = "ELECTRONIC_TIMER"
        var eventNum: Int? = null
        var roundCode: String? = null
        var heatNum: Int? = null
        val lanesMap = mutableMapOf<Int, ParsedLaneTiming>()

        for (token in tokens) {
            if ("=" !in token) continue
            val (key, value) = token.split("=", limit = 2)
            when {
                key.equals("SOURCE", ignoreCase = true) -> source = value.trim()
                key.equals("EVENT", ignoreCase = true) -> eventNum = value.trim().toIntOrNull()
                key.equals("ROUND", ignoreCase = true) -> roundCode = value.trim().uppercase()
                key.equals("HEAT", ignoreCase = true) -> heatNum = value.trim().toIntOrNull()
                key.uppercase().startsWith("RT") -> {
                    val lane = key.drop(2).toIntOrNull() ?: continue
                    val sec = value.trim().toDoubleOrNull() ?: continue
                    val existing = lanesMap[lane] ?: ParsedLaneTiming(lane)
                    lanesMap[lane] = existing.copy(reactionTimeMs = Math.round(sec * 1000.0))
                }
                key.uppercase().startsWith("L") -> {
                    val lane = key.drop(1).toIntOrNull() ?: continue
                    val existing = lanesMap[lane] ?: ParsedLaneTiming(lane)
                    val valUpper = value.trim().uppercase()
                    when {
                        valUpper.startsWith("DQ") -> {
                            val code = value.substringAfter(":", "SW 4.4").trim()
                            lanesMap[lane] = existing.copy(status = EntryStatus.DQ, dqCode = code, resultTimeMs = null)
                        }
                        valUpper == "NS" || valUpper == "DNS" -> {
                            lanesMap[lane] = existing.copy(status = EntryStatus.NO_SHOW, resultTimeMs = null)
                        }
                        valUpper == "SCR" -> {
                            lanesMap[lane] = existing.copy(status = EntryStatus.SCRATCHED, resultTimeMs = null)
                        }
                        else -> {
                            val mainPart = value.substringBefore("(").trim()
                            val splitsPart = if ("(" in value && ")" in value) {
                                value.substringAfter("(").substringBefore(")")
                                    .split(",")
                                    .mapNotNull { TimeFormatters.parseSwimTimeMs(it.trim()) }
                            } else emptyList()
                            val timeMs = TimeFormatters.parseSwimTimeMs(mainPart)
                            lanesMap[lane] = existing.copy(
                                resultTimeMs = timeMs,
                                splitsMs = splitsPart,
                                status = EntryStatus.ACTIVE
                            )
                        }
                    }
                }
            }
        }

        return ParsedTimingFeed(
            source = source,
            eventNumber = eventNum,
            roundShortCode = roundCode,
            heatNumber = heatNum,
            laneResults = lanesMap.values.sortedBy { it.laneNumber }
        )
    }

    private fun parseCsvLines(csv: String): List<ParsedTimingFeed> {
        val grouped = mutableMapOf<Pair<Int?, Int?>, MutableList<ParsedLaneTiming>>()
        csv.lines().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#") || line.lowercase().startsWith("event")) return@forEach
            val cols = line.split(",").map { it.trim() }
            if (cols.size < 4) return@forEach
            val eventNum = cols[0].toIntOrNull()
            val heatNum = cols[1].toIntOrNull()
            val laneNum = cols[2].toIntOrNull() ?: return@forEach
            val rawTime = cols[3]
            val splits = cols.getOrNull(4)?.split(";")?.mapNotNull { TimeFormatters.parseSwimTimeMs(it) } ?: emptyList()
            val statusStr = cols.getOrNull(5)?.uppercase() ?: "OK"
            val dqCode = cols.getOrNull(6)?.takeIf { it.isNotBlank() }

            val status = when (statusStr) {
                "DQ" -> EntryStatus.DQ
                "NS", "DNS" -> EntryStatus.NO_SHOW
                "SCR" -> EntryStatus.SCRATCHED
                else -> EntryStatus.ACTIVE
            }

            grouped.getOrPut(eventNum to heatNum) { mutableListOf() }.add(
                ParsedLaneTiming(
                    laneNumber = laneNum,
                    resultTimeMs = if (status == EntryStatus.ACTIVE) TimeFormatters.parseSwimTimeMs(rawTime) else null,
                    splitsMs = splits,
                    status = status,
                    dqCode = dqCode
                )
            )
        }

        return grouped.map { (key, lanes) ->
            ParsedTimingFeed(
                source = "CSV_IMPORT",
                eventNumber = key.first,
                roundShortCode = null,
                heatNumber = key.second,
                laneResults = lanes.sortedBy { it.laneNumber }
            )
        }
    }
}
