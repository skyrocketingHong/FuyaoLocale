package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import ing.fuyaoskyrocket.applocale.ui.designsystem.lollipop.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.eclair.*
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppControlFamily
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import ing.fuyaoskyrocket.applocale.R
import ing.fuyaoskyrocket.applocale.ui.designsystem.AppUiTheme
import top.yukonga.miuix.kmp.basic.SearchBarDefaults as MiuixSearchBarDefaults
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.SearchBoxClear
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Keep measuring the native action while the query is empty, without placing it. */
internal fun Modifier.searchClearSlot(hasQuery: Boolean): Modifier =
    if (hasQuery) this else layout { measurable, constraints ->
        val action = measurable.measure(constraints)
        layout(action.width, action.height) {}
    }.clearAndSetSemantics { hideFromAccessibility() }

/**
 * Theme-aware compact search field. The Miuix style renders the native miuix
 * search bar, Material You keeps the Material 3 always-collapsed search bar,
 * and Holo renders the SearchView-style underline field from the imported
 * search textfield 9-patches. All stay permanently collapsed: filtering is
 * live, so the expanded suggestion surface is never used.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    ing.fuyaoskyrocket.ui.component.FuyaoSearchField(query, onQueryChange, placeholder, modifier)
}

@Composable
internal fun MaterialSearchClearAction(query: String, onQueryChange: (String) -> Unit) {
    val hasQuery = query.isNotEmpty()
    androidx.compose.material3.IconButton(
        onClick = { onQueryChange("") },
        modifier = Modifier.searchClearSlot(hasQuery),
        enabled = hasQuery,
    ) {
        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_search))
    }
}

@Composable
internal fun MiuixSearchClearAction(query: String, onQueryChange: (String) -> Unit) {
    val hasQuery = query.isNotEmpty()
    Box(
        Modifier.searchClearSlot(hasQuery).padding(
            start = MiuixSearchBarDefaults.TrailingIconStartPadding,
            end = MiuixSearchBarDefaults.TrailingIconEndPadding,
        ),
    ) {
        top.yukonga.miuix.kmp.basic.Icon(
            imageVector = MiuixIcons.Symbol.SearchBoxClear.toImageVector(),
            contentDescription = stringResource(R.string.clear_search),
            tint = MiuixTheme.colorScheme.onSurfaceContainerHighest,
            modifier = Modifier.clip(CircleShape).clickable(enabled = hasQuery, role = Role.Button) { onQueryChange("") },
        )
    }
}

/**
 * Theme-aware pull-to-refresh container: the miuix implementation for the
 * Miuix style, the Material 3 box for Material You. Holo shows NO pull-to-
 * refresh affordance (round-9 C16) — refresh lives in the Action Bar there,
 * so the container passes the content straight through.
 */
@Composable
fun AppPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    ing.fuyaoskyrocket.ui.component.FuyaoRefresh(isRefreshing, onRefresh, modifier, content)
}

@Composable
internal fun supportsPullToRefresh(): Boolean = when (AppUiTheme.policy.controls) {
    AppControlFamily.Material2, AppControlFamily.Material3, AppControlFamily.Miuix -> true
    AppControlFamily.Eclair, AppControlFamily.Holo, AppControlFamily.Lollipop -> false
}
