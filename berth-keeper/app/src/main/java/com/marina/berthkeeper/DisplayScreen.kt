package com.marina.berthkeeper

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text

private val AMBIENT_GRAY = Color(0xFF9AA0A6)

/**
 * Interactive display: the berth code as large as possible, white on black.
 * CLEAR button below, plus long-press anywhere as an alternative. Either action wipes the code
 * and returns to the keypad — no confirmation.
 */
@Composable
fun DisplayScreen(code: String, onClear: () -> Unit) {
    val view = LocalView.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onClear()
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = code,
            color = Color.White,
            fontSize = fontSizeFor(code),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .clip(CircleShape)
                .background(Color(0xFF2A2A2A))
                .clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onClear()
                }
                .padding(horizontal = 24.dp, vertical = 8.dp),
        ) {
            Text(
                text = stringResource(R.string.clear),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * Ambient (Always-On Display) rendering: code centered, dimmed gray on black, no buttons.
 * A small position offset that shifts on each ambient tick provides burn-in protection.
 */
@Composable
fun AmbientBerth(code: String, ambient: AmbientUiState) {
    val step = ambient.updateTick % 4
    val dx = when (step) { 0 -> -4; 1 -> 4; 2 -> 4; else -> -4 }.dp
    val dy = when (step) { 0 -> -4; 1 -> -4; 2 -> 4; else -> 4 }.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        if (code.isNotBlank()) {
            Text(
                text = code,
                color = AMBIENT_GRAY,
                fontSize = fontSizeFor(code),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .offset(x = dx, y = dy)
                    .padding(horizontal = 8.dp),
            )
        }
    }
}

/** As-large-as-possible font that still fits a single line on a round watch. */
internal fun fontSizeFor(code: String): TextUnit = when (code.length) {
    0, 1, 2 -> 92.sp
    3 -> 76.sp
    4 -> 58.sp
    else -> 48.sp
}
