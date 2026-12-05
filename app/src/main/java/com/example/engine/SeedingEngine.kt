package com.example.engine

import com.example.model.*
import java.util.UUID
import kotlin.math.ceil
import kotlin.math.min

object SeedingEngine {

    /**
     * Standard center-out swimming lane assignment order.
     * For 8 lanes: [4, 5, 3, 6, 2, 7, 1, 8]
     * For 6 lanes: [3, 4, 2, 5, 1, 6]
     * For 10 lanes: [5, 6, 4, 7, 3, 8, 2, 9, 1, 10]
     */
    fun centerOutLaneOrder(laneCount: Int): List<Int> {
        val count = laneCount.coerceIn(4, 10)
        val centerLeft = (count + 1) / 2
        val order = mutableListOf<Int>()
        order.add(centerLeft)
        var offset = 1
        while (order.size < count) {
            val right = centerLeft + offset
            if (right <= count) order.add(right)
            if (order.size < count) {
                val left = centerLeft - offset
                if (left >= 1) order.add(left)
            }
            offset++
        }
        return order
    }

    fun seedEvent(
        event: SwimEvent,
        entries: List<SwimEntry>,
        laneCount: Int,
        strategy: SeedingStrategy
    ): SwimEvent {
        val activeEntries = entries
            .filter { it.eventId == event.id && it.status == EntryStatus.ACTIVE }
            .sortedWith(
                compareBy<SwimEntry>(
                    { it.effectiveSeedTimeMs == null },
                    { it.effectiveSeedTimeMs ?: Long.MAX_VALUE },
                    { it.id }
                )
            )

        if (activeEntries.isEmpty()) {
            return event.copy(heats = emptyList(), status = EventStatus.SCHEDULED)
        }

        val roundType = when (event.heatFormat) {
            HeatFormat.TIMED_FINALS -> FinalRoundType.TIMED_FINAL
            HeatFormat.HEATS_FINALS, HeatFormat.PRELIMS_SEMIS_FINALS -> FinalRoundType.PRELIMS
        }

        val heats = buildHeats(
            eventId = event.id,
            sortedFastestFirst = activeEntries,
            laneCount = laneCount,
            roundType = roundType,
            strategy = if (roundType == FinalRoundType.TIMED_FINAL && strategy == SeedingStrategy.CIRCLE_SEED_FINALS) {
                SeedingStrategy.SLOWEST_TO_FASTEST
            } else {
                strategy
            }
        )

        return event.copy(
            heats = heats,
            status = EventStatus.SEEDING_READY
        )
    }

    fun buildHeats(
        eventId: String,
        sortedFastestFirst: List<SwimEntry>,
        laneCount: Int,
        roundType: FinalRoundType,
        strategy: SeedingStrategy
    ): List<Heat> {
        val total = sortedFastestFirst.size
        if (total == 0) return emptyList()

        val heatCount = ceil(total.toDouble() / laneCount.toDouble()).toInt().coerceAtLeast(1)
        val laneOrder = centerOutLaneOrder(laneCount)

        // Determine sizes per heat (slowest heat first index 0 .. fastest heat last index heatCount - 1)
        val sizesSlowestToFastest = MutableList(heatCount) { laneCount }
        val remainder = total % laneCount
        if (remainder != 0) {
            sizesSlowestToFastest[0] = remainder
            // Prevent a lone swimmer in Heat 1 if there are multiple heats and Heat 2 can spare one
            if (heatCount > 1 && sizesSlowestToFastest[0] < 3 && sizesSlowestToFastest[1] >= 4) {
                val needed = min(3 - sizesSlowestToFastest[0], sizesSlowestToFastest[1] - 3)
                sizesSlowestToFastest[0] += needed
                sizesSlowestToFastest[1] -= needed
            }
        }

        val heatBuckets = MutableList(heatCount) { mutableListOf<SwimEntry>() }

        when (strategy) {
            SeedingStrategy.CIRCLE_SEED_FINALS if heatCount >= 2 -> {
                val circleHeats = min(3, heatCount)
                val nonCircleCapacity = sizesSlowestToFastest.take(heatCount - circleHeats).sum()
                val circleEntriesCount = total - nonCircleCapacity
                val circlePool = sortedFastestFirst.take(circleEntriesCount)
                val earlierPool = sortedFastestFirst.drop(circleEntriesCount).reversed() // slowest first

                // Fill earlier non-circle heats slowest-to-fastest
                var idx = 0
                for (h in 0 until (heatCount - circleHeats)) {
                    val sz = sizesSlowestToFastest[h]
                    repeat(sz) {
                        if (idx < earlierPool.size) {
                            heatBuckets[h].add(earlierPool[idx++])
                        }
                    }
                }

                // Circle seed fastest entries across top circleHeats (indices: heatCount-1 down to heatCount-circleHeats)
                val targetIndices = (heatCount - 1 downTo heatCount - circleHeats).toList()
                var ptr = 0
                var round = 0
                while (ptr < circlePool.size) {
                    val targetHeatIdx = targetIndices[round % targetIndices.size]
                    if (heatBuckets[targetHeatIdx].size < sizesSlowestToFastest[targetHeatIdx]) {
                        heatBuckets[targetHeatIdx].add(circlePool[ptr++])
                    }
                    round++
                    if (round > circlePool.size * 4) break
                }
            }

            SeedingStrategy.FASTEST_TO_SLOWEST -> {
                // Fastest heat at Heat 1 (index 0)
                var ptr = 0
                val sizesFastestFirst = sizesSlowestToFastest.reversed()
                for (h in 0 until heatCount) {
                    val sz = sizesFastestFirst[h]
                    repeat(sz) {
                        if (ptr < sortedFastestFirst.size) {
                            heatBuckets[h].add(sortedFastestFirst[ptr++])
                        }
                    }
                }
            }

            else -> {
                // SLOWEST_TO_FASTEST: Heat 1 = slowest, Heat N = fastest
                val slowestFirst = sortedFastestFirst.reversed()
                var ptr = 0
                for (h in 0 until heatCount) {
                    val sz = sizesSlowestToFastest[h]
                    repeat(sz) {
                        if (ptr < slowestFirst.size) {
                            heatBuckets[h].add(slowestFirst[ptr++])
                        }
                    }
                }
            }
        }

        // Convert each bucket into a Heat with center-out lane assignments sorted fastest-in-heat first
        return heatBuckets.mapIndexed { index, bucket ->
            val heatNumber = index + 1
            val orderedInHeat = bucket.sortedWith(
                compareBy<SwimEntry>(
                    { it.effectiveSeedTimeMs == null },
                    { it.effectiveSeedTimeMs ?: Long.MAX_VALUE }
                )
            )
            val assignments = orderedInHeat.mapIndexed { pos, entry ->
                LaneAssignment(
                    laneNumber = laneOrder[pos],
                    entryId = entry.id,
                    roundType = roundType,
                    heatNumber = heatNumber,
                    status = EntryStatus.ACTIVE
                )
            }.sortedBy { it.laneNumber }

            Heat(
                id = "heat_${eventId}_${roundType.shortCode}_$heatNumber",
                eventId = eventId,
                heatNumber = heatNumber,
                roundType = roundType,
                lanes = assignments
            )
        }
    }

