package com.zero.amaraty.ui.screens

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zero.amaraty.R
import com.zero.amaraty.SettingsFailure
import com.zero.amaraty.data.settings.AppSettings
import com.zero.amaraty.data.settings.ThemeMode
import com.zero.amaraty.ui.components.AmaratyScaffold
import com.zero.amaraty.ui.components.ChoiceGroup
import com.zero.amaraty.ui.components.SwitchRow
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    settings: AppSettings,
    failure: SettingsFailure?,
    onClearFailure: () -> Unit,
    onArabicDigitsChanged: (Boolean) -> Unit,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onAppLockChanged: (Boolean) -> Unit,
    onSecureScreensChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val saveFailedMessage = stringResource(R.string.settings_save_failed)
    val lockSetupMessage = stringResource(R.string.lock_setup_required)

    LaunchedEffect(failure) {
        if (failure == SettingsFailure.SAVE_FAILED) {
            snackbarHostState.showSnackbar(saveFailedMessage)
            onClearFailure()
        }
    }

    AmaratyScaffold(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ChoiceGroup(
                title = stringResource(R.string.theme_title),
                description = stringResource(R.string.theme_description),
                options = ThemeMode.entries,
                selected = settings.themeMode,
                labelFor = ::themeLabel,
                onSelected = onThemeModeChanged,
            )
            SwitchRow(
                title = stringResource(R.string.arabic_digits_title),
                description = stringResource(R.string.arabic_digits_description),
                checked = settings.useArabicDigits,
                onCheckedChange = onArabicDigitsChanged,
            )
            SwitchRow(
                title = stringResource(R.string.secure_screens_title),
                description = stringResource(R.string.secure_screens_description),
                checked = settings.secureScreens,
                onCheckedChange = onSecureScreensChanged,
            )
            SwitchRow(
                title = stringResource(R.string.app_lock_title),
                description = stringResource(R.string.app_lock_description),
                checked = settings.appLockEnabled,
                onCheckedChange = { enabled ->
                    // Checked at click time: the user may have enrolled a fingerprint or PIN since the screen opened.
                    if (!enabled || canAuthenticate(context)) {
                        onAppLockChanged(enabled)
                    } else {
                        scope.launch { snackbarHostState.showSnackbar(lockSetupMessage) }
                    }
                },
            )
            Text(
                text = stringResource(R.string.settings_local_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun themeLabel(mode: ThemeMode): Int = when (mode) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

private fun canAuthenticate(context: android.content.Context): Boolean {
    val authenticators = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    } else {
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    }
    return BiometricManager.from(context).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS
}
