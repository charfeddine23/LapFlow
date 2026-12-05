package com.example.engine

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.*
import com.example.util.TimeFormatters
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale

object ReportGenerator {

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    fun generateHeatSheetText(workspace: MeetWorkspace, event: SwimEvent): String {
        val clubsById = workspace.clubs.associateBy { it.id }
        val swimmersById = workspace.swimmers.associateBy { it.id }
        val entriesById = workspace.entries.associateBy { it.id }

        val sb = StringBuilder()
        sb.appendLine("========================================================")
        sb.appendLine("HEAT SHEET / START LIST — ${workspace.meet.name}")
        sb.appendLine("${workspace.meet.venue} (${workspace.meet.course.label}) | ${workspace.meet.startDateIso}")
        sb.appendLine("Event ${event.eventNumber}: ${event.title} [${event.heatFormat.label}]")
        sb.appendLine("========================================================")

        if (event.heats.isEmpty()) {
            sb.appendLine("No heats seeded yet.")
        } else {
            event.heats.forEach { heat ->
                sb.appendLine()
                sb.appendLine("--- ${heat.roundType.label} • Heat ${heat.heatNumber} ---")
                sb.appendLine(String.format(Locale.US, "%-4s %-24s %-6s %-9s %-6s", "LN", "SWIMMER / RELAY", "CLUB", "SEED", "FLAGS"))
                heat.lanes.sortedBy { it.laneNumber }.forEach { lane ->
                    val entry = entriesById[lane.entryId]
                    val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                    val name = when {
                        entry == null -> "Unknown"
                        event.isRelay -> entry.relayName ?: "$clubCode Relay"
                        else -> swimmersById[entry.swimmerId]?.fullName ?: "Unknown"
                    }
                    val seed = TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs)
                    val flags = buildList {
                        if (entry?.isExhibition == true) add("EXH")
                        if (entry?.isTimeTrial == true) add("TT")
                        if (lane.status != EntryStatus.ACTIVE) add(lane.status.shortCode)
                    }.joinToString(",")
                    sb.appendLine(String.format(Locale.US, "L%-3d %-24s %-6s %-9s %s", lane.laneNumber, name.take(24), clubCode, seed, flags))
                    if (event.isRelay && entry != null && entry.relayLegSwimmerIds.isNotEmpty()) {
                        val legs = entry.relayLegSwimmerIds.mapIndexed { idx, sId ->
                            "${idx + 1}) ${swimmersById[sId]?.lastName ?: "TBD"}"
                        }.joinToString("  ")
                        sb.appendLine("     Legs: $legs")
                    }
                }
            }
        }
        return sb.toString()
    }

    fun generateEventResultsText(workspace: MeetWorkspace, event: SwimEvent): String {
        val clubsById = workspace.clubs.associateBy { it.id }
        val swimmersById = workspace.swimmers.associateBy { it.id }
        val entriesById = workspace.entries.associateBy { it.id }

        val sb = StringBuilder()
        sb.appendLine("========================================================")
        sb.appendLine("RESULTS SHEET (${event.status.label.uppercase()}) — ${workspace.meet.name}")
        sb.appendLine("Event ${event.eventNumber}: ${event.title} | ${workspace.meet.course.label}")
        sb.appendLine("========================================================")

        val rounds = event.heats.groupBy { it.roundType }
        rounds.forEach { (roundType, heats) ->
            sb.appendLine()
            sb.appendLine("=== ${roundType.label} ===")
            val allLanes = heats.flatMap { it.lanes }
                .sortedWith(
                    compareBy<LaneAssignment>(
                        { it.place == null },
                        { it.place ?: Int.MAX_VALUE },
                        { it.status.ordinal }
                    )
                )
            sb.appendLine(String.format(Locale.US, "%-4s %-22s %-6s %-9s %-9s %s", "PL", "SWIMMER / RELAY", "CLUB", "SEED", "FINAL", "NOTES"))
            allLanes.forEach { lane ->
                val entry = entriesById[lane.entryId]
                val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: "---"
                val name = when {
                    entry == null -> "Unknown"
                    event.isRelay -> entry.relayName ?: "$clubCode Relay"
                    else -> swimmersById[entry.swimmerId]?.fullName ?: "Unknown"
                }
                val plStr = lane.place?.toString() ?: lane.status.shortCode
                val seedStr = TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs)
                val finalStr = if (lane.status == EntryStatus.ACTIVE) TimeFormatters.formatSwimTime(lane.resultTimeMs) else lane.status.shortCode
                val notes = buildList {
                    if (lane.brokenRecords.isNotEmpty()) add("NEW ${lane.brokenRecords.joinToString("/") { it.shortCode }}")
                    if (lane.tiedRecords.isNotEmpty()) add("TIED ${lane.tiedRecords.joinToString("/") { it.shortCode }}")
                    if (entry?.isExhibition == true) add("EXH")
                    if (!lane.dqCode.isNullOrBlank()) add(lane.dqCode)
                }.joinToString(" | ")
                sb.appendLine(String.format(Locale.US, "%-4s %-22s %-6s %-9s %-9s %s", plStr, name.take(22), clubCode, seedStr, finalStr, notes))
                if (lane.splitsMs.isNotEmpty()) {
                    sb.appendLine("     Splits: ${lane.splitsMs.joinToString(" / ") { TimeFormatters.formatSwimTime(it) }}")
                }
            }
        }
        return sb.toString()
    }

    fun generateStandingsText(workspace: MeetWorkspace, standings: List<ClubStanding>): String {
        val sb = StringBuilder()
        sb.appendLine("========================================================")
        sb.appendLine("TEAM POINTS & MEDAL STANDINGS — ${workspace.meet.name}")
        sb.appendLine("Scoring: ${workspace.scoringConfig.name}")
        sb.appendLine("========================================================")
        sb.appendLine(String.format(Locale.US, "%-4s %-6s %-22s %3s %3s %3s %8s", "RK", "CODE", "CLUB", "G", "S", "B", "POINTS"))
        standings.forEach { s ->
            sb.appendLine(
                String.format(
                    Locale.US,
                    "%-4d %-6s %-22s %3d %3d %3d %8.1f",
                    s.rank,
                    s.club.code,
                    s.club.name.take(22),
                    s.gold,
                    s.silver,
                    s.bronze,
                    s.totalPoints
                )
            )
        }
        return sb.toString()
    }

    fun generateResultsCsv(workspace: MeetWorkspace): String {
        val clubsById = workspace.clubs.associateBy { it.id }
        val swimmersById = workspace.swimmers.associateBy { it.id }
        val entriesById = workspace.entries.associateBy { it.id }

        val sb = StringBuilder()
        sb.appendLine("eventNumber,eventTitle,round,heatNumber,lane,swimmerOrRelay,clubCode,seedTime,resultTime,place,status,dqCode,splits,recordsBroken")
        workspace.events.sortedBy { it.eventNumber }.forEach { event ->
            event.heats.forEach { heat ->
                heat.lanes.sortedBy { it.laneNumber }.forEach { lane ->
                    val entry = entriesById[lane.entryId]
                    val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: ""
                    val name = if (event.isRelay) {
                        entry?.relayName ?: ""
                    } else {
                        entry?.swimmerId?.let { swimmersById[it]?.fullName } ?: ""
                    }
                    val seed = TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs)
                    val res = TimeFormatters.formatSwimTime(lane.resultTimeMs)
                    val splits = lane.splitsMs.joinToString(";") { TimeFormatters.formatSwimTime(it) }
                    val recs = lane.brokenRecords.joinToString(";") { it.shortCode }
                    sb.appendLine(
                        "${event.eventNumber},\"${event.title}\",${heat.roundType.shortCode},${heat.heatNumber},${lane.laneNumber},\"$name\",$clubCode,$seed,$res,${lane.place ?: ""},${lane.status.shortCode},${lane.dqCode ?: ""},$splits,$recs"
                    )
                }
            }
        }
        return sb.toString()
    }

    fun exportWorkspaceJson(workspace: MeetWorkspace): String {
        val adapter = moshi.adapter(MeetWorkspace::class.java).indent("  ")
        return adapter.toJson(workspace)
    }

    fun importWorkspaceJson(json: String): Result<MeetWorkspace> {
        return runCatching {
            val adapter = moshi.adapter(MeetWorkspace::class.java)
            adapter.fromJson(json) ?: error("Invalid Meet JSON payload")
        }
    }

    fun generateLenexLikeXml(workspace: MeetWorkspace): String {
        val clubsById = workspace.clubs.associateBy { it.id }
        val swimmersById = workspace.swimmers.associateBy { it.id }
        val entriesById = workspace.entries.associateBy { it.id }

        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<LENEX version="3.0">""")
        sb.appendLine("""  <CONSTRUCTOR name="Lap Flow Meet Manager" version="1.0"/>""")
        sb.appendLine("""  <MEETS>""")
        sb.appendLine("""    <MEET name="${escapeXml(workspace.meet.name)}" city="${escapeXml(workspace.meet.city)}" course="${workspace.meet.course.code}">""")
        sb.appendLine("""      <POOL name="${escapeXml(workspace.meet.venue)}" lanecount="${workspace.meet.laneCount}"/>""")
        sb.appendLine("""      <SESSIONS>""")
        workspace.sessions.sortedBy { it.sessionNumber }.forEach { session ->
            sb.appendLine("""        <SESSION number="${session.sessionNumber}" date="${session.dateIso}" name="${escapeXml(session.name)}">""")
            sb.appendLine("""          <EVENTS>""")
            workspace.events.filter { it.sessionId == session.id }.sortedBy { it.eventNumber }.forEach { event ->
                sb.appendLine("""            <EVENT number="${event.eventNumber}" gender="${event.gender.shortCode}" round="${event.heatFormat.name}">""")
                sb.appendLine("""              <SWIMSTYLE distance="${event.distanceMeters}" stroke="${event.stroke.shortCode}" relaycount="${if (event.isRelay) 4 else 1}"/>""")
                sb.appendLine("""              <HEATS>""")
                event.heats.forEach { heat ->
                    sb.appendLine("""                <HEAT number="${heat.heatNumber}" round="${heat.roundType.shortCode}">""")
                    heat.lanes.sortedBy { it.laneNumber }.forEach { lane ->
                        val entry = entriesById[lane.entryId]
                        val clubCode = entry?.let { clubsById[it.clubId]?.code } ?: ""
                        val athlete = entry?.swimmerId?.let { swimmersById[it]?.fullName } ?: entry?.relayName ?: ""
                        val swimTime = TimeFormatters.formatSwimTime(lane.resultTimeMs, padMinutes = true)
                        val seedTime = TimeFormatters.formatSwimTime(entry?.effectiveSeedTimeMs, padMinutes = true)
                        sb.appendLine("""                  <RESULT lane="${lane.laneNumber}" athlete="${escapeXml(athlete)}" club="$clubCode" entrytime="$seedTime" swimtime="$swimTime" status="${lane.status.shortCode}" place="${lane.place ?: 0}"/>""")
                    }
                    sb.appendLine("""                </HEAT>""")
                }
                sb.appendLine("""              </HEATS>""")
                sb.appendLine("""            </EVENT>""")
            }
            sb.appendLine("""          </EVENTS>""")
            sb.appendLine("""        </SESSION>""")
        }
        sb.appendLine("""      </SESSIONS>""")
        sb.appendLine("""    </MEET>""")
        sb.appendLine("""  </MEETS>""")
        sb.appendLine("""</LENEX>""")
        return sb.toString()
    }

    fun printReportHtml(context: Context, jobTitle: String, preformattedReport: String) {
        val escaped = preformattedReport
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <style>
                body { font-family: monospace; font-size: 11px; color: #111827; padding: 20px; }
                h2 { font-family: sans-serif; color: #0F172A; border-bottom: 2px solid #0284C7; padding-bottom: 6px; }
                pre { white-space: pre-wrap; line-height: 1.45; }
              </style>
            </head>
            <body>
              <h2>${escapeXml(jobTitle)}</h2>
              <pre>$escaped</pre>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter(jobTitle)
                printManager.print(jobTitle, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun shareTextReport(context: Context, subject: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, content)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Export $subject").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun escapeXml(input: String): String = input
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}
