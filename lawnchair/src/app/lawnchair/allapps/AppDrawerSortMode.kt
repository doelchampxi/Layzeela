package app.lawnchair.allapps

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import app.lawnchair.ui.preferences.components.controls.ListPreferenceEntry
import com.android.launcher3.R

enum class AppDrawerSortMode(
    @StringRes val labelResourceId: Int,
) {
    ALPHABETICAL(
        labelResourceId = R.string.app_drawer_sort_alphabetical,
    ),
    CUSTOM(
        labelResourceId = R.string.app_drawer_sort_custom,
    ),
    ;

    override fun toString(): String = when (this) {
        ALPHABETICAL -> "alphabetical"
        CUSTOM -> "custom"
    }

    companion object {
        fun values() = listOf(
            ALPHABETICAL,
            CUSTOM,
        )

        fun fromString(string: String?): AppDrawerSortMode = values().firstOrNull { it.toString() == string } ?: ALPHABETICAL

        fun entries(): List<ListPreferenceEntry<AppDrawerSortMode>> = values().map {
            ListPreferenceEntry(value = it) { stringResource(id = it.labelResourceId) }
        }
    }
}
