package com.example.ui.i18n

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import com.example.model.*

enum class AppLanguage(val code: String, val displayLabel: String, val toggleBadge: String) {
    ARABIC("ar", "العربية", "AR"),
    ENGLISH("en", "English", "EN")
}

object LanguagePrefs {
    private const val PREF_NAME = "lapflow_prefs"
    private const val KEY_LANG = "app_language"

    fun load(context: Context): AppLanguage {
        val code = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANG, null)
        return when (code) {
            AppLanguage.ENGLISH.code -> AppLanguage.ENGLISH
            AppLanguage.ARABIC.code -> AppLanguage.ARABIC
            else -> AppLanguage.ARABIC
        }
    }

    fun save(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANG, language.code)
            .apply()
    }
}

@Immutable
data class AppStrings(
    val language: AppLanguage,
    // Onboarding
    val slide1Title: String,
    val slide1Subtitle: String,
    val slide2Title: String,
    val slide2Subtitle: String,
    val slide3Title: String,
    val slide3Subtitle: String,
    val enterCta: String,
    val switchLanguageLabel: String,
    // Navigation & Top Bar
    val navFeed: String,
    val navSeeding: String,
    val navTiming: String,
    val navAwards: String,
    val navLive: String,
    val newMeetAction: String,
    val searchTitle: String,
    val searchPlaceholder: String,
    val settingsLabel: String,
    val languageSectionTitle: String,
    val languageSectionSubtitle: String,
    // Updates Dialog
    val updatesTitle: String,
    val installedVersionPrefix: String,
    val checkingGithubReleases: String,
    val upToDateTitle: String,
    val upToDateWithTag: String,
    val upToDateNoRelease: String,
    val newVersionAvailable: String,
    val packageLabel: String,
    val updateCheckFailed: String,
    val updateInfoFooter: String,
    val checkNow: String,
    val downloadRelease: String,
    val openReleases: String,
    val close: String,
    val cancel: String,
    val save: String,
    val create: String,
    val print: String,
    val share: String,
    val copy: String,
    val exportLabel: String,
    // Dashboard & Feed
    val tabSessionsEvents: String,
    val tabClubs: String,
    val tabSwimmers: String,
    val tabMeetSetup: String,
    val kpiEvents: String,
    val kpiSwimmers: String,
    val kpiEntries: String,
    val kpiRecords: String,
    val officialLabel: String,
    val liveLabel: String,
    val clubsCompetingSuffix: String,
    val relaysLabel: String,
    val sessionsLabel: String,
    val lanesLabel: String,
    val ageCutoffLabel: String,
    val sessionsCountTitle: String,
    val tapSessionSubtitle: String,
    val addSessionBtn: String,
    val allSessionsChip: String,
    val eventsScheduleTitle: String,
    val eventsScheduleSubtitle: String,
    val addEventBtn: String,
    val noEventsInSession: String,
    val leadTimeLabel: String,
    val distanceLabel: String,
    val poolFormatLabel: String,
    val heatsWord: String,
    val swimmersCompetingSuffix: String,
    val recordsWord: String,
    val seedStartListBtn: String,
    val resultsTimingBtn: String,
    val updateBannerTitle: String,
    val updateBannerSubtitle: String,
    val updateBtn: String,
    val participatingClubs: String,
    val clubsSubtitle: String,
    val addClubBtn: String,
    val swimmerRoster: String,
    val swimmersSubtitlePrefix: String,
    val addSwimmerBtn: String,
    val meetSettingsTitle: String,
    val meetNameLabel: String,
    val venueLabel: String,
    val cityLabel: String,
    val startDateLabel: String,
    val ageCutoffDateLabel: String,
    val courseLabelTitle: String,
    val rulesetLabelTitle: String,
    val poolLanesTitle: String,
    val seedingModeTitle: String,
    val saveMeetSettingsBtn: String,
    val appUpdatesCardTitle: String,
    val checkForUpdatesBtn: String,
    val downloadUpdateBtn: String,
    val githubReleasesBtn: String,
    val createNewMeetTitle: String,
    val createMeetBtn: String,
    val addSessionTitle: String,
    val sessionNameLabel: String,
    val dateLabel: String,
    val warmUpLabel: String,
    val startTimeLabel: String,
    val addEventTitle: String,
    val sessionLabel: String,
    val strokeRelayLabel: String,
    val genderLabel: String,
    val ageGroupLabel: String,
    val heatFormatLabelTitle: String,
    val registerClubTitle: String,
    val clubCodeLabel: String,
    val clubNameLabel: String,
    val regionLabel: String,
    val countryLabel: String,
    val saveClubBtn: String,
    val registerSwimmerTitle: String,
    val firstNameLabel: String,
    val lastNameLabel: String,
    val birthdateLabel: String,
    val licenseIdLabel: String,
    val registerBtn: String,
    // Seeding Screen
    val seedingTabHeatSheet: String,
    val seedingTabEntries: String,
    val meetEventsTitle: String,
    val noEventsAvailable: String,
    val seedingEngineTitle: String,
    val autoSeedBtn: String,
    val reSeedBtn: String,
    val generateFinalsBtn: String,
    val tapOtherLaneSwap: String,
    val notSeededYet: String,
    val tapToSwapHint: String,
    val emptyLane: String,
    val eventEntriesTitle: String,
    val eventEntriesSubtitle: String,
    val addEntryBtn: String,
    val addRelayBtn: String,
    val noEntriesYet: String,
    val editSeedBtn: String,
    val lineupBtn: String,
    val scratchBtn: String,
    val restoreBtn: String,
    val addSwimmerEntryTitle: String,
    val entryTimeHint: String,
    val exhibitionLabel: String,
    val timeTrialLabel: String,
    val addRelayEntryTitle: String,
    val relayLabelInput: String,
    val editSeedDialogTitle: String,
    val seedTimeInput: String,
    val relayLineupTitle: String,
    val legPrefix: String,
    val saveLineupBtn: String,
    // Timing Console
    val timingEventsTitle: String,
    val selectEventTimingEmpty: String,
    val tapLaneHint: String,
    val simTouchpadsBtn: String,
    val feedCsvBtn: String,
    val markOfficialBtn: String,
    val noHeatsSeededTiming: String,
    val seedShortLabel: String,
    val rtShortLabel: String,
    val finalLabel: String,
    val splitsPrefix: String,
    val timingLogTitle: String,
    val ingestFeedTitle: String,
    val ingestFeedSubtitle: String,
    val parseApplyBtn: String,
    // Fast Lane Result Dialog
    val finalTimeHeader: String,
    val timeInputPlaceholder: String,
    val parsedPrefix: String,
    val splitsInputLabel: String,
    val rtInputLabel: String,
    val selectDqTitle: String,
    val refereeNoteLabel: String,
    val saveResultBtn: String,
    // Records & Standings
    val tabTeamPoints: String,
    val tabHighPoint: String,
    val tabRecords: String,
    val tabScoringConfig: String,
    val teamPointsMedalsTitle: String,
    val officialEventsSuffix: String,
    val ptsUnit: String,
    val highPointTitle: String,
    val highPointSubtitle: String,
    val noHighPointYet: String,
    val allFilter: String,
    val brokenRecordsHeader: String,
    val recordsTableTitle: String,
    val recordsTableSubtitle: String,
    val addRecordBtn: String,
    val scoringConfigTitle: String,
    val scoringNameLabel: String,
    val pointsCsvLabel: String,
    val relayMultiplierLabel: String,
    val splitTiesLabel: String,
    val saveScoringBtn: String,
    val addRecordDialogTitle: String,
    val recordLevelLabelTitle: String,
    val recordTimeLabel: String,
    val holderNameLabel: String,
    val holderClubLabel: String,
    val saveRecordBtn: String,
    // Live Board & Exports
    val tabLiveScoreboard: String,
    val tabPrintReports: String,
    val tabImportExport: String,
    val liveSearchPlaceholder: String,
    val inPoolBannerPrefix: String,
    val scheduledNotSeeded: String,
    val printableReportsTitle: String,
    val printHtmlPdfBtn: String,
    val dataExchangeTitle: String,
    val importJsonBtn: String,
    val clearAllDataBtn: String,
    val importJsonDialogTitle: String,
    val importJsonSubtitle: String,
    val importMeetBtn: String,
    // Empty States
    val noMeetTitle: String,
    val noMeetSubtitle: String,
    val noClubsYet: String,
    val noSwimmersYet: String,
    val noStandingsYet: String,
    val noRecordsYet: String,
    val noLiveEventsYet: String,
    val noReportsYet: String,
    // Fast Creation Sheets
    val quickTemplatesLabel: String,
    val templateShortCourse: String,
    val templateOlympic: String,
    val templateSprintDual: String,
    val quickDatesLabel: String,
    val dateToday: String,
    val dateTomorrow: String,
    val dateWeekend: String,
    val advancedOptionsLabel: String,
    val initialSessionsLabel: String,
    val saveAndAddAnotherBtn: String,
    val livePreviewLabel: String,
    val quickPresetsLabel: String,
    val sessionMorningPreset: String,
    val sessionAfternoonPreset: String,
    val sessionFinalsPreset: String,
    val birthYearQuickLabel: String,
    val codeAutoHint: String
) {
    fun courseLabel(course: CourseType): String = if (language == AppLanguage.ARABIC) {
        when (course) {
            CourseType.SCM_25 -> "حوض قصير 25م"
            CourseType.LCM_50 -> "حوض أولمبي 50م"
            CourseType.SCY_25 -> "حوض 25 ياردة"
        }
    } else course.label

    fun rulesetLabel(ruleset: MeetRuleset): String = if (language == AppLanguage.ARABIC) {
        when (ruleset) {
            MeetRuleset.FINA_AQUATICS -> "الاتحاد الدولي (FINA)"
            MeetRuleset.USA_SWIMMING -> "اتحاد السباحة الأمريكي"
            MeetRuleset.LEN_EUROPEAN -> "الاتحاد الأوروبي (LEN)"
            MeetRuleset.CUSTOM -> "قوانين بطولة خاصة"
        }
    } else ruleset.label

    fun strokeLabel(stroke: Stroke): String = if (language == AppLanguage.ARABIC) {
        when (stroke) {
            Stroke.FREESTYLE -> "سباحة حرة"
            Stroke.BACKSTROKE -> "سباحة على الظهر"
            Stroke.BREASTSTROKE -> "سباحة الصدر"
            Stroke.BUTTERFLY -> "سباحة الفراشة"
            Stroke.INDIVIDUAL_MEDLEY -> "متنوع فردي"
            Stroke.FREE_RELAY -> "تتابع حرة"
            Stroke.MEDLEY_RELAY -> "تتابع متنوع"
        }
    } else stroke.label

    fun strokeShort(stroke: Stroke): String = if (language == AppLanguage.ARABIC) {
        when (stroke) {
            Stroke.FREESTYLE -> "حرة"
            Stroke.BACKSTROKE -> "ظهر"
            Stroke.BREASTSTROKE -> "صدر"
            Stroke.BUTTERFLY -> "فراشة"
            Stroke.INDIVIDUAL_MEDLEY -> "متنوع"
            Stroke.FREE_RELAY -> "تتابع حرة"
            Stroke.MEDLEY_RELAY -> "تتابع متنوع"
        }
    } else stroke.shortCode

    fun genderLabel(gender: Gender): String = if (language == AppLanguage.ARABIC) {
        when (gender) {
            Gender.MEN -> "رجال"
            Gender.WOMEN -> "سيدات"
            Gender.MIXED -> "مختلط"
        }
    } else gender.label

    fun heatFormatLabel(format: HeatFormat): String = if (language == AppLanguage.ARABIC) {
        when (format) {
            HeatFormat.TIMED_FINALS -> "نهائي مباشر"
            HeatFormat.HEATS_FINALS -> "تصفيات / نهائي"
            HeatFormat.PRELIMS_SEMIS_FINALS -> "تصفيات / نصف نهائي / نهائي (A/B/C)"
        }
    } else format.label

    fun roundLabel(round: FinalRoundType): String = if (language == AppLanguage.ARABIC) {
        when (round) {
            FinalRoundType.TIMED_FINAL -> "نهائي مباشر"
            FinalRoundType.PRELIMS -> "التصفيات"
            FinalRoundType.SEMIFINAL -> "نصف النهائي"
            FinalRoundType.FINAL_A -> "النهائي A"
            FinalRoundType.FINAL_B -> "النهائي B"
            FinalRoundType.FINAL_C -> "النهائي C"
        }
    } else round.label

    fun eventStatusBadge(status: EventStatus): String = if (language == AppLanguage.ARABIC) {
        when (status) {
            EventStatus.SCHEDULED -> "مجدول"
            EventStatus.SEEDING_READY -> "مُصنّف"
            EventStatus.IN_PROGRESS -> "في المسبح"
            EventStatus.OFFICIAL -> "رسمي"
            EventStatus.COMPLETED -> "مكتمل"
        }
    } else {
        when (status) {
            EventStatus.SCHEDULED -> "SCHEDULED"
            EventStatus.SEEDING_READY -> "SEEDED"
            EventStatus.IN_PROGRESS -> "IN POOL"
            EventStatus.OFFICIAL -> "OFFICIAL"
            EventStatus.COMPLETED -> "DONE"
        }
    }

    fun entryStatusShort(status: EntryStatus): String = if (language == AppLanguage.ARABIC) {
        when (status) {
            EntryStatus.ACTIVE -> "مشارك"
            EntryStatus.SCRATCHED -> "انسحاب"
            EntryStatus.NO_SHOW -> "غياب"
            EntryStatus.DQ -> "استبعاد"
        }
    } else status.shortCode

    fun seedingStrategyLabel(strategy: SeedingStrategy): String = if (language == AppLanguage.ARABIC) {
        when (strategy) {
            SeedingStrategy.CIRCLE_SEED_FINALS -> "التصنيف الدائري (آخر 3 تصفيات)"
            SeedingStrategy.SLOWEST_TO_FASTEST -> "الأبطأ إلى الأسرع (التصفية الأخيرة الأسرع)"
            SeedingStrategy.FASTEST_TO_SLOWEST -> "الأسرع إلى الأبطأ"
        }
    } else strategy.label

    fun recordLevelLabel(level: RecordLevel): String = if (language == AppLanguage.ARABIC) {
        when (level) {
            RecordLevel.WORLD -> "رقم عالمي"
            RecordLevel.CONTINENTAL -> "رقم قاري"
            RecordLevel.NATIONAL -> "رقم وطني"
            RecordLevel.MEET -> "رقم البطولة"
            RecordLevel.CLUB -> "رقم النادي"
        }
    } else level.label

    fun dqDescription(dq: DqCode): String = if (language == AppLanguage.ARABIC) {
        when (dq) {
            DqCode.SW4_4 -> "انطلاق مبكر قبل إشارة البدء"
            DqCode.SW5_2 -> "عدم لمس الحائط عند الدوران أو النهاية (حرة)"
            DqCode.SW6_4 -> "مخالفة دوران الظهر أو تجاوز الوضع العمودي"
            DqCode.SW6_5 -> "عدم البقاء على الظهر عند اللمس النهائي"
            DqCode.SW7_4 -> "لمس غير متزامن بكلتا اليدين في الصدر"
            DqCode.SW7_6 -> "ركلة فراشة أو ركلة مخالفة في الصدر"
            DqCode.SW8_2 -> "عدم تحريك الذراعين معاً في الفراشة"
            DqCode.SW8_3 -> "لمس غير متزامن عند الدوران أو النهاية (فراشة)"
            DqCode.SW9_1 -> "مخالفة تسلسل السباحات في المتنوع الفردي"
            DqCode.SW10_11 -> "تبديل مبكر في سباق التتابع"
            DqCode.OTHER -> "مخالفة فنية أخرى"
        }
    } else dq.description

    fun eventTitle(event: SwimEvent): String {
        return if (language == AppLanguage.ARABIC) {
            val ageText = if (event.multiAgeGroups.isNotEmpty()) {
                "فئات متعددة (${event.multiAgeGroups.joinToString("/")})"
            } else {
                event.ageGroupCode
            }
            val dist = if (event.isRelay) "4x${event.distanceMeters / 4}م" else "${event.distanceMeters}م"
            "${genderLabel(event.gender)} $dist ${strokeLabel(event.stroke)} • $ageText"
        } else {
            event.title
        }
    }

    fun reportKindLabel(nameKey: String): String = if (language == AppLanguage.ARABIC) {
        when (nameKey) {
            "HEAT_SHEET" -> "كشف التصفيات / قائمة البدء"
            "RESULTS" -> "كشف النتائج الرسمية"
            else -> "ترتيب الأندية والنقاط"
        }
    } else {
        when (nameKey) {
            "HEAT_SHEET" -> "Heat Sheet / Start List"
            "RESULTS" -> "Official Results Sheet"
            else -> "Team Standings"
        }
    }

    fun dataFormatLabel(nameKey: String): String = if (language == AppLanguage.ARABIC) {
        when (nameKey) {
            "CSV" -> "ملف النتائج CSV"
            "LENEX" -> "صيغة Lenex 3.0 XML"
            else -> "ملف البطولة JSON"
        }
    } else {
        when (nameKey) {
            "CSV" -> "Results CSV"
            "LENEX" -> "Lenex 3.0 XML"
            else -> "Meet JSON"
        }
    }
}