    /**
     * Generates A / B / C Finals (or Semifinals) from completed Preliminaries heats.
     */
    fun generateFinalsFromPrelims(
        event: SwimEvent,
        entriesById: Map<String, SwimEntry>,
        laneCount: Int
    ): SwimEvent {
        val prelimLanes = event.heats
            .filter { it.roundType == FinalRoundType.PRELIMS }
            .flatMap { it.lanes }
            .filter { lane ->
                val entry = entriesById[lane.entryId]
                lane.status == EntryStatus.ACTIVE &&
                    lane.resultTimeMs != null &&
                    entry != null &&
                    entry.status == EntryStatus.ACTIVE &&
                    !entry.isExhibition &&
                    !entry.isTimeTrial
            }
            .sortedBy { it.resultTimeMs }

        if (prelimLanes.isEmpty()) return event

        val nonPrelimHeats = event.heats.filter { it.roundType == FinalRoundType.PRELIMS }.toMutableList()
        val laneOrder = centerOutLaneOrder(laneCount)
        val finalsRounds = listOf(FinalRoundType.FINAL_A, FinalRoundType.FINAL_B, FinalRoundType.FINAL_C)
            .take(event.finalCount.coerceIn(1, 3))

        finalsRounds.forEachIndexed { roundIdx, finalType ->
            val slice = prelimLanes.drop(roundIdx * laneCount).take(laneCount)
            if (slice.isNotEmpty()) {
                val assignments = slice.mapIndexed { pos, prelimLane ->
                    LaneAssignment(
                        laneNumber = laneOrder[pos],
                        entryId = prelimLane.entryId,
                        roundType = finalType,
                        heatNumber = 1,
                        status = EntryStatus.ACTIVE
                    )
                }.sortedBy { it.laneNumber }

                nonPrelimHeats.add(
                    Heat(
                        id = "heat_${event.id}_${finalType.shortCode}_1_${UUID.randomUUID().toString().take(4)}",
                        eventId = event.id,
                        heatNumber = 1,
                        roundType = finalType,
                        lanes = assignments
                    )
                )
            }
        }

        return event.copy(
            heats = nonPrelimHeats,
            status = EventStatus.SEEDING_READY
        )
    }

    fun swapLanes(
        event: SwimEvent,
        heatIdA: String,
        laneNumA: Int,
        heatIdB: String,
        laneNumB: Int
    ): SwimEvent {
        if (heatIdA == heatIdB && laneNumA == laneNumB) return event
        val heatA = event.heats.find { it.id == heatIdA } ?: return event
        val heatB = event.heats.find { it.id == heatIdB } ?: return event
        val assignA = heatA.lanes.find { it.laneNumber == laneNumA }
        val assignB = heatB.lanes.find { it.laneNumber == laneNumB }
        if (assignA == null && assignB == null) return event

        val updatedHeats = event.heats.map { heat ->
            when (heat.id) {
                heatIdA if heatIdA == heatIdB -> {
                    val others = heat.lanes.filter { it.laneNumber != laneNumA && it.laneNumber != laneNumB }
                    val newList = others.toMutableList()
                    if (assignB != null) newList.add(assignB.copy(laneNumber = laneNumA, heatNumber = heat.heatNumber))
                    if (assignA != null) newList.add(assignA.copy(laneNumber = laneNumB, heatNumber = heat.heatNumber))
                    heat.copy(lanes = newList.sortedBy { it.laneNumber })
                }
                heatIdA -> {
                    val others = heat.lanes.filter { it.laneNumber != laneNumA }.toMutableList()
                    if (assignB != null) others.add(assignB.copy(laneNumber = laneNumA, heatNumber = heat.heatNumber, roundType = heat.roundType))
                    heat.copy(lanes = others.sortedBy { it.laneNumber })
                }
                heatIdB -> {
                    val others = heat.lanes.filter { it.laneNumber != laneNumB }.toMutableList()
                    if (assignA != null) others.add(assignA.copy(laneNumber = laneNumB, heatNumber = heat.heatNumber, roundType = heat.roundType))
                    heat.copy(lanes = others.sortedBy { it.laneNumber })
                }
                else -> heat
            }
        }
        return event.copy(heats = updatedHeats)
    }
}
