package com.sadaqahcode.muslimlauncher.domain.model

import androidx.annotation.StringRes
import com.sadaqahcode.muslimlauncher.R

enum class ToolId(val key: String) {
    Qibla("qibla"),
    Tasbih("tasbih"),
    Salawat("salawat"),
    Adhkar("adhkar"),
    Hijri("hijri"),
    Fasting("fasting"),
    Sadaqah("sadaqah"),
    PrayerTimes("prayer_times"),
    QadhaTracker("qadha_tracker"),
    QuranTracker("quran_tracker"),
    DuaCollection("dua_collection"),
    AsmaulHusna("asmaul_husna"),
    PrayerFocus("prayer_focus"),
    RamadanPlanner("ramadan_planner"),
    HadithReference("hadith_reference"),
    IslamicKnowledge("islamic_knowledge"),
    Manzil("manzil"),
    Jumuah("jumuah"),
    TravelPrayerGuide("travel_prayer_guide"),
    FaraidCalculator("faraid_calculator"),
    WasiatNotes("wasiat_notes"),
    MasjidFinder("masjid_finder"),
    HalalFoodFinder("halal_food_finder"),
    IslamCalculator("islam_calculator"),
    IslamicCountdown("islamic_countdown"),
    RemindMe("remind_me");

    companion object {
        private val byKey = entries.associateBy { it.key }
        fun fromKey(k: String): ToolId? = byKey[k]
    }
}

enum class ToolGroup { Worship, Tracking, Knowledge, Finance, Journey, Seasonal }

enum class ToolContext { Friday, Ramadan, AyyamAlBid, Eid }

data class Tool(
    val id: ToolId,
    val group: ToolGroup,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val context: ToolContext? = null,
    val defaultEnabled: Boolean = true,
)


