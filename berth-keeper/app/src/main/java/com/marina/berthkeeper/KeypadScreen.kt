package com.marina.berthkeeper

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text

private const val MAX_LEN = 5

private val KEY_FILL = Color(0xFF1E1E1E)
private val BACKSPACE_FILL = Color(0xFF3A2323)
private val OK_FILL = Color(0xFF15420F)

/**
 * Custom keypad: digits 0–9, the letter "S", backspace and OK. Buttons auto-size to the screen
 * width so they stay large and glove-friendly without clipping on round watches.
 */
@Composable
fun KeypadScreen(onConfirm: (String) -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    val view = LocalView.current

    fun tap() = view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)

    fun onDigit(d: String) {
        if (code.length < MAX_LEN) {
            code += d
            tap()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                // Generous vertical padding keeps the first/last rows clear of round edges.
                .padding(horizontal = 12.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Live preview of the code being typed.
            Text(
                text = if (code.isEmpty()) "–" else code,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(2.dp))

            KeyRow {
                Key("1", ::onDigit, weightMod())
                Key("2", ::onDigit, weightMod())
                Key("3", ::onDigit, weightMod())
            }
            KeyRow {
                Key("4", ::onDigit, weightMod())
                Key("5", ::onDigit, weightMod())
                Key("6", ::onDigit, weightMod())
            }
            KeyRow {
                Key("7", ::onDigit, weightMod())
                Key("8", ::onDigit, weightMod())
                Key("9", ::onDigit, weightMod())
            }
            KeyRow {
                Key("S", ::onDigit, weightMod())
                Key("0", ::onDigit, weightMod())
                KeyButton(
                    label = "⌫", // ⌫ backspace
                    onClick = {
                        if (code.isNotEmpty()) {
                            code = code.dropLast(1)
                            tap()
                        }
                    },
                    background = BACKSPACE_FILL,
                    modifier = weightMod(),
                )
            }

            Spacer(Modifier.height(2.dp))

            KeyButton(
                label = stringResource(R.string.key_ok),
                onClick = {
                    if (code.isNotEmpty()) {
                        tap()
                        onConfirm(code)
                    }
                },
                background = OK_FILL,
                modifier = Modifier
                    .fillMaxWidth(0.74f)
                    .height(54.dp),
            )
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Square, equal-width key that emits its label to [onValue]. */
@Composable
private fun RowScope.Key(
    label: String,
    onValue: (String) -> Unit,
    modifier: Modifier,
) {
    KeyButton(label = label, onClick = { onValue(label) }, background = KEY_FILL, modifier = modifier)
}

@Composable
private fun KeyButton(
    label: String,
    onClick: () -> Unit,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Equal share of the row width, kept square so keys stay large and tappable. */
private fun RowScope.weightMod(): Modifier = with(this) {
    Modifier
        .weight(1f)
        .aspectRatio(1f)
}
