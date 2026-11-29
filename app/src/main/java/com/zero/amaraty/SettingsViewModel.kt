package com.zero.amaraty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zero.amaraty.data.settings.AppSettings
import com.zero.amaraty.data.settings.SettingsRepository
import com.zero.amaraty.data.settings.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SettingsFailure {
    LOAD_FAILED,
    SAVE_FAILED,
}

data class AppUiState(
    val settings: AppSettings = AppSettings(),
    val loaded: Boolean = false,
    val failure: SettingsFailure? = null,
)

/**
 * Activity-scoped state: settings plus the app-lock session flag.
 *
 * The "unlocked" flag lives here (not in the Activity) so that rotation, theme or locale
 * changes, which recreate the Activity, do not ask the user to authenticate again.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(AppUiState())
    private val mutableUnlocked = MutableStateFlow(false)
    private var collectJob: Job? = null

    val state: StateFlow<AppUiState> = mutableState.asStateFlow()
    val unlocked: StateFlow<Boolean> = mutableUnlocked.asStateFlow()

    init {
        startCollecting()
    }

    fun retryLoading() {
        mutableState.update { it.copy(loaded = false, failure = null) }
        startCollecting()
    }

    fun setArabicDigits(enabled: Boolean) = update { repository.setArabicDigits(enabled) }

    fun setThemeMode(mode: ThemeMode) = update { repository.setThemeMode(mode) }

    fun setAppLock(enabled: Boolean) = update { repository.setAppLock(enabled) }

    fun setSecureScreens(enabled: Boolean) = update { repository.setSecureScreens(enabled) }

    fun clearFailure() {
        mutableState.update { if (it.failure == SettingsFailure.SAVE_FAILED) it.copy(failure = null) else it }
    }

    fun markUnlocked() {
        mutableUnlocked.value = true
    }

    /** Called when the app leaves the foreground (not for configuration changes). */
    fun onAppBackgrounded() {
        if (mutableState.value.settings.appLockEnabled) mutableUnlocked.value = false
    }

    private fun startCollecting() {
        collectJob?.cancel()
        collectJob = viewModelScope.launch {
            repository.settings
                .catch { exception ->
                    if (exception is CancellationException) throw exception
                    mutableState.update { it.copy(loaded = true, failure = SettingsFailure.LOAD_FAILED) }
                }
                .collect { current ->
                    mutableState.update {
                        it.copy(
                            settings = current,
                            loaded = true,
                            failure = if (it.failure == SettingsFailure.LOAD_FAILED) null else it.failure,
                        )
                    }
                    // With the lock off there is nothing to unlock; turning it on later keeps the
                    // current session unlocked until the app goes to the background.
                    if (!current.appLockEnabled) mutableUnlocked.value = true
                }
        }
    }

    private fun update(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                mutableState.update { it.copy(failure = SettingsFailure.SAVE_FAILED) }
            }
        }
    }
}