object ToolRegistry {
    val all: List<Tool> = listOf(

        Tool(ToolId.Qibla, ToolGroup.Worship, R.string.tool_qibla_title, R.string.tool_qibla_sub), // DONE: Local qibla direction utility.
        Tool(ToolId.Tasbih, ToolGroup.Worship, R.string.tool_tasbih_title, R.string.tool_tasbih_sub), // DONE: Local counter without worship scoring.
        Tool(ToolId.IslamicCountdown, ToolGroup.Seasonal, R.string.tool_islamic_countdown_title, R.string.tool_islamic_countdown_sub), // DONE: API-backed Islamic event awareness.
        Tool(ToolId.DuaCollection, ToolGroup.Worship, R.string.tool_dua_collection_title, R.string.tool_dua_collection_sub), // DONE: API-backed situational supplications.
        Tool(ToolId.Salawat, ToolGroup.Worship, R.string.tool_salawat_title, R.string.tool_salawat_sub), // DONE: API-backed salawat collection.
        Tool(ToolId.Adhkar, ToolGroup.Worship, R.string.tool_adhkar_title, R.string.tool_adhkar_sub), // DONE: API-backed remembrance collection.

        Tool(ToolId.AsmaulHusna, ToolGroup.Knowledge, R.string.tool_asmaul_husna_title, R.string.tool_asmaul_husna_sub), // TODO: Replace placeholder with sourced names, meanings, and explanations.
        Tool(ToolId.IslamCalculator, ToolGroup.Finance, R.string.tool_islam_calculator_title, R.string.tool_islam_calculator_sub), // TODO: Unified calculator for supported Islamic obligations.
        Tool(ToolId.PrayerFocus, ToolGroup.Worship, R.string.tool_prayer_focus_title, R.string.tool_prayer_focus_sub), // PLANNED: Launcher-wide focus mode with DND and temporary UI changes.

        // Tool(ToolId.IslamicKnowledge, ToolGroup.Knowledge, R.string.tool_islamic_knowledge_title, R.string.tool_islamic_knowledge_sub), // REVIEW: Limit scope to practical references; avoid a general content portal.
        // Tool(ToolId.Hijri, ToolGroup.Seasonal, R.string.tool_hijri_title, R.string.tool_hijri_sub), // REVIEW: Useful only if extended with calendar navigation or date conversion.
        // Tool(ToolId.PrayerTimes, ToolGroup.Worship, R.string.tool_prayer_times_title, R.string.tool_prayer_times_sub), // INTEGRATE: Extend the existing home prayer-time experience instead of duplicating it.
        // Tool(ToolId.MasjidFinder, ToolGroup.Journey, R.string.tool_masjid_finder_title, R.string.tool_masjid_finder_sub), // PLANNED: Next MVP; privacy-aware discovery of nearby mosques.
        // Tool(ToolId.RemindMe, ToolGroup.Worship, R.string.tool_remind_me_title, R.string.tool_remind_me_sub), // REVIEW: Generic local reminder; Islamic tool classification is undecided.
        // Tool(ToolId.Fasting, ToolGroup.Tracking, R.string.tool_fasting_title, R.string.tool_fasting_sub), // REVIEW: Private fasting records without streaks or performance scoring.
        // Tool(ToolId.QadhaTracker, ToolGroup.Tracking, R.string.tool_qadha_tracker_title, R.string.tool_qadha_tracker_sub, defaultEnabled = false), // REVIEW: Private records of outstanding obligations.
        // Tool(ToolId.QuranTracker, ToolGroup.Tracking, R.string.tool_quran_tracker_title, R.string.tool_quran_tracker_sub, defaultEnabled = false), // REVIEW: Prefer reading bookmarks and continuity over performance tracking.
        // Tool(ToolId.RamadanPlanner, ToolGroup.Seasonal, R.string.tool_ramadan_planner_title, R.string.tool_ramadan_planner_sub, context = ToolContext.Ramadan, defaultEnabled = false), // DEFERRED: Contextual Ramadan planning without productivity pressure.
        // Tool(ToolId.HadithReference, ToolGroup.Knowledge, R.string.tool_hadith_reference_title, R.string.tool_hadith_reference_sub, defaultEnabled = false), // DEFERRED: Searchable, sourced hadith reference with verified metadata.
        // Tool(ToolId.Jumuah, ToolGroup.Worship, R.string.tool_jumuah_title, R.string.tool_jumuah_sub, context = ToolContext.Friday, defaultEnabled = false), // REVIEW: Prefer contextual Friday guidance over a permanent standalone tool.
        // Tool(ToolId.TravelPrayerGuide, ToolGroup.Journey, R.string.tool_travel_prayer_guide_title, R.string.tool_travel_prayer_guide_sub, defaultEnabled = false), // PLANNED: Next MVP; practical and sourced guidance for travelers.
        // Tool(ToolId.FaraidCalculator, ToolGroup.Finance, R.string.tool_faraid_calculator_title, R.string.tool_faraid_calculator_sub, defaultEnabled = false), // DEFERRED: Advanced inheritance calculations requiring scholarly validation.
        // Tool(ToolId.WasiatNotes, ToolGroup.Finance, R.string.tool_wasiat_notes_title, R.string.tool_wasiat_notes_sub, defaultEnabled = false), // DEFERRED: Sensitive private notes with privacy and legal considerations.
        // Tool(ToolId.Manzil, ToolGroup.Worship, R.string.tool_manzil_title, R.string.tool_manzil_sub, defaultEnabled = false), // REVIEW: Consider integration with existing reading collections.
        // Tool(ToolId.HalalFoodFinder, ToolGroup.Journey, R.string.tool_halal_food_finder_title, R.string.tool_halal_food_finder_sub, defaultEnabled = false), // DEFERRED: Requires trustworthy halal data, location coverage, and privacy safeguards.
    )


    val byId: Map<ToolId, Tool> = all.associateBy { it.id }
    internal val defaultOrder: List<ToolId> = all.map { it.id }
}

data class ToolPreferences(
    val enabledOverrides: Map<ToolId, Boolean> = emptyMap(),
    val order: List<ToolId> = emptyList(),
) {
    fun isEnabled(id: ToolId): Boolean =
        enabledOverrides[id] ?: ToolRegistry.byId[id]?.defaultEnabled ?: false
}

data class ToolSection(val group: ToolGroup, val tools: List<Tool>)
data class ResolvedTools(
    val sections: List<ToolSection>,
    val banner: Tool?,
    val tools: List<Tool>,
)

fun resolveTools(prefs: ToolPreferences, today: Set<ToolContext>): ResolvedTools {
    val visible = ToolRegistry.all
        .filter { prefs.isEnabled(it.id) }
        .filter { it.context == null || it.context in today }

    val orderIndex = buildMap {
        prefs.order.forEachIndexed { i, id -> put(id, i) }
        ToolRegistry.defaultOrder.forEachIndexed { i, id ->
            putIfAbsent(id, prefs.order.size + i)
        }
    }
    val sorted = visible.sortedBy { orderIndex[it.id] ?: Int.MAX_VALUE }

    val banner = sorted.firstOrNull { it.context != null }
    val tools = sorted.filter { it != banner }

    val sections = ToolGroup.entries.mapNotNull { g ->
        tools.filter { it.group == g }.takeIf { it.isNotEmpty() }
            ?.let { ToolSection(g, it) }
    }
    return ResolvedTools(sections, banner, tools)
}