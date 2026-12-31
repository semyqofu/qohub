package com.semyqofu.qohub.ui

import com.semyqofu.qohub.ui.i18n.AppStrings
import com.semyqofu.qohub.ui.i18n.ResolvedLanguage
import com.semyqofu.qohub.ui.i18n.RussianStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object FormatUtils {

    private fun localeFor(strings: AppStrings): Locale =
        if (strings.lang == ResolvedLanguage.RU) Locale.forLanguageTag("ru") else Locale.ENGLISH

    fun formatBytes(bytes: Long, strings: AppStrings = RussianStrings): String {
        if (bytes <= 0L) return "—"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        val loc = localeFor(strings)
        return when {
            gb >= 1.0 -> String.format(loc, "%.1f\u00A0${strings.unitGb}", gb)
            mb >= 1.0 -> String.format(loc, "%.1f\u00A0${strings.unitMb}", mb)
            else -> String.format(loc, "%.0f\u00A0${strings.unitKb}", kb.coerceAtLeast(1.0))
        }
    }

    fun formatCount(count: Int, strings: AppStrings = RussianStrings): String {
        val loc = localeFor(strings)
        return when {
            count >= 1_000_000 -> String.format(loc, "%.1fM", count / 1_000_000.0)
            count >= 1_000 -> String.format(loc, "%.1fK", count / 1_000.0)
            else -> count.toString()
        }
    }

    fun formatIsoDate(iso: String?, strings: AppStrings = RussianStrings): String {
        if (iso.isNullOrBlank()) return "—"
        val parsed = parseIso(iso) ?: return iso.take(10)
        val now = System.currentTimeMillis()
        val diffMs = now - parsed.time
        val diffHours = diffMs / (1000L * 60 * 60)
        val diffDays = diffHours / 24L
        return when {
            diffMs < 0 -> formatShortDate(parsed, strings)
            diffHours < 1L -> strings.justNow
            diffHours < 24L -> strings.hoursAgo(diffHours)
            diffDays == 1L -> strings.yesterday
            diffDays < 7L -> strings.daysAgo(diffDays)
            else -> formatShortDate(parsed, strings)
        }
    }

    private fun parseIso(iso: String): Date? {
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in patterns) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                return fmt.parse(iso)
            }
        }
        return null
    }

    private fun formatShortDate(date: Date, strings: AppStrings): String {
        val fmt = SimpleDateFormat("d MMM yyyy", localeFor(strings))
        return fmt.format(date)
    }

    fun formatRelativeTimestamp(millis: Long, strings: AppStrings = RussianStrings): String {
        if (millis <= 0L) return strings.notSyncedYet
        val diffMs = abs(System.currentTimeMillis() - millis)
        val mins = diffMs / 60_000L
        val hours = mins / 60L
        return when {
            mins < 1L -> strings.justNow
            mins < 60L -> strings.minsAgo(mins)
            hours < 24L -> strings.hoursAgo(hours)
            else -> formatShortDate(Date(millis), strings)
        }
    }

    fun cleanMarkdownLine(raw: String): String {
        return raw
            .replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1")
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .replace(Regex("""^#+\s*"""), "")
            .trim()
    }
}

sealed interface ReleaseNoteBlock {
    data class Heading(val text: String) : ReleaseNoteBlock
    data class Bullet(val text: String) : ReleaseNoteBlock
    data class Paragraph(val text: String) : ReleaseNoteBlock
}

fun parseReleaseNotes(markdown: String?): List<ReleaseNoteBlock> {
    if (markdown.isNullOrBlank()) return emptyList()
    val result = mutableListOf<ReleaseNoteBlock>()
    val lines = markdown.replace("\r\n", "\n").lines()
    var inCodeFence = false
    for (rawLine in lines) {
        val line = rawLine.trim()
        if (line.startsWith("```")) {
            inCodeFence = !inCodeFence
            continue
        }
        if (inCodeFence) {
            if (line.isNotBlank()) result += ReleaseNoteBlock.Paragraph(line)
            continue
        }
        if (line.isBlank() || line == "---" || line == "***") continue
        // Skip pure HTML tags (centered headers, img tags, badges) and standalone markdown image badges
        if (line.startsWith("<") && line.endsWith(">")) continue
        if (line.startsWith("![") || line.startsWith("[![")) continue
        when {
            line.startsWith("#") -> {
                val text = FormatUtils.cleanMarkdownLine(line)
                if (text.isNotBlank()) result += ReleaseNoteBlock.Heading(text)
            }
            line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ") -> {
                val text = FormatUtils.cleanMarkdownLine(line.drop(2))
                if (text.isNotBlank()) result += ReleaseNoteBlock.Bullet(text)
            }
            line.matches(Regex("""^\d+\.\s+.+""")) -> {
                val text = FormatUtils.cleanMarkdownLine(line.replaceFirst(Regex("""^\d+\.\s+"""), ""))
                if (text.isNotBlank()) result += ReleaseNoteBlock.Bullet(text)
            }
            else -> {
                val text = FormatUtils.cleanMarkdownLine(line)
                if (text.isNotBlank()) result += ReleaseNoteBlock.Paragraph(text)
            }
        }
    }
    return result
}
