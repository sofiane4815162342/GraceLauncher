package com.galaxyrio.gracelauncher.data

import android.content.ComponentName
import android.icu.text.AlphabeticIndex
import android.icu.text.Transliterator
import android.icu.util.ULocale
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.ImageBitmap
import java.text.Normalizer
import java.util.Locale

data class LauncherApp(
    val componentName: ComponentName,
    val label: String,
    val icon: ImageBitmap?,
    val monochromeIcon: ImageBitmap? = null,
    val originalLabel: String = label,
    val iconPackPackage: String? = null,
    val monochromeScale: Float = 1.4f,
    val shortcut: LauncherShortcut? = null,
    /** Describe the original app icon, independently of packs and designer overrides. */
    val isSystemApp: Boolean = false,
    val isAdaptiveIcon: Boolean = false,
    /** Preserve the enabled-pack match when a designer source changes the displayed artwork. */
    val themeIconPackPackage: String? = iconPackPackage,
    val folderId: String? = null,
    /** null preserves the original personal-profile identities. */
    val user: android.os.UserHandle? = null,
    val userSerial: Long? = null,
    val isPrivateSpace: Boolean = false,
    val showPrivateIndicator: Boolean = true,
    /** First installation, not the last update; used by the built-in recent folder. */
    val firstInstallTime: Long = 0L,
    val isLauncherSettings: Boolean = false,
    val isWorkProfile: Boolean = false,
    val showWorkIndicator: Boolean = true,
    /** Per-item icon-display override saved in the designer; null follows the shared setting. */
    val iconDisplay: IconDisplaySettings? = null,
    /** Dominant color of the original app icon, before any pack/design. Null means neutral/unavailable. */
    val originalIconColor: Int? = null,
    /** Inline stacks still need a distinct icon in editors and selection lists. */
    val isAppStack: Boolean = false,
    /** Original profile artwork survives pack/design changes and temporary quiet mode. */
    val profileIconSource: com.galaxyrio.gracelauncher.data.icons.ProfileIconSource? = null,
    /** Identifies personal-profile source artwork without retaining its decoded layers in the UI. */
    val iconSourceRevision: Any? = null,
    /** Provider-supplied English label; never replaces the displayed name. */
    val englishLabel: String? = null,
    /** Clone profiles live alongside personal apps, with their own user identity and badge. */
    val isCloneProfile: Boolean = false,
    val isWidgetStack: Boolean = false,
    /** System archive state (API 35+). Archived apps stay out of every list but remain searchable. */
    val isArchived: Boolean = false,
    /** System suspension state (Hail, paused apps, `pm suspend`). The app keeps its place with a greyed-out icon. */
    val isSuspended: Boolean = false,
    /** Draw outside the artwork bounds, at the size of the launcher slot. */
    val trayShadowDesign: IconDesign? = null,
) {
    /** Profile-scoped key of the launcher activity this entry belongs to. */
    internal val activityKey: String get() = userSerial?.let { "profile:$it:${componentName.flattenToString()}" }
        ?: componentName.flattenToString()
    val key: String = folderId?.let { "folder:$it" } ?: shortcut?.key ?: activityKey
    val packageName: String = componentName.packageName
    val sortKey: String = appSortKey(label)
    val section: String = sectionForLabel(label)
}

/** Cyrillic and Greek letters that share a glyph with a Latin one anchor one merged section. */
private val latinHomoglyphs = mapOf(
    'А' to 'A', 'В' to 'B', 'Е' to 'E', 'К' to 'K', 'М' to 'M', 'Н' to 'H',
    'О' to 'O', 'Р' to 'P', 'С' to 'C', 'Т' to 'T', 'Х' to 'X',
    'Α' to 'A', 'Β' to 'B', 'Ε' to 'E', 'Ζ' to 'Z', 'Η' to 'H', 'Ι' to 'I',
    'Κ' to 'K', 'Μ' to 'M', 'Ν' to 'N', 'Ο' to 'O', 'Ρ' to 'P', 'Τ' to 'T',
    'Υ' to 'Y', 'Χ' to 'X',
)

/** The label's first letter in its own script, or null before any other character. */
internal fun labelFirstLetter(label: String): String? {
    val normalized = Normalizer.normalize(label.trim(), Normalizer.Form.NFKC)
    if (normalized.isEmpty()) return null
    val initial = normalized.codePointAt(0)
    if (!Character.isLetter(initial)) return null
    return String(Character.toChars(initial)).uppercase(Locale.ROOT)
}

private val combiningMarks = Regex("\\p{Mn}+")
private val spacing = Regex("\\s+")
private val sortKeys = object : LinkedHashMap<String, String>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 512
}

/** One cached key drives both the A–Z section and the order within it. */
@Synchronized
fun appSortKey(label: String): String = sortKeys.getOrPut(label) {
    val normalized = romanizeRussianLabel(Normalizer.normalize(label.trim(), Normalizer.Form.NFKC))
    val romanized = when {
        normalized.all { it.code < 128 } -> normalized
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> RomanizedLabels.transform(normalized)
        else -> normalized
    }
    val folded = Normalizer.normalize(romanized, Normalizer.Form.NFKD)
        .replace(combiningMarks, "").replace(spacing, "").lowercase(Locale.ROOT)
    // Android 9 has no public Transliterator. Its native Chinese index still
    // supplies pinyin initials; other untransliterated scripts retain a letter
    // section instead of all being dumped into '#'. No hidden API or font table.
    if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P && folded.isNotEmpty() &&
        Character.UnicodeScript.of(folded.codePointAt(0)) == Character.UnicodeScript.HAN
    ) {
        val bucket = legacyChineseIndex.getBucket(legacyChineseIndex.getBucketIndex(folded))?.label.orEmpty()
        if (bucket.length == 1 && bucket[0] in 'A'..'Z') bucket.lowercase(Locale.ROOT) + folded else folded
    } else folded
}

