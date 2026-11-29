package app.lawnchair.allapps

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import app.lawnchair.ui.preferences.components.controls.ListPreferenceEntry
import com.android.launcher3.R

enum class DrawerTabPosition(
    @StringRes val labelResourceId: Int,
) {
    TOP(
        labelResourceId = R.string.tab_position_top,
    ),
    BOTTOM(
        labelResourceId = R.string.tab_position_bottom,
    ),
    ;

    override fun toString(): String = when (this) {
        TOP -> "top"
        BOTTOM -> "bottom"
    }

    companion object {
        fun values() = listOf(
            TOP,
            BOTTOM,
        )

        fun fromString(string: String?): DrawerTabPosition = values().firstOrNull { it.toString() == string } ?: BOTTOM

        fun entries(): List<ListPreferenceEntry<DrawerTabPosition>> = values().map {
            ListPreferenceEntry(value = it) { stringResource(id = it.labelResourceId) }
        }
    }
}
