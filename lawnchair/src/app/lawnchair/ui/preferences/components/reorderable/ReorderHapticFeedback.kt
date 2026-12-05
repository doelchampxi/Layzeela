package app.lawnchair.ui.preferences.components.reorderable

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

enum class ReorderHapticFeedbackType {
    START,
    MOVE,
    END,
    CANCEL,
}

interface ReorderHapticFeedback {
    fun performHapticFeedback(type: ReorderHapticFeedbackType) {}
}

@Composable
fun rememberReorderHapticFeedback(): ReorderHapticFeedback {
    // Layzee: drag haptics are disabled. Dragging lists (Arrange apps and
    // the other reorderable lists) must not vibrate; the item lifting and
    // changing colour while it is held is the drag signal instead.
    return remember { object : ReorderHapticFeedback {} }
}

@Composable
internal fun ObserveReorderHapticFeedback(interactionSource: MutableInteractionSource) {
    val haptic = rememberReorderHapticFeedback()
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is DragInteraction.Start ->
                    haptic.performHapticFeedback(ReorderHapticFeedbackType.START)

                is DragInteraction.Stop ->
                    haptic.performHapticFeedback(ReorderHapticFeedbackType.END)

                is DragInteraction.Cancel ->
                    haptic.performHapticFeedback(ReorderHapticFeedbackType.CANCEL)
            }
        }
    }
}