val ArabicAppStrings = AppStrings(
    language = AppLanguage.ARABIC,
    slide1Title = "نظّم",
    slide1Subtitle = "أدر البطولات والجلسات والسباقات عبر أحواض 25م و50م و25 ياردة بدقة واحترافية عالية.",
    slide2Title = "تابع",
    slide2Subtitle = "راقب أزمنة التمرير ونقاط الأندية والأرقام القياسية المحطمة لحظة بلحظة من المسبح لغرفة التحكم.",
    slide3Title = "تألق",
    slide3Subtitle = "استخدم محرك التصنيف التلقائي ولوحة التوقيت وقوائم البدء الفورية لتقديم أفضل أداء في كل سباق.",
    enterCta = "ابدأ الآن",
    switchLanguageLabel = "English",
    navFeed = "الرئيسية",
    navSeeding = "التصفيات",
    navTiming = "التوقيت",
    navAwards = "الترتيب",
    navLive = "البث",
    newMeetAction = "بطولة جديدة",
    searchTitle = "بحث في البطولة",
    searchPlaceholder = "ابحث عن سباق أو سباح أو رقم رخصة...",
    settingsLabel = "الإعدادات واللغة",
    languageSectionTitle = "لغة التطبيق",
    languageSectionSubtitle = "تبديل كامل للغة والاتجاه بين العربية (RTL) والإنجليزية",
    updatesTitle = "تحديثات التطبيق",
    installedVersionPrefix = "الإصدار المثبت",
    checkingGithubReleases = "جاري فحص إصدارات GitHub",
    upToDateTitle = "التطبيق محدّث",
    upToDateWithTag = "أحدث إصدار على GitHub هو",
    upToDateNoRelease = "لا يوجد إصدار أحدث منشور حالياً على GitHub.",
    newVersionAvailable = "يتوفر إصدار جديد:",
    packageLabel = "الحزمة:",
    updateCheckFailed = "تعذر فحص التحديثات",
    updateInfoFooter = "يتم جلب التحديثات من مستودع charfeddine23/LapFlow وتنزيلها عبر المتصفح بنفس التوقيع الرقمي للتحديث المباشر.",
    checkNow = "فحص الآن",
    downloadRelease = "تحميل الإصدار",
    openReleases = "صفحة الإصدارات",
    close = "إغلاق",
    cancel = "إلغاء",
    save = "حفظ",
    create = "إنشاء",
    print = "طباعة",
    share = "مشاركة",
    copy = "نسخ",
    exportLabel = "تصدير",
    tabSessionsEvents = "الجلسات والسباقات",
    tabClubs = "الأندية",
    tabSwimmers = "السباحون",
    tabMeetSetup = "إعدادات البطولة",
    kpiEvents = "السباقات",
    kpiSwimmers = "السباحون",
    kpiEntries = "المشاركات",
    kpiRecords = "الأرقام القياسية",
    officialLabel = "رسمي",
    liveLabel = "مباشر",
    clubsCompetingSuffix = "نادي مشارك",
    relaysLabel = "تتابع",
    sessionsLabel = "جلسات",
    lanesLabel = "حارات",
    ageCutoffLabel = "تاريخ احتساب الأعمار:",
    sessionsCountTitle = "الجلسات",
    tapSessionSubtitle = "اضغط على جلسة لتصفية السباقات بالأسفل",
    addSessionBtn = "جلسة",
    allSessionsChip = "كل الجلسات",
    eventsScheduleTitle = "جدول السباقات",
    eventsScheduleSubtitle = "إدارة أنظمة التصفيات والجاهزية والتنفيذ المباشر",
    addEventBtn = "سباق",
    noEventsInSession = "لا توجد سباقات في هذه الجلسة بعد. اضغط على + سباق للإضافة.",
    leadTimeLabel = "أفضل زمن",
    distanceLabel = "المسافة",
    poolFormatLabel = "الحوض والتصفيات",
    heatsWord = "تصفيات",
    swimmersCompetingSuffix = "سباح مشارك",
    recordsWord = "أرقام قياسية",
    seedStartListBtn = "التصنيف وقائمة البدء",
    resultsTimingBtn = "النتائج والتوقيت",
    updateBannerTitle = "يتوفر تحديث جديد",
    updateBannerSubtitle = "الإصدار الحالي • حمل التحديث الموقّع من GitHub",
    updateBtn = "تحديث",
    participatingClubs = "الأندية المشاركة",
    clubsSubtitle = "رموز الأندية والمناطق والرياضيون المسجلون",
    addClubBtn = "نادي",
    swimmerRoster = "قائمة السباحين",
    swimmersSubtitlePrefix = "تُحسب الأعمار تلقائياً بتاريخ",
    addSwimmerBtn = "سباح",
    meetSettingsTitle = "إعدادات البطولة والحوض",
    meetNameLabel = "اسم البطولة",
    venueLabel = "المسبح / المجمع",
    cityLabel = "المدينة",
    startDateLabel = "تاريخ البدء (yyyy-MM-dd)",
    ageCutoffDateLabel = "تاريخ احتساب العمر (yyyy-MM-dd)",
    courseLabelTitle = "نوع الحوض",
    rulesetLabelTitle = "اللائحة / القوانين",
    poolLanesTitle = "عدد الحارات",
    seedingModeTitle = "استراتيجية التصنيف",
    saveMeetSettingsBtn = "حفظ إعدادات البطولة",
    appUpdatesCardTitle = "تحديثات تطبيق Lap Flow",
    checkForUpdatesBtn = "فحص التحديثات",
    downloadUpdateBtn = "تحميل التحديث",
    githubReleasesBtn = "إصدارات GitHub",
    createNewMeetTitle = "إنشاء بطولة سباحة جديدة",
    createMeetBtn = "إنشاء البطولة",
    addSessionTitle = "إضافة جلسة جديدة",
    sessionNameLabel = "اسم الجلسة",
    dateLabel = "التاريخ (yyyy-MM-dd)",
    warmUpLabel = "الإحماء",
    startTimeLabel = "البدء",
    addEventTitle = "إضافة سباق جديد",
    sessionLabel = "الجلسة",
    strokeRelayLabel = "السباحة / التتابع",
    genderLabel = "الفئة",
    ageGroupLabel = "الفئة العمرية",
    heatFormatLabelTitle = "نظام التصفيات",
    registerClubTitle = "تسجيل نادي / فريق",
    clubCodeLabel = "رمز النادي",
    clubNameLabel = "اسم النادي",
    regionLabel = "المنطقة",
    countryLabel = "الدولة",
    saveClubBtn = "حفظ النادي",
    registerSwimmerTitle = "تسجيل سباح",
    firstNameLabel = "الاسم الأول",
    lastNameLabel = "اسم العائلة",
    birthdateLabel = "تاريخ الميلاد (yyyy-MM-dd)",
    licenseIdLabel = "رقم الرخصة / الاتحاد",
    registerBtn = "تسجيل",
    seedingTabHeatSheet = "جدول التصفيات والحارات",
    seedingTabEntries = "المشاركات والتتابع",
    meetEventsTitle = "سباقات البطولة",
    noEventsAvailable = "لا توجد سباقات متاحة. أضف سباقاً من تبويب الرئيسية.",
    seedingEngineTitle = "محرك التصنيف وتوزيع الحارات",
    autoSeedBtn = "تصنيف تلقائي للسباق",
    reSeedBtn = "إعادة تصنيف قائمة البدء",
    generateFinalsBtn = "توليد النهائيات A / B من التصفيات",
    tapOtherLaneSwap = "تم اختيار الحارة — اضغط على حارة أخرى للتبديل",
    notSeededYet = "لم يتم التصنيف بعد. اضغط تصنيف تلقائي لتوليد التصفيات والحارات.",
    tapToSwapHint = "حارة • اضغط للتبديل",
    emptyLane = "فارغ",
    eventEntriesTitle = "مشاركات السباق",
    eventEntriesSubtitle = "إدارة أزمنة التأهيل، الانسحابات، وتشكيلات التتابع",
    addEntryBtn = "مشارك",
    addRelayBtn = "تتابع",
    noEntriesYet = "لا توجد مشاركات بعد. اضغط + مشارك للتسجيل.",
    editSeedBtn = "تعديل الزمن",
    lineupBtn = "التشكيلة",
    scratchBtn = "انسحاب",
    restoreBtn = "استعادة",
    addSwimmerEntryTitle = "إضافة مشاركة سباح",
    entryTimeHint = "زمن الدخول (mm:ss.cc أو ss.cc أو NT)",
    exhibitionLabel = "استعراضي (EXH)",
    timeTrialLabel = "محاولة زمنية (TT)",
    addRelayEntryTitle = "إضافة فريق تتابع",
    relayLabelInput = "اسم التتابع",
    editSeedDialogTitle = "تعديل زمن الدخول والعلامات",
    seedTimeInput = "زمن التأهيل (mm:ss.cc أو NT)",
    relayLineupTitle = "تشكيلة التتابع:",
    legPrefix = "السباح",
    saveLineupBtn = "حفظ التشكيلة",
    timingEventsTitle = "سباقات التوقيت",
    selectEventTimingEmpty = "اختر أو أنشئ سباقاً لفتح وحدة التوقيت.",
    tapLaneHint = "اضغط على أي حارة لإدخال الزمن النهائي، الأزمنة الجزئية، زمن رد الفعل أو الاستبعاد",
    simTouchpadsBtn = "محاكاة اللمس",
    feedCsvBtn = "ملف/CSV",
    markOfficialBtn = "اعتماد رسمي",
    noHeatsSeededTiming = "لا توجد تصفيات مصنفة لهذا السباق بعد. قم بالتصنيف أولاً.",
    seedShortLabel = "تأهيل:",
    rtShortLabel = "رد فعل",
    finalLabel = "النهائي",
    splitsPrefix = "الأزمنة الجزئية:",
    timingLogTitle = "سجل التوقيت والتحكم الإلكتروني",
    ingestFeedTitle = "استيراد حزمة التوقيت الإلكتروني",
    ingestFeedSubtitle = "الصق حزمة Omega/ALGE/Colorado أو صفوف CSV",
    parseApplyBtn = "تحليل وتطبيق",
    finalTimeHeader = "الزمن النهائي",
    timeInputPlaceholder = "mm:ss.cc أو أرقام",
    parsedPrefix = "الزمن المعتمد",
    splitsInputLabel = "الأزمنة الجزئية (مفصولة بفاصلة)",
    rtInputLabel = "رد الفعل (ث)",
    selectDqTitle = "اختر كود الاستبعاد (World Aquatics):",
    refereeNoteLabel = "ملاحظة الحكم (اختياري)",
    saveResultBtn = "حفظ النتيجة",
    tabTeamPoints = "نقاط الأندية",
    tabHighPoint = "أفضل السباحين",
    tabRecords = "الأرقام القياسية",
    tabScoringConfig = "إعداد النقاط",
    teamPointsMedalsTitle = "ترتيب النقاط والميداليات",
    officialEventsSuffix = "سباق رسمي",
    ptsUnit = "نقطة",
    highPointTitle = "متصدرو النقاط الفردية",
    highPointSubtitle = "مجموع النقاط الفردية من السباقات الرسمية",
    noHighPointYet = "لم تُسجل نقاط فردية رسمية لهذه الفئة العمرية بعد.",
    allFilter = "الكل",
    brokenRecordsHeader = "الأرقام المحطمة / المتعادلة في البطولة",
    recordsTableTitle = "جدول الأرقام القياسية",
    recordsTableSubtitle = "التحقق التلقائي من كسر أو معادلة الأرقام في النتائج",
    addRecordBtn = "رقم قياسي",
    scoringConfigTitle = "نظام احتساب النقاط",
    scoringNameLabel = "اسم النظام",
    pointsCsvLabel = "النقاط حسب الترتيب (مفصولة بفاصلة)",
    relayMultiplierLabel = "مضاعف التتابع",
    splitTiesLabel = "تقسيم النقاط بالتساوي عند التعادل",
    saveScoringBtn = "حفظ إعداد النقاط",
    addRecordDialogTitle = "إضافة رقم قياسي",
    recordLevelLabelTitle = "مستوى الرقم القياسي",
    recordTimeLabel = "الزمن (mm:ss.cc)",
    holderNameLabel = "صاحب الرقم",
    holderClubLabel = "النادي / الدولة",
    saveRecordBtn = "حفظ الرقم",
    tabLiveScoreboard = "النتائج المباشرة",
    tabPrintReports = "التقارير والطباعة",
    tabImportExport = "JSON / CSV / Lenex",
    liveSearchPlaceholder = "ابحث عن سباح أو رمز نادي أو سباق...",
    inPoolBannerPrefix = "في المسبح الآن:",
    scheduledNotSeeded = "مجدول — لم يتم تصنيفه بعد",
    printableReportsTitle = "تقارير قابلة للطباعة",
    printHtmlPdfBtn = "طباعة / PDF",
    dataExchangeTitle = "تبادل البيانات المهيكلة",
    importJsonBtn = "استيراد JSON",
    clearAllDataBtn = "مسح البيانات",
    importJsonDialogTitle = "استيراد بطولة JSON",
    importJsonSubtitle = "الصق ملف JSON المصدّر من Lap Flow:",
    importMeetBtn = "استيراد البطولة",
    noMeetTitle = "التطبيق فارغ وجاهز للبدء",
    noMeetSubtitle = "لا توجد بطولات أو بيانات مسجلة بعد. أنشئ بطولتك الأولى لتسجيل الأندية والسباحين والسباقات.",
    noClubsYet = "لا توجد أندية مسجلة بعد. اضغط على + نادي للإضافة.",
    noSwimmersYet = "لا يوجد سباحون مسجلون بعد. اضغط على + سباح للإضافة.",
    noStandingsYet = "لا توجد نقاط أندية بعد. أضف الأندية واعتمد السباقات لحساب الترتيب.",
    noRecordsYet = "لا توجد أرقام قياسية مسجلة بعد. اضغط على + رقم قياسي للإضافة.",
    noLiveEventsYet = "لا توجد سباقات لعرضها على لوحة النتائج المباشرة بعد.",
    noReportsYet = "أنشئ بطولة وأضف سباقات لإنشاء التقارير والكشوف.",
    quickTemplatesLabel = "قوالب سريعة للبطولة",
    templateShortCourse = "حوض قصير 25م",
    templateOlympic = "أولمبي 50م (8 حارات)",
    templateSprintDual = "لقاء سريع (6 حارات)",
    quickDatesLabel = "تاريخ البدء السريع",
    dateToday = "اليوم",
    dateTomorrow = "غداً",
    dateWeekend = "عطلة الأسبوع",
    advancedOptionsLabel = "خيارات متقدمة (القوانين والجلسات)",
    initialSessionsLabel = "عدد الجلسات الافتتاحية",
    saveAndAddAnotherBtn = "حفظ وإضافة آخر",
    livePreviewLabel = "معاينة السباق",
    quickPresetsLabel = "إعدادات جاهزة بضغطة واحدة",
    sessionMorningPreset = "الفترة الصباحية (08:30)",
    sessionAfternoonPreset = "الفترة المسائية (16:00)",
    sessionFinalsPreset = "جلسة النهائيات (17:30)",
    birthYearQuickLabel = "اختيار سريع لسنة الميلاد",
    codeAutoHint = "يُقترح تلقائياً ويمكنك تعديله"
)

