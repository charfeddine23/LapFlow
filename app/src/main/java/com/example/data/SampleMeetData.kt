package com.example.data

import com.example.engine.ResultsAndTimingEngine
import com.example.engine.SeedingEngine
import com.example.model.*

object SampleMeetData {

    fun createSampleWorkspace(): MeetWorkspace {
        val meet = Meet(
            id = "meet_winter_metro_2026",
            name = "2026 Winter Metro Aquatics Invitational",
            venue = "Metro Olympic Aquatic Center",
            city = "London",
            startDateIso = "2026-12-05",
            endDateIso = "2026-12-06",
            ageCutoffDateIso = "2026-12-31",
            course = CourseType.SCM_25,
            ruleset = MeetRuleset.FINA_AQUATICS,
            laneCount = 8,
            seedingStrategy = SeedingStrategy.CIRCLE_SEED_FINALS
        )

        val sessions = listOf(
            Session("sess_1", 1, "Day 1 Morning Prelims", "2026-12-05", "07:30", "08:45"),
            Session("sess_2", 2, "Day 1 Evening Finals", "2026-12-05", "16:30", "17:45"),
            Session("sess_3", 3, "Day 2 Timed Finals & Relays", "2026-12-06", "08:00", "09:15")
        )

        val clubs = listOf(
            Club("club_aqua", "AQUA", "Aquatics Metro SC", "Metro", "GBR"),
            Club("club_wave", "WAVE", "Pacific Wave Swim Club", "West Coast", "USA"),
            Club("club_trid", "TRID", "Trident Performance", "Thames", "GBR"),
            Club("club_orca", "ORCA", "Orca Elite Aquatics", "North", "CAN"),
            Club("club_nova", "NOVA", "Nova Dolphins", "Midlands", "GBR"),
            Club("club_apex", "APEX", "Apex Swim Academy", "East", "AUS")
        )

        val swimmers = listOf(
            // Senior Men
            Swimmer("sw_m1", "club_aqua", "Liam", "Henderson", "2003-04-12", Gender.MEN, "FINA-88201"),
            Swimmer("sw_m2", "club_wave", "Ethan", "Morales", "2002-09-21", Gender.MEN, "USA-77102"),
            Swimmer("sw_m3", "club_trid", "Oliver", "Bennett", "2004-01-19", Gender.MEN, "GBR-66410"),
            Swimmer("sw_m4", "club_orca", "Noah", "Tremblay", "2001-11-03", Gender.MEN, "CAN-55190"),
            Swimmer("sw_m5", "club_nova", "Lucas", "Patel", "2005-06-15", Gender.MEN, "GBR-44912"),
            Swimmer("sw_m6", "club_apex", "Jack", "Callaghan", "2003-08-29", Gender.MEN, "AUS-33201"),
            Swimmer("sw_m7", "club_aqua", "Mateo", "Silva", "2004-03-07", Gender.MEN, "GBR-88244"),
            Swimmer("sw_m8", "club_wave", "Caleb", "Brooks", "2002-12-18", Gender.MEN, "USA-77188"),
            Swimmer("sw_m9", "club_trid", "Henry", "Lawson", "2006-05-02", Gender.MEN, "GBR-66499"),
            Swimmer("sw_m10", "club_orca", "Julian", "Chen", "2005-02-27", Gender.MEN, "CAN-55210"),
            Swimmer("sw_m11", "club_nova", "Theo", "Kowalski", "2004-07-14", Gender.MEN, "GBR-44988"),
            Swimmer("sw_m12", "club_apex", "Dylan", "Fraser", "2003-10-08", Gender.MEN, "AUS-33275"),

            // Senior Women
            Swimmer("sw_w1", "club_aqua", "Maya", "Thornton", "2004-05-11", Gender.WOMEN, "GBR-88301"),
            Swimmer("sw_w2", "club_wave", "Chloe", "Ramirez", "2003-02-19", Gender.WOMEN, "USA-77312"),
            Swimmer("sw_w3", "club_trid", "Freya", "MacLeod", "2005-09-30", Gender.WOMEN, "GBR-66320"),
            Swimmer("sw_w4", "club_orca", "Sofia", "Bouchard", "2002-07-24", Gender.WOMEN, "CAN-55340"),
            Swimmer("sw_w5", "club_nova", "Amara", "Okafor", "2004-12-03", Gender.WOMEN, "GBR-44350"),
            Swimmer("sw_w6", "club_apex", "Sienna", "Whitaker", "2003-03-16", Gender.WOMEN, "AUS-33360"),
            Swimmer("sw_w7", "club_aqua", "Elena", "Kerr", "2006-01-22", Gender.WOMEN, "GBR-88370"),
            Swimmer("sw_w8", "club_wave", "Zoe", "Nakamura", "2004-08-05", Gender.WOMEN, "USA-77380"),

            // 15-17 Men
            Swimmer("sw_j1", "club_aqua", "Oscar", "Reid", "2010-03-14", Gender.MEN, "GBR-90101"),
            Swimmer("sw_j2", "club_trid", "Daniel", "Hughes", "2009-11-28", Gender.MEN, "GBR-90102"),
            Swimmer("sw_j3", "club_wave", "Ryan", "Cho", "2010-06-09", Gender.MEN, "USA-90103"),
            Swimmer("sw_j4", "club_orca", "Sam", "Leblanc", "2009-08-19", Gender.MEN, "CAN-90104"),
            Swimmer("sw_j5", "club_nova", "Isaac", "Ward", "2010-01-31", Gender.MEN, "GBR-90105"),
            Swimmer("sw_j6", "club_apex", "Harry", "Morton", "2009-04-25", Gender.MEN, "AUS-90106"),

            // 13-14 Women
            Swimmer("sw_g1", "club_aqua", "Lily", "Carter", "2012-07-12", Gender.WOMEN, "GBR-91201"),
            Swimmer("sw_g2", "club_wave", "Hannah", "Kim", "2013-02-05", Gender.WOMEN, "USA-91202"),
            Swimmer("sw_g3", "club_trid", "Grace", "Evans", "2012-10-17", Gender.WOMEN, "GBR-91203"),
            Swimmer("sw_g4", "club_nova", "Ruby", "Sharma", "2013-05-23", Gender.WOMEN, "GBR-91204"),
            Swimmer("sw_g5", "club_orca", "Claire", "Gagnon", "2012-09-11", Gender.WOMEN, "CAN-91205"),
            Swimmer("sw_g6", "club_apex", "Mia", "Campbell", "2013-01-08", Gender.WOMEN, "AUS-91206"),

            // 11-12 Girls
            Swimmer("sw_y1", "club_aqua", "Isla", "Murray", "2014-06-14", Gender.WOMEN, "GBR-92301"),
            Swimmer("sw_y2", "club_trid", "Poppy", "Clarke", "2015-03-22", Gender.WOMEN, "GBR-92302"),
            Swimmer("sw_y3", "club_nova", "Evie", "Wright", "2014-11-09", Gender.WOMEN, "GBR-92303"),
            Swimmer("sw_y4", "club_wave", "Ava", "Martinez", "2015-01-18", Gender.WOMEN, "USA-92304")
        )

        val records = listOf(
            SwimRecord("rec_1", RecordLevel.WORLD, CourseType.SCM_25, 100, Stroke.FREESTYLE, Gender.MEN, "SENIOR", 44_840L, "Kyle Chalmers", "AUS", "2021-10-29", "Kazan"),
            SwimRecord("rec_2", RecordLevel.NATIONAL, CourseType.SCM_25, 100, Stroke.FREESTYLE, Gender.MEN, "SENIOR", 46_120L, "Duncan Scott", "GBR", "2023-12-08", "Otopeni"),
            SwimRecord("rec_3", RecordLevel.MEET, CourseType.SCM_25, 100, Stroke.FREESTYLE, Gender.MEN, "SENIOR", 47_650L, "L. Henderson", "AQUA", "2025-12-07", "London"),
            SwimRecord("rec_4", RecordLevel.MEET, CourseType.SCM_25, 50, Stroke.BUTTERFLY, Gender.WOMEN, "13-14", 27_950L, "M. Thornton", "AQUA", "2024-12-06", "London"),
            SwimRecord("rec_5", RecordLevel.MEET, CourseType.SCM_25, 100, Stroke.BREASTSTROKE, Gender.WOMEN, "SENIOR", 65_800L, "C. Ramirez", "WAVE", "2025-12-06", "London"),
            SwimRecord("rec_6", RecordLevel.CONTINENTAL, CourseType.SCM_25, 100, Stroke.BREASTSTROKE, Gender.WOMEN, "SENIOR", 63_400L, "Ruta Meilutyte", "EUR", "2022-12-15", "Melbourne"),
            SwimRecord("rec_7", RecordLevel.MEET, CourseType.SCM_25, 200, Stroke.INDIVIDUAL_MEDLEY, Gender.MEN, "15-17", 121_400L, "O. Reid", "AQUA", "2025-12-07", "London"),
            SwimRecord("rec_8", RecordLevel.CLUB, CourseType.SCM_25, 400, Stroke.FREE_RELAY, Gender.MEN, "SENIOR", 196_500L, "Aquatics Metro A", "AQUA", "2025-12-07", "London")
        )

        // Define Events
        val ev1 = SwimEvent(
            id = "ev_1",
            eventNumber = 1,
            sessionId = "sess_1",
            distanceMeters = 100,
            stroke = Stroke.FREESTYLE,
            gender = Gender.MEN,
            ageGroupCode = "SENIOR",
            heatFormat = HeatFormat.HEATS_FINALS,
            finalCount = 2,
            status = EventStatus.OFFICIAL,
            notes = "A & B Finals contested in Session 2"
        )
        val ev2 = SwimEvent(
            id = "ev_2",
            eventNumber = 2,
            sessionId = "sess_1",
            distanceMeters = 50,
            stroke = Stroke.BUTTERFLY,
            gender = Gender.WOMEN,
            ageGroupCode = "13-14",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.OFFICIAL
        )
        val ev3 = SwimEvent(
            id = "ev_3",
            eventNumber = 3,
            sessionId = "sess_1",
            distanceMeters = 100,
            stroke = Stroke.BREASTSTROKE,
            gender = Gender.WOMEN,
            ageGroupCode = "SENIOR",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.IN_PROGRESS,
            notes = "Live electronic timing feed ready"
        )
        val ev4 = SwimEvent(
            id = "ev_4",
            eventNumber = 4,
            sessionId = "sess_2",
            distanceMeters = 200,
            stroke = Stroke.INDIVIDUAL_MEDLEY,
            gender = Gender.MEN,
            ageGroupCode = "15-17",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.SEEDING_READY
        )
        val ev5 = SwimEvent(
            id = "ev_5",
            eventNumber = 5,
            sessionId = "sess_2",
            distanceMeters = 200,
            stroke = Stroke.MEDLEY_RELAY, // 4x50m Medley Relay
            gender = Gender.MIXED,
            ageGroupCode = "SENIOR",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.SEEDING_READY,
            notes = "4x50m Mixed Medley Relay (2M + 2W)"
        )
        val ev6 = SwimEvent(
            id = "ev_6",
            eventNumber = 6,
            sessionId = "sess_3",
            distanceMeters = 100,
            stroke = Stroke.BACKSTROKE,
            gender = Gender.WOMEN,
            ageGroupCode = "11-12",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.SCHEDULED
        )
        val ev7 = SwimEvent(
            id = "ev_7",
            eventNumber = 7,
            sessionId = "sess_3",
            distanceMeters = 400,
            stroke = Stroke.FREE_RELAY, // 4x100m Free Relay
            gender = Gender.MEN,
            ageGroupCode = "SENIOR",
            heatFormat = HeatFormat.TIMED_FINALS,
            status = EventStatus.SEEDING_READY,
            notes = "4x100m Men's Freestyle Relay"
        )

        // Entries
        val entries = listOf(
            // Event 1: 100 Free Men Senior (12 swimmers -> 2 heats prelims + A/B finals)
            SwimEntry("e1_1", "ev_1", "club_aqua", "sw_m1", entryTimeMs = 47_850L),
            SwimEntry("e1_2", "ev_1", "club_wave", "sw_m2", entryTimeMs = 48_120L),
            SwimEntry("e1_3", "ev_1", "club_trid", "sw_m3", entryTimeMs = 48_550L),
            SwimEntry("e1_4", "ev_1", "club_orca", "sw_m4", entryTimeMs = 48_900L),
            SwimEntry("e1_5", "ev_1", "club_nova", "sw_m5", entryTimeMs = 49_340L),
            SwimEntry("e1_6", "ev_1", "club_apex", "sw_m6", entryTimeMs = 49_780L),
            SwimEntry("e1_7", "ev_1", "club_aqua", "sw_m7", entryTimeMs = 50_110L),
            SwimEntry("e1_8", "ev_1", "club_wave", "sw_m8", entryTimeMs = 50_490L),
            SwimEntry("e1_9", "ev_1", "club_trid", "sw_m9", entryTimeMs = 51_020L),
            SwimEntry("e1_10", "ev_1", "club_orca", "sw_m10", entryTimeMs = 51_450L),
            SwimEntry("e1_11", "ev_1", "club_nova", "sw_m11", entryTimeMs = 52_100L),
            SwimEntry("e1_12", "ev_1", "club_apex", "sw_m12", entryTimeMs = null), // NT

            // Event 2: 50 Fly Women 13-14 (6 swimmers)
            SwimEntry("e2_1", "ev_2", "club_aqua", "sw_g1", entryTimeMs = 28_100L),
            SwimEntry("e2_2", "ev_2", "club_wave", "sw_g2", entryTimeMs = 28_420L),
            SwimEntry("e2_3", "ev_2", "club_trid", "sw_g3", entryTimeMs = 28_950L),
            SwimEntry("e2_4", "ev_2", "club_nova", "sw_g4", entryTimeMs = 29_300L),
            SwimEntry("e2_5", "ev_2", "club_orca", "sw_g5", entryTimeMs = 29_800L),
            SwimEntry("e2_6", "ev_2", "club_apex", "sw_g6", entryTimeMs = 30_150L),

            // Event 3: 100 Breast Women Senior (8 swimmers)
            SwimEntry("e3_1", "ev_3", "club_wave", "sw_w2", entryTimeMs = 65_920L),
            SwimEntry("e3_2", "ev_3", "club_aqua", "sw_w1", entryTimeMs = 66_350L),
            SwimEntry("e3_3", "ev_3", "club_orca", "sw_w4", entryTimeMs = 67_100L),
            SwimEntry("e3_4", "ev_3", "club_trid", "sw_w3", entryTimeMs = 67_880L),
            SwimEntry("e3_5", "ev_3", "club_nova", "sw_w5", entryTimeMs = 68_420L),
            SwimEntry("e3_6", "ev_3", "club_apex", "sw_w6", entryTimeMs = 69_050L),
            SwimEntry("e3_7", "ev_3", "club_aqua", "sw_w7", entryTimeMs = 69_900L),
            SwimEntry("e3_8", "ev_3", "club_wave", "sw_w8", entryTimeMs = 70_440L, isExhibition = true),

            // Event 4: 200 IM Men 15-17 (6 swimmers)
            SwimEntry("e4_1", "ev_4", "club_aqua", "sw_j1", entryTimeMs = 122_150L),
            SwimEntry("e4_2", "ev_4", "club_trid", "sw_j2", entryTimeMs = 123_400L),
            SwimEntry("e4_3", "ev_4", "club_wave", "sw_j3", entryTimeMs = 124_800L),
            SwimEntry("e4_4", "ev_4", "club_orca", "sw_j4", entryTimeMs = 125_950L),
            SwimEntry("e4_5", "ev_4", "club_nova", "sw_j5", entryTimeMs = 127_100L),
            SwimEntry("e4_6", "ev_4", "club_apex", "sw_j6", entryTimeMs = 128_500L),

            // Event 5: 4x50 Mixed Medley Relay
            SwimEntry("e5_1", "ev_5", "club_aqua", relayName = "AQUA A", relayLegSwimmerIds = listOf("sw_w1", "sw_m1", "sw_w7", "sw_m7"), entryTimeMs = 102_400L),
            SwimEntry("e5_2", "ev_5", "club_wave", relayName = "WAVE A", relayLegSwimmerIds = listOf("sw_w2", "sw_m2", "sw_w8", "sw_m8"), entryTimeMs = 103_100L),
            SwimEntry("e5_3", "ev_5", "club_trid", relayName = "TRID A", relayLegSwimmerIds = listOf("sw_w3", "sw_m3", "sw_g3", "sw_m9"), entryTimeMs = 104_850L),
            SwimEntry("e5_4", "ev_5", "club_orca", relayName = "ORCA A", relayLegSwimmerIds = listOf("sw_w4", "sw_m4", "sw_g5", "sw_m10"), entryTimeMs = 105_900L),
            SwimEntry("e5_5", "ev_5", "club_nova", relayName = "NOVA A", relayLegSwimmerIds = listOf("sw_w5", "sw_m5", "sw_g4", "sw_m11"), entryTimeMs = 107_200L),
            SwimEntry("e5_6", "ev_5", "club_apex", relayName = "APEX A", relayLegSwimmerIds = listOf("sw_w6", "sw_m6", "sw_g6", "sw_m12"), entryTimeMs = 108_050L),

            // Event 6: 100 Back Women 11-12 (Scheduled, unseeded)
            SwimEntry("e6_1", "ev_6", "club_aqua", "sw_y1", entryTimeMs = 71_200L),
            SwimEntry("e6_2", "ev_6", "club_trid", "sw_y2", entryTimeMs = 72_650L),
            SwimEntry("e6_3", "ev_6", "club_nova", "sw_y3", entryTimeMs = 73_900L),
            SwimEntry("e6_4", "ev_6", "club_wave", "sw_y4", entryTimeMs = null),

            // Event 7: 4x100 Free Relay Men Senior
            SwimEntry("e7_1", "ev_7", "club_aqua", relayName = "AQUA A", relayLegSwimmerIds = listOf("sw_m1", "sw_m7", "sw_j1", "sw_m1"), entryTimeMs = 197_200L),
            SwimEntry("e7_2", "ev_7", "club_wave", relayName = "WAVE A", relayLegSwimmerIds = listOf("sw_m2", "sw_m8", "sw_j3", "sw_m2"), entryTimeMs = 198_800L),
            SwimEntry("e7_3", "ev_7", "club_trid", relayName = "TRID A", relayLegSwimmerIds = listOf("sw_m3", "sw_m9", "sw_j2", "sw_m3"), entryTimeMs = 200_400L),
            SwimEntry("e7_4", "ev_7", "club_orca", relayName = "ORCA A", relayLegSwimmerIds = listOf("sw_m4", "sw_m10", "sw_j4", "sw_m4"), entryTimeMs = 202_100L)
        )

        val entriesById = entries.associateBy { it.id }

        // Seed Event 1 and populate Prelims + A Final official results (with a new Meet Record!)
        var seededEv1 = SeedingEngine.seedEvent(ev1, entries, meet.laneCount, meet.seedingStrategy)
        val prelimTimeMap = mapOf(
            "e1_1" to 47_920L, "e1_2" to 48_050L, "e1_3" to 48_400L, "e1_4" to 48_820L,
            "e1_5" to 49_210L, "e1_6" to 49_600L, "e1_7" to 49_990L, "e1_8" to 50_310L,
            "e1_9" to 50_900L, "e1_10" to 51_250L, "e1_11" to 51_880L, "e1_12" to 52_400L
        )
        seededEv1 = seededEv1.copy(
            heats = seededEv1.heats.map { heat ->
                heat.copy(
                    isCompleted = true,
                    isOfficial = true,
                    lanes = heat.lanes.map { lane ->
                        val t = prelimTimeMap[lane.entryId] ?: 50_000L
                        lane.copy(
                            resultTimeMs = t,
                            splitsMs = listOf((t * 0.475).toLong(), t),
                            reactionTimeMs = 640L,
                            isOfficial = true
                        )
                    }
                )
            }
        )
        seededEv1 = ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
            seededEv1, FinalRoundType.PRELIMS, meet.course, entriesById, records
        )
        seededEv1 = SeedingEngine.generateFinalsFromPrelims(seededEv1, entriesById, meet.laneCount)
        val finalTimeMap = mapOf(
            "e1_1" to 47_240L, // Breaks Meet Record 47.65!
            "e1_2" to 47_790L,
            "e1_3" to 48_110L,
            "e1_4" to 48_110L, // Tie for 3rd!
            "e1_5" to 48_940L,
            "e1_6" to 49_380L,
            "e1_7" to 49_750L,
            "e1_8" to 50_020L,
            "e1_9" to 50_450L,
            "e1_10" to 50_990L,
            "e1_11" to 51_500L,
            "e1_12" to 52_050L
        )
        seededEv1 = seededEv1.copy(
            heats = seededEv1.heats.map { heat ->
                if (heat.roundType == FinalRoundType.PRELIMS) heat else heat.copy(
                    isCompleted = true,
                    isOfficial = true,
                    lanes = heat.lanes.map { lane ->
                        val t = finalTimeMap[lane.entryId] ?: 50_000L
                        lane.copy(
                            resultTimeMs = t,
                            splitsMs = listOf((t * 0.472).toLong(), t),
                            reactionTimeMs = 610L,
                            isOfficial = true
                        )
                    }
                )
            }
        )
        seededEv1 = ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
            seededEv1, FinalRoundType.FINAL_A, meet.course, entriesById, records
        )
        seededEv1 = ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
            seededEv1, FinalRoundType.FINAL_B, meet.course, entriesById, records
        ).copy(status = EventStatus.OFFICIAL)

        // Seed Event 2 and mark official (with 1 broken MR!)
        var seededEv2 = SeedingEngine.seedEvent(ev2, entries, meet.laneCount, SeedingStrategy.SLOWEST_TO_FASTEST)
        val ev2Times = mapOf(
            "e2_1" to 27_780L, // Breaks Meet Record 27.95!
            "e2_2" to 28_190L,
            "e2_3" to 28_640L,
            "e2_4" to 29_120L,
            "e2_5" to 29_550L,
            "e2_6" to 29_980L
        )
        seededEv2 = seededEv2.copy(
            heats = seededEv2.heats.map { h ->
                h.copy(
                    isCompleted = true,
                    isOfficial = true,
                    lanes = h.lanes.map { lane ->
                        val t = ev2Times[lane.entryId] ?: 29_000L
                        lane.copy(resultTimeMs = t, splitsMs = listOf(t), reactionTimeMs = 650L, isOfficial = true)
                    }
                )
            }
        )
        seededEv2 = ResultsAndTimingEngine.recalculateRoundPlacesAndRecords(
            seededEv2, FinalRoundType.TIMED_FINAL, meet.course, entriesById, records
        ).copy(status = EventStatus.OFFICIAL)

        // Seed Event 3 (In Progress — ready for poolside timing entry / simulated feed)
        val seededEv3 = SeedingEngine.seedEvent(ev3, entries, meet.laneCount, SeedingStrategy.SLOWEST_TO_FASTEST)
            .copy(status = EventStatus.IN_PROGRESS)

        // Seed Events 4, 5, 7 (Seeding Ready)
        val seededEv4 = SeedingEngine.seedEvent(ev4, entries, meet.laneCount, SeedingStrategy.SLOWEST_TO_FASTEST)
        val seededEv5 = SeedingEngine.seedEvent(ev5, entries, meet.laneCount, SeedingStrategy.SLOWEST_TO_FASTEST)
        val seededEv7 = SeedingEngine.seedEvent(ev7, entries, meet.laneCount, SeedingStrategy.SLOWEST_TO_FASTEST)

        return MeetWorkspace(
            meet = meet,
            sessions = sessions,
            events = listOf(seededEv1, seededEv2, seededEv3, seededEv4, seededEv5, ev6, seededEv7),
            clubs = clubs,
            swimmers = swimmers,
            entries = entries,
            records = records,
            scoringConfig = ScoringConfig(),
            lastTimingFeedLog = listOf(
                "10:14:22 [OMEGA_ARES21] Event 1 Final A touchpads verified — Official",
                "10:14:22 [RECORDS] NEW MEET RECORD: Liam Henderson (AQUA) 47.24 in 100m Freestyle",
                "10:28:05 [OMEGA_ARES21] Event 2 Heat 1 touchpads verified — Official",
                "10:28:05 [RECORDS] NEW MEET RECORD: Lily Carter (AQUA) 27.78 in 50m Butterfly (13-14)",
                "10:35:00 [CONTROL] Event 3 (100m Breaststroke Women Senior) called to blocks"
            )
        )
    }
}
