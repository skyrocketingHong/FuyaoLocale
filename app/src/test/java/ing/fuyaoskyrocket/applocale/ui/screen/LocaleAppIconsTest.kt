package ing.fuyaoskyrocket.applocale.ui.screen

import ing.fuyaoskyrocket.ui.AppIconOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocaleAppIconsTest {

    @Test
    fun launcherAliasesAreUniqueAndFullyQualified() {
        val aliases = LocaleLauncherAliases.all
        assertEquals(5, aliases.size)
        assertEquals(aliases.size, aliases.distinct().size)
        assertTrue(aliases.all { it.startsWith("ing.fuyaoskyrocket.applocale.Launcher") })
    }

    @Test
    fun appIconOptionsValidateWithFuyaoUi() {
        val options = listOf(
            AppIconOption("ceramic", LocaleLauncherAliases.Default, "Ceramic Tiles", 1, isDefault = true),
            AppIconOption("azure", LocaleLauncherAliases.Azure, "Azure Enamel", 2),
            AppIconOption("obsidian", LocaleLauncherAliases.Obsidian, "Obsidian Tiles", 3),
            AppIconOption("monet", LocaleLauncherAliases.Monet, "Dynamic Monet", 4),
            AppIconOption("classic", LocaleLauncherAliases.Classic, "Classic", 5),
        )
        assertEquals(LocaleLauncherAliases.all, options.map { it.aliasName })
        assertEquals(1, options.count { it.isDefault })
        assertEquals(LocaleLauncherAliases.all.size, options.map { it.id }.distinct().size)
    }
}
