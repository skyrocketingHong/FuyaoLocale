package ing.fuyaoskyrocket.applocale.ui.configurations

import ing.fuyaoskyrocket.applocale.model.ConfigurationAppProjection
import ing.fuyaoskyrocket.applocale.model.ConfigurationAppSection
import ing.fuyaoskyrocket.applocale.model.SavedLocaleConfiguration
import ing.fuyaoskyrocket.applocale.model.SavedLocaleEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigurationDraftTest {
    private val source = SavedLocaleConfiguration("source", 10L, listOf(
        SavedLocaleEntry("sample.app", "Sample", "ja"),
    ))
    private val row = ConfigurationAppProjection(
        packageName = "sample.app", label = "Sample", section = ConfigurationAppSection.Managed,
        isInstalled = true, isCurrentKnown = true, currentLocaleTag = "en",
        isManaged = true, savedLocaleTag = "ja",
    )

    @Test
    fun editingPreservesSourceAndCurrentDeviceLocale() {
        val draft = ConfigurationDraft(source).edit("sample.app", "Sample", "zh-CN")
        val projected = draft.project(listOf(row)).single()
        assertEquals("ja", source.entries.single().localeTag)
        assertEquals("en", projected.currentLocaleTag)
        assertEquals("zh-CN", projected.savedLocaleTag)
        assertTrue(draft.isDirty)
    }

    @Test
    fun restoringOriginalLanguageClearsDirtyFlag() {
        val draft = ConfigurationDraft(source).edit("sample.app", "Sample", "en")
            .edit("sample.app", "Sample", "ja")
        assertFalse(draft.isDirty)
    }

    @Test
    fun explicitSystemDefaultAndRemovalHaveDifferentMeaning() {
        val systemDefault = ConfigurationDraft(source).edit("sample.app", "Sample", null)
        val resetRow = systemDefault.project(listOf(row)).single()
        assertTrue(resetRow.isManaged)
        assertNull(resetRow.savedLocaleTag)
        assertEquals(1, systemDefault.entries.size)

        val removed = systemDefault.remove("sample.app")
        val unmanagedRow = removed.project(listOf(row)).single()
        assertTrue(removed.entries.isEmpty())
        assertFalse(unmanagedRow.isManaged)
        assertEquals(ConfigurationAppSection.ExternalModified, unmanagedRow.section)
        assertEquals("en", unmanagedRow.currentLocaleTag)
    }

    @Test
    fun removedInstalledApplicationCanBeAddedAgain() {
        val draft = ConfigurationDraft(source).remove("sample.app")
            .edit("sample.app", "Sample", "ja")
        assertFalse(draft.isDirty)
        assertTrue(draft.project(listOf(row)).single().isManaged)
    }

    @Test
    fun missingApplicationIsRemovedFromProjectionWithoutADeviceWrite() {
        val draft = ConfigurationDraft(source).remove("sample.app")
        assertTrue(draft.project(listOf(row.copy(isInstalled = false, isCurrentKnown = false))).isEmpty())
        assertEquals(1, source.appCount)
    }

    @Test
    fun separateSourcesKeepTheirOwnTargets() {
        val other = source.copy(id = "other", entries = listOf(SavedLocaleEntry("sample.app", "Sample", "de")))
        val firstDraft = ConfigurationDraft(source).edit("sample.app", "Sample", "zh-CN")
        val secondDraft = ConfigurationDraft(other)
        assertEquals("zh-CN", firstDraft.entries.single().localeTag)
        assertEquals("de", secondDraft.entries.single().localeTag)
        assertFalse(secondDraft.isDirty)
    }
}