val EnglishAppStrings = AppStrings(
    language = AppLanguage.ENGLISH,
    slide1Title = "Organize",
    slide1Subtitle = "Run heats, seeding, and poolside timing across SCM 25m, LCM 50m, and SCY courses with instant official results.",
    slide2Title = "Track",
    slide2Subtitle = "Monitor split times, club standings, and broken meet or national records live from deck to control room.",
    slide3Title = "Conquer",
    slide3Subtitle = "Manage every swim meet, start list, and electronic timing feed smoothly so every race hits its best.",
    enterCta = "Get Started",
    switchLanguageLabel = "العربية",
    navFeed = "Feed",
    navSeeding = "Seeding",
    navTiming = "Timing",
    navAwards = "Awards",
    navLive = "Live",
    newMeetAction = "New Meet",
    searchTitle = "Search Swimmers & Events",
    searchPlaceholder = "Search event, swimmer, or license...",
    settingsLabel = "Settings & Language",
    languageSectionTitle = "App Language",
    languageSectionSubtitle = "Switch cleanly between Arabic (RTL) and English (LTR)",
    updatesTitle = "App Updates",
    installedVersionPrefix = "Installed",
    checkingGithubReleases = "Checking GitHub Releases",
    upToDateTitle = "Up to Date",
    upToDateWithTag = "Latest GitHub release is",
    upToDateNoRelease = "No newer release published yet on GitHub Releases.",
    newVersionAvailable = "New Version Available:",
    packageLabel = "Package:",
    updateCheckFailed = "Update Check Failed",
    updateInfoFooter = "Updates are fetched from github.com/charfeddine23/LapFlow/releases and downloaded via your browser with the same signing key.",
    checkNow = "Check Now",
    downloadRelease = "Download Release",
    openReleases = "Open Releases",
    close = "Close",
    cancel = "Cancel",
    save = "Save",
    create = "Create",
    print = "Print",
    share = "Share",
    copy = "Copy",
    exportLabel = "Export",
    tabSessionsEvents = "Sessions & Events",
    tabClubs = "Clubs",
    tabSwimmers = "Swimmers",
    tabMeetSetup = "Meet Setup",
    kpiEvents = "Events",
    kpiSwimmers = "Swimmers",
    kpiEntries = "Entries",
    kpiRecords = "Records",
    officialLabel = "official",
    liveLabel = "live",
    clubsCompetingSuffix = "clubs competing",
    relaysLabel = "relays",
    sessionsLabel = "meet sessions",
    lanesLabel = "LANES",
    ageCutoffLabel = "Age Cutoff:",
    sessionsCountTitle = "Sessions",
    tapSessionSubtitle = "Tap a session to filter events below",
    addSessionBtn = "Session",
    allSessionsChip = "All Sessions",
    eventsScheduleTitle = "Events Schedule",
    eventsScheduleSubtitle = "Manage formats, seeding readiness, and poolside execution",
    addEventBtn = "Event",
    noEventsInSession = "No events in this session yet. Tap + Event to add one.",
    leadTimeLabel = "Lead Time",
    distanceLabel = "Distance",
    poolFormatLabel = "Pool Format",
    heatsWord = "heats",
    swimmersCompetingSuffix = "swimmers competing",
    recordsWord = "records",
    seedStartListBtn = "Seed & Start List",
    resultsTimingBtn = "Results & Timing",
    updateBannerTitle = "Update Available",
    updateBannerSubtitle = "Download signed APK from GitHub Releases",
    updateBtn = "Update",
    participatingClubs = "Participating Clubs",
    clubsSubtitle = "Team codes, regions, and registered athletes",
    addClubBtn = "Club",
    swimmerRoster = "Swimmer Roster",
    swimmersSubtitlePrefix = "Ages auto-calculated as of",
    addSwimmerBtn = "Swimmer",
    meetSettingsTitle = "Meet & Pool Settings",
    meetNameLabel = "Meet Name",
    venueLabel = "Venue / Pool Complex",
    cityLabel = "City",
    startDateLabel = "Start Date (yyyy-MM-dd)",
    ageCutoffDateLabel = "Age Cutoff (yyyy-MM-dd)",
    courseLabelTitle = "Course",
    rulesetLabelTitle = "Ruleset",
    poolLanesTitle = "Pool Lanes",
    seedingModeTitle = "Seeding Mode",
    saveMeetSettingsBtn = "Save Meet Settings",
    appUpdatesCardTitle = "Lap Flow App Updates",
    checkForUpdatesBtn = "Check for Updates",
    downloadUpdateBtn = "Download Update",
    githubReleasesBtn = "GitHub Releases",
    createNewMeetTitle = "Create New Swim Meet",
    createMeetBtn = "Create Meet",
    addSessionTitle = "Add Meet Session",
    sessionNameLabel = "Session Name",
    dateLabel = "Date (yyyy-MM-dd)",
    warmUpLabel = "Warm-up",
    startTimeLabel = "Start",
    addEventTitle = "Add Swimming Event",
    sessionLabel = "Session",
    strokeRelayLabel = "Stroke / Relay",
    genderLabel = "Gender",
    ageGroupLabel = "Age Group",
    heatFormatLabelTitle = "Heat Format",
    registerClubTitle = "Register Club / Team",
    clubCodeLabel = "Club Code",
    clubNameLabel = "Club Name",
    regionLabel = "Region",
    countryLabel = "Country",
    saveClubBtn = "Save Club",
    registerSwimmerTitle = "Register Swimmer",
    firstNameLabel = "First Name",
    lastNameLabel = "Last Name",
    birthdateLabel = "Birthdate (yyyy-MM-dd)",
    licenseIdLabel = "License / Federation ID",
    registerBtn = "Register",
    seedingTabHeatSheet = "Heat Sheet & Lanes",
    seedingTabEntries = "Entries & Relays",
    meetEventsTitle = "Meet Events",
    noEventsAvailable = "No events available. Add an event from the Feed tab.",
    seedingEngineTitle = "Seeding Engine",
    autoSeedBtn = "Auto-Seed Event",
    reSeedBtn = "Re-Seed Start List",
    generateFinalsBtn = "Generate A / B Finals from Prelims",
    tapOtherLaneSwap = "Lane selected — tap any other lane to swap",
    notSeededYet = "Not seeded yet. Tap Auto-Seed Event above to generate heats & lanes.",
    tapToSwapHint = "lanes • Tap to swap",
    emptyLane = "Empty",
    eventEntriesTitle = "Event Entries",
    eventEntriesSubtitle = "Manage entry times, scratches, exhibition flags & relay legs",
    addEntryBtn = "Entry",
    addRelayBtn = "Relay",
    noEntriesYet = "No entries yet. Tap + Entry to register competitors.",
    editSeedBtn = "Edit Seed",
    lineupBtn = "Lineup",
    scratchBtn = "Scratch",
    restoreBtn = "Restore",
    addSwimmerEntryTitle = "Add Swimmer Entry",
    entryTimeHint = "Entry Time (mm:ss.cc, ss.cc, or NT)",
    exhibitionLabel = "Exhibition",
    timeTrialLabel = "Time Trial",
    addRelayEntryTitle = "Add Relay Team Entry",
    relayLabelInput = "Relay Label",
    editSeedDialogTitle = "Edit Seed Time & Flags",
    seedTimeInput = "Seed Time (mm:ss.cc or NT)",
    relayLineupTitle = "Relay Lineup:",
    legPrefix = "Leg",
    saveLineupBtn = "Save Lineup",
    timingEventsTitle = "Timing Events",
    selectEventTimingEmpty = "Select or create an event to open the timing console.",
    tapLaneHint = "Tap any lane to enter final time, splits, reaction time or DQ",
    simTouchpadsBtn = "Sim Touchpads",
    feedCsvBtn = "Feed/CSV",
    markOfficialBtn = "Official",
    noHeatsSeededTiming = "This event has no seeded heats yet. Seed the event in Seeding first.",
    seedShortLabel = "Seed:",
    rtShortLabel = "RT",
    finalLabel = "FINAL",
    splitsPrefix = "Splits:",
    timingLogTitle = "Timing Feed & Control Log",
    ingestFeedTitle = "Ingest Electronic Timing Feed",
    ingestFeedSubtitle = "Paste Omega/ALGE/Colorado packet or CSV rows (event,heat,lane,time,splits,status,dqCode)",
    parseApplyBtn = "Parse & Apply",
    finalTimeHeader = "FINAL TIME",
    timeInputPlaceholder = "mm:ss.cc or digits",
    parsedPrefix = "Parsed ->",
    splitsInputLabel = "Splits (comma separated)",
    rtInputLabel = "RT (s)",
    selectDqTitle = "Select DQ Code (FINA / World Aquatics):",
    refereeNoteLabel = "Referee Note (optional)",
    saveResultBtn = "Save Result",
    tabTeamPoints = "Team Points",
    tabHighPoint = "High Point",
    tabRecords = "Records",
    tabScoringConfig = "Scoring Config",
    teamPointsMedalsTitle = "Team Points & Medals",
    officialEventsSuffix = "official events",
    ptsUnit = "pts",
    highPointTitle = "Individual High-Point Leaders",
    highPointSubtitle = "Combined individual points from official events",
    noHighPointYet = "No official individual points recorded for this age group yet.",
    allFilter = "ALL",
    brokenRecordsHeader = "Records Broken / Tied in Meet",
    recordsTableTitle = "Record Tables",
    recordsTableSubtitle = "Auto-checked against heat results",
    addRecordBtn = "Record",
    scoringConfigTitle = "Point Scoring System",
    scoringNameLabel = "System Name",
    pointsCsvLabel = "Place Points (comma separated)",
    relayMultiplierLabel = "Relay Multiplier",
    splitTiesLabel = "Split Points Equally on Ties",
    saveScoringBtn = "Save Scoring Config",
    addRecordDialogTitle = "Add Record Entry",
    recordLevelLabelTitle = "Record Level",
    recordTimeLabel = "Record Time (mm:ss.cc)",
    holderNameLabel = "Holder Name",
    holderClubLabel = "Club / Nation",
    saveRecordBtn = "Save Record",
    tabLiveScoreboard = "Live Scoreboard",
    tabPrintReports = "Print & Reports",
    tabImportExport = "JSON / CSV / Lenex",
    liveSearchPlaceholder = "Search swimmer, club code, or event...",
    inPoolBannerPrefix = "IN POOL:",
    scheduledNotSeeded = "Scheduled — not yet seeded",
    printableReportsTitle = "Printable Reports",
    printHtmlPdfBtn = "Print / PDF",
    dataExchangeTitle = "Structured Data Exchange",
    importJsonBtn = "Import JSON",
    clearAllDataBtn = "Clear All Data",
    importJsonDialogTitle = "Import Meet JSON",
    importJsonSubtitle = "Paste exported Lap Flow JSON:",
    importMeetBtn = "Import Meet",
    noMeetTitle = "Workspace Empty & Ready",
    noMeetSubtitle = "No meets or records yet. Create your first swim meet to add clubs, swimmers, and events.",
    noClubsYet = "No clubs registered yet. Tap + Club to add one.",
    noSwimmersYet = "No swimmers registered yet. Tap + Swimmer to add one.",
    noStandingsYet = "No club standings yet. Add clubs and mark events official to calculate points.",
    noRecordsYet = "No records added yet. Tap + Record to add one.",
    noLiveEventsYet = "No events to display on the live scoreboard yet.",
    noReportsYet = "Create a meet and add events to generate reports.",
    quickTemplatesLabel = "Quick Meet Presets",
    templateShortCourse = "25m Short Course",
    templateOlympic = "50m Olympic (8 Lanes)",
    templateSprintDual = "Sprint Dual (6 Lanes)",
    quickDatesLabel = "Quick Start Date",
    dateToday = "Today",
    dateTomorrow = "Tomorrow",
    dateWeekend = "Weekend",
    advancedOptionsLabel = "Advanced (Ruleset, Seeding & Sessions)",
    initialSessionsLabel = "Initial Sessions",
    saveAndAddAnotherBtn = "Save & Add Another",
    livePreviewLabel = "Event Preview",
    quickPresetsLabel = "One-Tap Presets",
    sessionMorningPreset = "Morning Prelims (08:30)",
    sessionAfternoonPreset = "Afternoon Heats (16:00)",
    sessionFinalsPreset = "Evening Finals (17:30)",
    birthYearQuickLabel = "Quick Birth Year",
    codeAutoHint = "Auto-suggested, editable"
)

fun stringsForLanguage(language: AppLanguage): AppStrings {
    return if (language == AppLanguage.ARABIC) ArabicAppStrings else EnglishAppStrings
}

val LocalAppStrings = compositionLocalOf { ArabicAppStrings }
