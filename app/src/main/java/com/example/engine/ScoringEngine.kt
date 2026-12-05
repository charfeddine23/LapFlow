package com.example.engine

import com.example.model.*
import com.example.util.TimeFormatters

object ScoringEngine {

    fun computeStandings(workspace: MeetWorkspace): Pair<List<ClubStanding>, List<SwimmerHighPoint>> {
        val config = workspace.scoringConfig
        val clubsById = workspace.clubs.associateBy { it.id }
        val swimmersById = workspace.swimmers.associateBy { it.id }
        val entriesById = workspace.entries.associateBy { it.id }

        val clubGold = mutableMapOf<String, Int>()
        val clubSilver = mutableMapOf<String, Int>()
        val clubBronze = mutableMapOf<String, Int>()
        val clubIndivPts = mutableMapOf<String, Double>()
        val clubRelayPts = mutableMapOf<String, Double>()

        val swimmerPts = mutableMapOf<String, Double>()
        val swimmerGold = mutableMapOf<String, Int>()
        val swimmerSilver = mutableMapOf<String, Int>()
        val swimmerBronze = mutableMapOf<String, Int>()

        val officialEvents = workspace.events.filter {
            it.status == EventStatus.OFFICIAL || it.status == EventStatus.COMPLETED
        }

        for (event in officialEvents) {
            val scoringRounds = when (event.heatFormat) {
                HeatFormat.TIMED_FINALS -> listOf(FinalRoundType.TIMED_FINAL)
                HeatFormat.HEATS_FINALS, HeatFormat.PRELIMS_SEMIS_FINALS ->
                    listOf(FinalRoundType.FINAL_A, FinalRoundType.FINAL_B, FinalRoundType.FINAL_C)
            }

            // Build overall final ranking across rounds (A Final 1..lanes, B Final next, etc.)
            val rankedLanes = mutableListOf<Pair<Int, LaneAssignment>>()
            var roundOffset = 0
            for (round in scoringRounds) {
                val lanesInRound = event.heats
                    .filter { it.roundType == round }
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

                var lastTime: Long? = null
                var localRank = 0
                lanesInRound.forEachIndexed { idx, lane ->
                    val t = lane.resultTimeMs!!
                    if (lastTime == null || t != lastTime) {
                        localRank = idx + 1
                        lastTime = t
                    }
                    rankedLanes.add((roundOffset + localRank) to lane)
                }
                if (lanesInRound.isNotEmpty()) {
                    roundOffset += workspace.meet.laneCount
                }
            }

            // Group ties by overall rank to split points accurately
            val clubScorersCount = mutableMapOf<String, Int>()
            val maxPerClub = if (event.isRelay) config.maxRelayScorersPerClub else config.maxIndividualScorersPerClub
            val multiplier = if (event.isRelay) config.relayMultiplier else 1.0

            val byRank = rankedLanes.groupBy { it.first }
            byRank.toSortedMap().forEach { (rank, tiedList) ->
                val tieSize = tiedList.size
                val basePointsForTiedSlots = if (config.splitPointsOnTie) {
                    val sum = (rank until (rank + tieSize)).sumOf { slot ->
                        config.individualPoints.getOrElse(slot - 1) { 0.0 }
                    }
                    (sum / tieSize) * multiplier
                } else {
                    config.individualPoints.getOrElse(rank - 1) { 0.0 } * multiplier
                }

                for ((_, lane) in tiedList) {
                    val entry = entriesById[lane.entryId] ?: continue
                    val clubId = entry.clubId

                    // Medals count for top 3 overall
                    when (rank) {
                        1 -> clubGold[clubId] = (clubGold[clubId] ?: 0) + 1
                        2 -> clubSilver[clubId] = (clubSilver[clubId] ?: 0) + 1
                        3 -> clubBronze[clubId] = (clubBronze[clubId] ?: 0) + 1
                    }

                    val currentCount = clubScorersCount[clubId] ?: 0
                    val awarded = if (currentCount < maxPerClub) basePointsForTiedSlots else 0.0
                    if (awarded > 0.0) {
                        clubScorersCount[clubId] = currentCount + 1
                        if (event.isRelay) {
                            clubRelayPts[clubId] = (clubRelayPts[clubId] ?: 0.0) + awarded
                        } else {
                            clubIndivPts[clubId] = (clubIndivPts[clubId] ?: 0.0) + awarded
                        }
                    }

                    if (!event.isRelay && entry.swimmerId != null) {
                        val sId = entry.swimmerId
                        val indivPts = basePointsForTiedSlots
                        swimmerPts[sId] = (swimmerPts[sId] ?: 0.0) + indivPts
                        when (rank) {
                            1 -> swimmerGold[sId] = (swimmerGold[sId] ?: 0) + 1
                            2 -> swimmerSilver[sId] = (swimmerSilver[sId] ?: 0) + 1
                            3 -> swimmerBronze[sId] = (swimmerBronze[sId] ?: 0) + 1
                        }
                    }
                }
            }
        }

        val clubStandingsRaw = workspace.clubs.map { club ->
            val iPts = clubIndivPts[club.id] ?: 0.0
            val rPts = clubRelayPts[club.id] ?: 0.0
            ClubStanding(
                rank = 0,
                club = club,
                gold = clubGold[club.id] ?: 0,
                silver = clubSilver[club.id] ?: 0,
                bronze = clubBronze[club.id] ?: 0,
                individualPoints = iPts,
                relayPoints = rPts,
                totalPoints = iPts + rPts
            )
        }.sortedWith(
            compareByDescending<ClubStanding> { it.totalPoints }
                .thenByDescending { it.gold }
                .thenByDescending { it.silver }
                .thenByDescending { it.bronze }
                .thenBy { it.club.name }
        ).mapIndexed { idx, standing -> standing.copy(rank = idx + 1) }

        val highPointsRaw = workspace.swimmers.mapNotNull { swimmer ->
            val pts = swimmerPts[swimmer.id] ?: 0.0
            val g = swimmerGold[swimmer.id] ?: 0
            val s = swimmerSilver[swimmer.id] ?: 0
            val b = swimmerBronze[swimmer.id] ?: 0
            if (pts <= 0.0 && g == 0 && s == 0 && b == 0) return@mapNotNull null
            val age = TimeFormatters.calculateAgeOnDate(swimmer.birthDateIso, workspace.meet.ageCutoffDateIso)
            SwimmerHighPoint(
                rank = 0,
                swimmer = swimmer,
                club = clubsById[swimmer.clubId],
                ageGroupCode = TimeFormatters.ageGroupCodeForAge(age),
                totalPoints = pts,
                gold = g,
                silver = s,
                bronze = b
            )
        }.sortedWith(
            compareByDescending<SwimmerHighPoint> { it.totalPoints }
                .thenByDescending { it.gold }
                .thenByDescending { it.silver }
                .thenBy { it.swimmer.lastName }
        ).mapIndexed { idx, hp -> hp.copy(rank = idx + 1) }

        return clubStandingsRaw to highPointsRaw
    }
}
