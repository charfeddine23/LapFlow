package com.example.model

import com.squareup.moshi.JsonClass

enum class CourseType(val code: String, val label: String, val poolLengthMeters: Int) {
    SCM_25("SCM", "SCM 25m", 25),
    LCM_50("LCM", "LCM 50m", 50),
    SCY_25("SCY", "SCY 25y", 25)
}

enum class MeetRuleset(val label: String) {
    FINA_AQUATICS("World Aquatics (FINA)"),
    USA_SWIMMING("USA Swimming"),
    LEN_EUROPEAN("European Aquatics (LEN)"),
    CUSTOM("Custom Invitational")
}

enum class Stroke(val label: String, val shortCode: String, val isRelay: Boolean = false) {
    FREESTYLE("Freestyle", "FR"),
    BACKSTROKE("Backstroke", "BK"),
    BREASTSTROKE("Breaststroke", "BR"),
    BUTTERFLY("Butterfly", "FL"),
    INDIVIDUAL_MEDLEY("Individual Medley", "IM"),
    FREE_RELAY("Freestyle Relay", "FR-R", isRelay = true),
    MEDLEY_RELAY("Medley Relay", "MR-R", isRelay = true)
}

enum class Gender(val label: String, val shortCode: String) {
    MEN("Men", "M"),
    WOMEN("Women", "W"),
    MIXED("Mixed", "X")
}

enum class HeatFormat(val label: String) {
    TIMED_FINALS("Timed Finals"),
    HEATS_FINALS("Heats / Finals"),
    PRELIMS_SEMIS_FINALS("Prelims / Semis / Finals (A/B/C)")
}

enum class FinalRoundType(val label: String, val shortCode: String) {
    TIMED_FINAL("Timed Final", "TF"),
    PRELIMS("Preliminaries", "PRE"),
    SEMIFINAL("Semifinals", "SF"),
    FINAL_A("A Final", "FA"),
    FINAL_B("B Final", "FB"),
    FINAL_C("C Final", "FC")
}

enum class EventStatus(val label: String) {
    SCHEDULED("Scheduled"),
    SEEDING_READY("Seeding Ready"),
    IN_PROGRESS("In Progress"),
    OFFICIAL("Official"),
    COMPLETED("Completed")
}

enum class EntryStatus(val label: String, val shortCode: String) {
    ACTIVE("Active", "OK"),
    SCRATCHED("Scratched", "SCR"),
    NO_SHOW("No Show", "NS"),
    DQ("Disqualified", "DQ")
}

enum class SeedingStrategy(val label: String, val description: String) {
    CIRCLE_SEED_FINALS("Circle Seed (Top 3 Heats)", "Standard FINA circle seeding across top 3 heats; earlier heats slowest-to-fastest."),
    SLOWEST_TO_FASTEST("Slowest to Fastest", "Classic Timed Finals progression placing fastest heat last."),
    FASTEST_TO_SLOWEST("Fastest to Fastest First", "Places fastest heat first (Heat 1) descending to slowest.")
}

enum class RecordLevel(val shortCode: String, val label: String) {
    WORLD("WR", "World Record"),
    CONTINENTAL("CR", "Continental Record"),
    NATIONAL("NR", "National Record"),
    MEET("MR", "Meet Record"),
    CLUB("CLR", "Club Record")
}

enum class DqCode(val code: String, val description: String) {
    SW4_4("SW 4.4", "False start before starting signal"),
    SW5_2("SW 5.2", "Did not touch wall on turn or finish (Freestyle)"),
    SW6_4("SW 6.4", "Backstroke turn infraction / past vertical"),
    SW6_5("SW 6.5", "Not on back at finish (Backstroke)"),
    SW7_4("SW 7.4", "Breaststroke non-simultaneous two-hand touch"),
    SW7_6("SW 7.6", "Illegal dolphin / flutter kick (Breaststroke)"),
    SW8_2("SW 8.2", "Arms not brought forward simultaneously (Butterfly)"),
    SW8_3("SW 8.3", "Non-simultaneous touch at turn or finish (Butterfly)"),
    SW9_1("SW 9.1", "Medley stroke order or finish infraction"),
    SW10_11("SW 10.11", "Relay early takeoff (> -0.03s)"),
    OTHER("MISC", "Other technical infraction")
}

@JsonClass(generateAdapter = true)
data class Meet(
    val id: String,
    val name: String,
    val venue: String,
    val city: String,
    val startDateIso: String,
    val endDateIso: String,
    val ageCutoffDateIso: String,
    val course: CourseType,
    val ruleset: MeetRuleset,
    val laneCount: Int = 8,
    val seedingStrategy: SeedingStrategy = SeedingStrategy.CIRCLE_SEED_FINALS
)

@JsonClass(generateAdapter = true)
data class Session(
    val id: String,
    val sessionNumber: Int,
    val name: String,
    val dateIso: String,
    val warmUpTime: String,
    val startTime: String
)