private val legacyChineseIndex by lazy {
    AlphabeticIndex<Any>(ULocale.SIMPLIFIED_CHINESE).addLabels(ULocale.ENGLISH).buildImmutableIndex()
}

@RequiresApi(Build.VERSION_CODES.Q)
private object RomanizedLabels {
    // Han uses pinyin; kana, Hangul, Cyrillic, Greek, etc. use ICU's script
    // transliterations. Latin-ASCII also handles accents, ligatures and stroke letters.
    private val transliterator = runCatching { Transliterator.getInstance("Any-Latin; Latin-ASCII") }.getOrNull()
    fun transform(label: String): String = transliterator?.transliterate(label) ?: label
}

/**
 * The section shows an alphabetic label's first letter as written instead of
 * its transliteration bucket: it keeps its native letter (Я stays Я, Γ stays Γ)
 * or, unless [splitLookAlike] is set, joins the Latin homoglyph's section
 * (К joins K, Ρ joins P). A homoglyph section is always displayed by its Latin
 * letter only — no duplicate glyph. Han labels keep their pinyin section
 * because a section per ideograph would not be an index at all; every other
 * script keeps the romanized A–Z section, including the search index and
 * within-section order.
 */
fun sectionForLabel(label: String, splitLookAlike: Boolean = false): String {
    val initial = labelFirstLetter(label) ?: return sectionForSortKey(appSortKey(label))
    val native = when (Character.UnicodeScript.of(initial.codePointAt(0))) {
        Character.UnicodeScript.CYRILLIC -> initial
        // Greek uppercase keeps its tonos (ά → Ά); sections show the bare letter.
        Character.UnicodeScript.GREEK ->
            Normalizer.normalize(initial, Normalizer.Form.NFKD).replace(combiningMarks, "").ifEmpty { initial }
        else -> return sectionForSortKey(appSortKey(label))
    }
    return if (splitLookAlike) native else latinHomoglyphs[native[0]]?.toString() ?: native
}

/** Latin sections first, then Cyrillic in Russian order, Greek in Greek order, other scripts, then '#'. */
internal val SectionOrder: Comparator<String> = compareBy { section: String -> sectionOrderKey(section) }

private val russianSectionOrder: Map<String, Int> =
    russianAlphabet.mapIndexed { index, letter -> letter.uppercaseChar().toString() to index }.toMap()

private const val greekAlphabet = "αβγδεζηθικλμνξοπρστυφχψω"

private val greekSectionOrder: Map<String, Int> =
    greekAlphabet.mapIndexed { index, letter -> letter.uppercaseChar().toString() to index }.toMap()

// Tiers within the section rail: 0 Latin A–Z, 1 Russian Cyrillic, 2 other
// Cyrillic by code point, 3 Greek, 4 other scripts, 5 '#'.
private fun sectionOrderKey(section: String): String = when {
    section.length == 1 && section[0] in 'A'..'Z' -> "0$section"
    section in russianSectionOrder -> "1" + russianSectionOrder.getValue(section).toString().padStart(2, '0')
    section.length == 1 &&
        Character.UnicodeScript.of(section.codePointAt(0)) == Character.UnicodeScript.CYRILLIC ->
        "2" + section.codePointAt(0).toString().padStart(5, '0')
    section in greekSectionOrder -> "3" + greekSectionOrder.getValue(section).toString().padStart(2, '0')
    section == "#" -> "5"
    else -> "4$section"
}

private fun sectionForSortKey(key: String): String {
    if (key.isEmpty()) return "#"
    val initial = key.uppercase(Locale.ROOT).codePointAt(0)
    return if (Character.isLetter(initial)) String(Character.toChars(initial)) else "#"
}

/** The pre-multilingual policy: every label lands in its romanized A–Z bucket. */
internal fun romanizedSection(label: String): String = sectionForSortKey(appSortKey(label))

/** Stable across refreshes and renames, regardless of the device UI language. */
val LauncherAppOrder: Comparator<LauncherApp> = appOrder { it.section }

/** The same policy under another section function, e.g. look-alike letters kept apart. */
internal fun appOrder(section: (LauncherApp) -> String): Comparator<LauncherApp> = compareBy<LauncherApp> { section(it) == "#" }
    .thenBy(SectionOrder) { section(it) }.thenBy { it.sortKey }.thenBy { it.label }.thenBy { it.key }

/** The same alphabetical policy for named entries that are not LauncherApps. */
internal val LauncherLabelOrder: Comparator<String> = compareBy<String> { sectionForLabel(it) == "#" }
    .thenBy(SectionOrder) { sectionForLabel(it) }.thenBy { appSortKey(it) }.thenBy { it }

/** Within-section order for lists already grouped by section, including romanized duplicates. */
internal val LauncherSortKeyOrder: Comparator<LauncherApp> = compareBy<LauncherApp> { it.sortKey }
    .thenBy { it.label }.thenBy { it.key }
