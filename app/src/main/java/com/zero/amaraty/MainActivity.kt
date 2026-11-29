package com.zero.amaraty

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zero.amaraty.data.settings.ThemeMode
import com.zero.amaraty.ui.AmaratyApp
import com.zero.amaraty.ui.LockScreen
import com.zero.amaraty.ui.theme.AmaratyTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private val viewModel: SettingsViewModel by viewModels()

    private var promptActive = false
    private lateinit var biometricPrompt: BiometricPrompt

    private val lockMessageState = mutableStateOf<String?>(null)
    private val canDisableLockState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Created once per Activity instance so an in-flight prompt re-attaches after rotation.
        biometricPrompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    promptActive = false
                    lockMessageState.value = null
                    canDisableLockState.value = false
                    viewModel.markUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    promptActive = false
                    lockMessageState.value = errString.toString()
                }

                override fun onAuthenticationFailed() {
                    lockMessageState.value = getString(R.string.lock_failed)
                }
            },
        )

        setContent {
            val ui by viewModel.state.collectAsStateWithLifecycle()
            val unlocked by viewModel.unlocked.collectAsStateWithLifecycle()
            val settings = ui.settings
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val needsUnlock = ui.loaded &&
                ui.failure != SettingsFailure.LOAD_FAILED &&
                settings.appLockEnabled &&
                !unlocked

            // Keep system bar icon colours readable against the in-app theme.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                )
                onDispose {}
            }

            DisposableEffect(settings.secureScreens) {
                if (settings.secureScreens) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
                onDispose {}
            }

            LaunchedEffect(needsUnlock) {
                if (needsUnlock) authenticateUser()
            }

            AmaratyTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when {
                        !ui.loaded -> LockScreen(
                            message = getString(R.string.loading_settings),
                            primaryAction = null,
                            secondaryAction = null,
                        )
                        ui.failure == SettingsFailure.LOAD_FAILED -> LockScreen(
                            message = getString(R.string.settings_load_failed),
                            primaryAction = getString(R.string.retry) to viewModel::retryLoading,
                            secondaryAction = null,
                        )
                        needsUnlock -> LockScreen(
                            message = lockMessageState.value ?: getString(R.string.lock_prompt),
                            primaryAction = getString(R.string.unlock_button) to ::authenticateUser,
                            secondaryAction = if (canDisableLockState.value) {
                                getString(R.string.lock_disable_button) to {
                                    canDisableLockState.value = false
                                    lockMessageState.value = null
                                    viewModel.setAppLock(false)
                                }
                            } else {
                                null
                            },
                        )
                        else -> AmaratyApp(viewModel)
                    }
                }
            }
        }
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            promptActive = false
            viewModel.onAppBackgrounded()
        }
        super.onStop()
    }

    private fun allowedAuthenticators(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
    } else {
        BiometricManager.Authenticators.BIOMETRIC_STRONG
    }

    private fun authenticateUser() {
        if (promptActive || isFinishing || !viewModel.state.value.settings.appLockEnabled) return

        val authenticators = allowedAuthenticators()
        when (BiometricManager.from(this).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> Unit
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_UNSUPPORTED,
            -> {
                // The credential was removed after the lock was enabled. Never trap the user:
                // offer an explicit way to turn the lock off.
                lockMessageState.value = getString(R.string.lock_unavailable)
                canDisableLockState.value = true
                return
            }
            else -> {
                lockMessageState.value = getString(R.string.lock_temporarily_unavailable)
                canDisableLockState.value = false
                return
            }
        }

        promptActive = true
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setSubtitle(
                getString(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        R.string.lock_subtitle
                    } else {
                        R.string.lock_subtitle_biometric
                    },
                ),
            )
            .setAllowedAuthenticators(authenticators)
            .apply {
                // Required by BiometricPrompt whenever DEVICE_CREDENTIAL is not an allowed authenticator.
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                    setNegativeButtonText(getString(R.string.cancel))
                }
            }
            .build()
        biometricPrompt.authenticate(promptInfo)
    }
}
