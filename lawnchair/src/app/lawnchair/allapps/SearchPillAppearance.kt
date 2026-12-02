package app.lawnchair.allapps

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import app.lawnchair.ui.preferences.components.controls.ListPreferenceEntry
import com.android.launcher3.R

/**
 * Layzee: appearance of the app drawer search bar. [AUTO] follows the resolved
 * drawer background (like the drawer labels), [LIGHT] and [DARK] force the
 * light or dark color set regardless of theme and background.
 */
enum class SearchPillAppearance(
    @StringRes val labelResourceId: Int,
) {
    AUTO(
        labelResourceId = R.string.search_bar_appearance_auto,
    ),
    LIGHT(
        labelResourceId = R.string.search_bar_appearance_light,
    ),
    DARK(
        labelResourceId = R.string.search_bar_appearance_dark,
    ),
    ;

    override fun toString(): String = when (this) {
        AUTO -> "auto"
        LIGHT -> "light"
        DARK -> "dark"
    }

    companion object {
        fun values() = listOf(
            AUTO,
            LIGHT,
            DARK,
        )

        fun fromString(string: String?): SearchPillAppearance = values().firstOrNull { it.toString() == string } ?: AUTO

        fun entries(): List<ListPreferenceEntry<SearchPillAppearance>> = values().map {
            ListPreferenceEntry(value = it) { stringResource(id = it.labelResourceId) }
        }
    }
}
