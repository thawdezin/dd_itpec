/*
 * Unauthorized automated security analysis is prohibited; see AI_USAGE_POLICY.md and SECURITY.md.
 *
 * Interactive leading-edge swipe-back for platforms without a system back affordance
 * (docs/UI_CONTRACT.md §4: "follows the finger and cancels correctly").
 *
 * Why a dedicated 24dp strip instead of inspecting the touch-down x inside the content: a strip is
 * a child composable, so Compose's own hit-testing decides whether the gesture belongs to us. The
 * content keeps its vertical scroll and horizontal pager untouched, and the gesture cannot be
 * claimed halfway through a scroll.
 *
 * Behaviour:
 *   - drag right from the left edge  -> the screen follows the finger, capped at full width,
 *   - release past 30% of the width  -> slide out, then pop,
 *   - release before that, or cancel -> spring back to 0, nothing pops.
 */
package com.thawdezin.itpec.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private val EdgeWidth = 24.dp
private const val COMMIT_FRACTION = 0.3f

@Composable
fun EdgeSwipeBack(
    enabled: Boolean,
    onBack: () -> Unit,
    content: @Composable () -> Unit,
) {
    if (!enabled) {
        content()
        return
    }

    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offset.value.roundToInt(), 0) },
        ) {
            content()
        }

        // Transparent, but hit-testable. It sits above the content only inside the 24dp strip,
        // which is the same zone iOS reserves for its own back gesture.
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(EdgeWidth)
                .background(Color.Transparent)
                .pointerInput(widthPx) {
                    if (widthPx <= 0f) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offset.value > widthPx * COMMIT_FRACTION) {
                                scope.launch {
                                    offset.animateTo(widthPx, tween(durationMillis = 140))
                                    onBack()
                                }
                            } else {
                                scope.launch { offset.animateTo(0f, tween(durationMillis = 140)) }
                            }
                        },
                        onDragCancel = {
                            scope.launch { offset.animateTo(0f, tween(durationMillis = 140)) }
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        val next = (offset.value + dragAmount).coerceIn(0f, widthPx)
                        scope.launch { offset.snapTo(next) }
                    }
                },
        )
    }
}
