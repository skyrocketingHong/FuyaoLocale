package ing.fuyaoskyrocket.applocale.ui.configurations

import ing.fuyaoskyrocket.applocale.model.ConfigurationAppProjection
import ing.fuyaoskyrocket.applocale.model.ConfigurationAppSection
import ing.fuyaoskyrocket.applocale.model.SavedLocaleConfiguration
import ing.fuyaoskyrocket.applocale.model.SavedLocaleEntry

internal data class ConfigurationDraft(
    val source: SavedLocaleConfiguration,
    val entries: List<SavedLocaleEntry> = source.entries,
) {
    val isDirty: Boolean
        get() = entries.associateBy { it.packageName } != source.entries.associateBy { it.packageName }

    val configuration: SavedLocaleConfiguration
        get() = source.copy(entries = entries)

    fun edit(packageName: String, label: String, localeTag: String?): ConfigurationDraft {
        val entry = SavedLocaleEntry(packageName, label, localeTag)
        return copy(entries = if (entries.any { it.packageName == packageName }) {
            entries.map { if (it.packageName == packageName) entry else it }
        } else {
            entries + entry
        })
    }

    fun remove(packageName: String): ConfigurationDraft =
        copy(entries = entries.filterNot { it.packageName == packageName })

    fun project(rows: List<ConfigurationAppProjection>): List<ConfigurationAppProjection> {
        val targets = entries.associateBy { it.packageName }
        return rows.mapNotNull { row ->
            val entry = targets[row.packageName]
            if (entry == null && !row.isInstalled) return@mapNotNull null
            row.copy(
                isManaged = entry != null,
                savedLocaleTag = entry?.localeTag,
                section = when {
                    entry != null -> ConfigurationAppSection.Managed
                    row.currentLocaleTag != null -> ConfigurationAppSection.ExternalModified
                    else -> ConfigurationAppSection.OtherApps
                },
            )
        }.sortedWith(compareBy<ConfigurationAppProjection> { it.section.ordinal }
            .thenBy { it.label.lowercase(java.util.Locale.ROOT) }.thenBy { it.packageName })
    }
}
