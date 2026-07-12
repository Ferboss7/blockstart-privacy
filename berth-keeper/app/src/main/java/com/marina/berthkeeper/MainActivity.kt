package com.marina.berthkeeper

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.wear.ambient.AmbientLifecycleObserver
import androidx.wear.compose.material.MaterialTheme

/**
 * UI-facing snapshot of the watch's ambient (Always-On Display) state.
 *
 * [updateTick] increments on every ambient update tick and drives the burn-in offset.
 */
data class AmbientUiState(
    val isAmbient: Boolean = false,
    val burnInProtectionRequired: Boolean = false,
    val lowBitAmbient: Boolean = false,
    val updateTick: Int = 0,
)

class MainActivity : ComponentActivity() {

    private val ambientState = mutableStateOf(AmbientUiState())

    private val ambientCallback = object : AmbientLifecycleObserver.AmbientLifecycleCallback {
        override fun onEnterAmbient(ambientDetails: AmbientLifecycleObserver.AmbientDetails) {
            ambientState.value = ambientState.value.copy(
                isAmbient = true,
                burnInProtectionRequired = ambientDetails.burnInProtectionRequired,
                lowBitAmbient = ambientDetails.deviceHasLowBitAmbient,
            )
        }

        override fun onUpdateAmbient() {
            // Fires roughly once a minute while in ambient; nudge the burn-in offset.
            ambientState.value = ambientState.value.copy(
                updateTick = ambientState.value.updateTick + 1,
            )
        }

        override fun onExitAmbient() {
            ambientState.value = ambientState.value.copy(isAmbient = false)
        }
    }

    private val ambientObserver = AmbientLifecycleObserver(this, ambientCallback)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the screen on while the app is interactive (before it drops into ambient).
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        lifecycle.addObserver(ambientObserver)

        val repository = BerthRepository(applicationContext)

        setContent {
            BerthApp(
                repository = repository,
                ambient = ambientState.value,
            )
        }
    }
}

private enum class Screen { KEYPAD, DISPLAY }

@Composable
fun BerthApp(repository: BerthRepository, ambient: AmbientUiState) {
    // Seed state from persisted storage so a stored code opens straight on the display screen.
    var code by rememberSaveable { mutableStateOf(repository.load()) }
    var screen by rememberSaveable {
        mutableStateOf(if (code.isBlank()) Screen.KEYPAD else Screen.DISPLAY)
    }

    MaterialTheme {
        when {
            ambient.isAmbient ->
                AmbientBerth(code = code, ambient = ambient)

            screen == Screen.KEYPAD ->
                KeypadScreen(
                    onConfirm = { entered ->
                        repository.save(entered)
                        code = entered
                        screen = Screen.DISPLAY
                    },
                )

            else ->
                DisplayScreen(
                    code = code,
                    onClear = {
                        repository.clear()
                        code = ""
                        screen = Screen.KEYPAD
                    },
                )
        }
    }
}
