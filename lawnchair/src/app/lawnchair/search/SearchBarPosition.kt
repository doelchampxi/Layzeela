package app.lawnchair.search

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import app.lawnchair.ui.preferences.components.controls.ListPreferenceEntry
import com.android.launcher3.R

enum class SearchBarPosition(
    @StringRes val labelResourceId: Int,
) {
    TOP(
        labelResourceId = R.string.search_bar_position_top,
    ),
    DOCK(
        labelResourceId = R.string.search_bar_position_dock,
    ),
    ;

    override fun toString(): String = when (this) {
        TOP -> "top"
        DOCK -> "dock"
    }

    companion object {
        fun values() = listOf(
            TOP,
            DOCK,
        )

        fun fromString(string: String?): SearchBarPosition = values().firstOrNull { it.toString() == string } ?: TOP

        fun entries(): List<ListPreferenceEntry<SearchBarPosition>> = values().map {
            ListPreferenceEntry(value = it) { stringResource(id = it.labelResourceId) }
        }
    }
}
