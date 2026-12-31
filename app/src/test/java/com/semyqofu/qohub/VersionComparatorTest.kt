package com.semyqofu.qohub

import com.semyqofu.qohub.data.model.AppCategory
import com.semyqofu.qohub.data.model.GitHubRelease
import com.semyqofu.qohub.data.model.GitHubRepo
import com.semyqofu.qohub.data.model.LocalizedDocs
import com.semyqofu.qohub.data.model.StoreApp
import com.semyqofu.qohub.data.model.VersionComparator
import com.semyqofu.qohub.data.remote.KnownAppsCatalog
import com.semyqofu.qohub.ui.ReleaseNoteBlock
import com.semyqofu.qohub.ui.i18n.AppLanguage
import com.semyqofu.qohub.ui.i18n.EnglishStrings
import com.semyqofu.qohub.ui.i18n.ResolvedLanguage
import com.semyqofu.qohub.ui.i18n.RussianStrings
import com.semyqofu.qohub.ui.i18n.resolveLanguage
import com.semyqofu.qohub.ui.parseReleaseNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class VersionComparatorTest {

    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(VersionComparator.isNewer("v1.1.0", "1.0.0"))
        assertTrue(VersionComparator.isNewer("v2.2.2", "2.2.1"))
        assertTrue(VersionComparator.isNewer("0.3.0", "0.2.9"))
        assertTrue(VersionComparator.isNewer("1.0.1", "1.0"))
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("1.0.0", "1.1.0"))
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.1.0-debug"))
    }

    @Test
    fun parsesReleaseNotesMarkdown() {
        val md = """
            ## Что нового
            - Добавлен **новый** экран
            * Исправлен баг с `API`
            
            Подробности на [сайте](https://semyqofu.github.io/).
        """.trimIndent()

        val blocks = parseReleaseNotes(md)
        assertEquals(4, blocks.size)
        assertEquals(ReleaseNoteBlock.Heading("Что нового"), blocks[0])
        assertEquals(ReleaseNoteBlock.Bullet("Добавлен новый экран"), blocks[1])
        assertEquals(ReleaseNoteBlock.Bullet("Исправлен баг с API"), blocks[2])
        assertEquals(ReleaseNoteBlock.Paragraph("Подробности на сайте."), blocks[3])
    }

    @Test
    fun resolvesSystemAndExplicitLanguageWithEnglishFallback() {
        assertEquals(ResolvedLanguage.RU, resolveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("ru-RU")))
        assertEquals(ResolvedLanguage.RU, resolveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("ru")))
        assertEquals(ResolvedLanguage.EN, resolveLanguage(AppLanguage.SYSTEM, Locale.ENGLISH))
        assertEquals(ResolvedLanguage.EN, resolveLanguage(AppLanguage.SYSTEM, Locale.GERMAN))
        assertEquals(ResolvedLanguage.EN, resolveLanguage(AppLanguage.SYSTEM, Locale.JAPANESE))
        assertEquals(ResolvedLanguage.EN, resolveLanguage(AppLanguage.EN, Locale.forLanguageTag("ru-RU")))
        assertEquals(ResolvedLanguage.RU, resolveLanguage(AppLanguage.RU, Locale.ENGLISH))
        assertEquals(ResolvedLanguage.EN, resolveLanguage(null, Locale.FRENCH))
    }

    @Test
    fun resolvesLocalizedDocsForDescriptionWhatsNewAndReadme() {
        val docs = LocalizedDocs(
            descriptionEn = "English **app** description",
            descriptionRu = "Русское **описание** приложения",
            readmeEn = "# Hello",
            readmeRu = "# Привет",
            whatsNewEn = "- Added dark mode",
            whatsNewRu = "- Добавлена тёмная тема"
        )
        val app = StoreApp(
            repo = GitHubRepo(name = "secuex", fullName = "semyqofu/secuex", description = "fallback"),
            displayName = "Secuex",
            summary = "legacy",
            category = AppCategory.SOCIAL,
            releases = listOf(GitHubRelease(tagName = "v1.0.0", body = "Release body")),
            docs = docs
        )

        assertEquals("Русское описание приложения", KnownAppsCatalog.localizedSummary(app, RussianStrings))
        assertEquals("English app description", KnownAppsCatalog.localizedSummary(app, EnglishStrings))
        assertEquals("- Добавлена тёмная тема", KnownAppsCatalog.localizedWhatsNew(app, RussianStrings))
        assertEquals("- Added dark mode", KnownAppsCatalog.localizedWhatsNew(app, EnglishStrings))
        assertEquals("# Привет", app.docs?.readmeFor(ResolvedLanguage.RU))
        assertEquals("# Hello", app.docs?.readmeFor(ResolvedLanguage.EN))

        val withoutDocs = app.copy(docs = null)
        assertEquals("Release body", KnownAppsCatalog.localizedWhatsNew(withoutDocs, RussianStrings))
        assertEquals("Release body", KnownAppsCatalog.localizedWhatsNew(withoutDocs, EnglishStrings))
    }

    @Test
    fun skipsHtmlBadgesAndCodeFencesInMarkdown() {
        val md = """
            <p align="center">
            [![CI](https://example.com/badge.svg)](https://example.com)
            # Overview
            - First point
            ```bash
            ./gradlew build
            ```
        """.trimIndent()
        val blocks = parseReleaseNotes(md)
        assertEquals(
            listOf(
                ReleaseNoteBlock.Heading("Overview"),
                ReleaseNoteBlock.Bullet("First point"),
                ReleaseNoteBlock.Paragraph("./gradlew build")
            ),
            blocks
        )
    }
}
