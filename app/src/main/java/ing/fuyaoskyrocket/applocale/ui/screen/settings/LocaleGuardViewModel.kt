package ing.fuyaoskyrocket.applocale.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ing.fuyaoskyrocket.applocale.service.LocaleGuardController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocaleGuardViewModel @Inject constructor(
    private val controller: LocaleGuardController,
) : ViewModel() {
    val preferences = controller.preferences
    val status = controller.status
    private val changing = MutableStateFlow(false)
    val isChanging = changing.asStateFlow()

    fun connectRoot() = controller.requestRootConnection()

    fun setEnabled(enabled: Boolean) {
        if (changing.value) return
        changing.value = true
        viewModelScope.launch {
            try {
                controller.setEnabled(enabled)
            } finally {
                changing.value = false
            }
        }
    }
}