@JsonClass(generateAdapter = true)
data class SwimEvent(
    val id: String,
    val eventNumber: Int,
    val sessionId: String,
    val distanceMeters: Int,
    val stroke: Stroke,
    val gender: Gender,
    val ageGroupCode: String, // e.g., "10&U", "11-12", "13-14", "15-17", "SENIOR", "MULTI"
    val multiAgeGroups: List<String> = emptyList(),
    val heatFormat: HeatFormat,
    val status: EventStatus = EventStatus.SCHEDULED,
    val finalCount: Int = 1, // 1 = A Final, 2 = A/B, 3 = A/B/C
    val heats: List<Heat> = emptyList(),
    val notes: String = ""
) {
    val isRelay: Boolean get() = stroke.isRelay
    val title: String
        get() {
            val ageDisplay = if (ageGroupCode == "MULTI" && multiAgeGroups.isNotEmpty()) {
                "Multi-Age (${multiAgeGroups.joinToString("/")})"
            } else {
                ageGroupCode
            }
            return "${distanceMeters}m ${stroke.label} • ${gender.label} $ageDisplay"
        }
}

@JsonClass(generateAdapter = true)
data class Club(
    val id: String,
    val code: String,
    val name: String,
    val region: String,
    val country: String
)

@JsonClass(generateAdapter = true)
data class Swimmer(
    val id: String,
    val clubId: String,
    val firstName: String,
    val lastName: String,
    val birthDateIso: String,
    val gender: Gender,
    val licenseId: String
) {
    val fullName: String get() = "$firstName $lastName"
}

@JsonClass(generateAdapter = true)
data class SwimEntry(
    val id: String,
    val eventId: String,
    val clubId: String,
    val swimmerId: String? = null, // null for relays
    val relayName: String? = null, // e.g. "AQUA A"
    val relayLegSwimmerIds: List<String> = emptyList(), // 4 swimmers in leg order
    val entryTimeMs: Long? = null, // null -> NT
    val seedTimeMs: Long? = null,  // override or converted seed time
    val isExhibition: Boolean = false,
    val isTimeTrial: Boolean = false,
    val status: EntryStatus = EntryStatus.ACTIVE,
    val dqCode: String? = null,
    val dqReason: String? = null
) {
    val effectiveSeedTimeMs: Long? get() = seedTimeMs ?: entryTimeMs
}

@JsonClass(generateAdapter = true)
data class LaneAssignment(
    val laneNumber: Int,
    val entryId: String,
    val roundType: FinalRoundType,
    val heatNumber: Int,
    val resultTimeMs: Long? = null,
    val splitsMs: List<Long> = emptyList(),
    val reactionTimeMs: Long? = null,
    val place: Int? = null,
    val pointsAwarded: Double = 0.0,
    val status: EntryStatus = EntryStatus.ACTIVE,
    val dqCode: String? = null,
    val dqReason: String? = null,
    val isOfficial: Boolean = false,
    val brokenRecords: List<RecordLevel> = emptyList(),
    val tiedRecords: List<RecordLevel> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Heat(
    val id: String,
    val eventId: String,
    val heatNumber: Int,
    val roundType: FinalRoundType,
    val lanes: List<LaneAssignment> = emptyList(),
    val isCompleted: Boolean = false,
    val isOfficial: Boolean = false
)

@JsonClass(generateAdapter = true)
data class SwimRecord(
    val id: String,
    val level: RecordLevel,
    val course: CourseType,
    val distanceMeters: Int,
    val stroke: Stroke,
    val gender: Gender,
    val ageGroupCode: String,
    val timeMs: Long,
    val holderName: String,
    val holderClubOrNation: String,
    val dateSetIso: String,
    val location: String
)

@JsonClass(generateAdapter = true)
data class ScoringConfig(
    val name: String = "Standard Championship Top-8",
    val individualPoints: List<Double> = listOf(9.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0),
    val relayMultiplier: Double = 2.0,
    val maxIndividualScorersPerClub: Int = 2,
    val maxRelayScorersPerClub: Int = 1,
    val splitPointsOnTie: Boolean = true
)

@JsonClass(generateAdapter = true)
data class MeetWorkspace(
    val meet: Meet,
    val sessions: List<Session>,
    val events: List<SwimEvent>,
    val clubs: List<Club>,
    val swimmers: List<Swimmer>,
    val entries: List<SwimEntry>,
    val records: List<SwimRecord>,
    val scoringConfig: ScoringConfig,
    val lastTimingFeedLog: List<String> = emptyList()
) {
    companion object {
        fun empty(): MeetWorkspace = MeetWorkspace(
            meet = Meet(
                id = "",
                name = "",
                venue = "",
                city = "",
                startDateIso = "",
                endDateIso = "",
                ageCutoffDateIso = "",
                course = CourseType.LCM_50,
                ruleset = MeetRuleset.FINA_AQUATICS,
                laneCount = 8,
                seedingStrategy = SeedingStrategy.CIRCLE_SEED_FINALS
            ),
            sessions = emptyList(),
            events = emptyList(),
            clubs = emptyList(),
            swimmers = emptyList(),
            entries = emptyList(),
            records = emptyList(),
            scoringConfig = ScoringConfig(),
            lastTimingFeedLog = emptyList()
        )
    }
}

data class ClubStanding(
    val rank: Int,
    val club: Club,
    val gold: Int,
    val silver: Int,
    val bronze: Int,
    val individualPoints: Double,
    val relayPoints: Double,
    val totalPoints: Double
)

data class SwimmerHighPoint(
    val rank: Int,
    val swimmer: Swimmer,
    val club: Club?,
    val ageGroupCode: String,
    val totalPoints: Double,
    val gold: Int,
    val silver: Int,
    val bronze: Int
)

data class TimingFeedLogEntry(
    val timestampLabel: String,
    val source: String,
    val message: String
)
