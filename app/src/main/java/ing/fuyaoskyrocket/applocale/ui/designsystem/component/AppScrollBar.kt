package ing.fuyaoskyrocket.applocale.ui.designsystem.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ing.fuyaoskyrocket.ui.component.FuyaoScrollBar

@Composable
fun AppVerticalScrollBar(
    listState: LazyListState,
    modifier: Modifier = Modifier,
) = FuyaoScrollBar(listState, modifier)
