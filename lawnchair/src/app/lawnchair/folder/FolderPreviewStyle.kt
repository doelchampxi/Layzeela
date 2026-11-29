package app.lawnchair.folder

import androidx.annotation.StringRes
import androidx.compose.ui.res.stringResource
import app.lawnchair.ui.preferences.components.controls.ListPreferenceEntry
import com.android.launcher3.R

enum class FolderPreviewStyle(
    @StringRes val labelResourceId: Int,
) {
    GRID_3X3(
        labelResourceId = R.string.folder_preview_grid,
    ),
    CLASSIC(
        labelResourceId = R.string.folder_preview_classic,
    ),
    ;

    override fun toString(): String = when (this) {
        GRID_3X3 -> "grid_3x3"
        CLASSIC -> "classic"
    }

    companion object {
        fun values() = listOf(
            GRID_3X3,
            CLASSIC,
        )

        fun fromString(string: String?): FolderPreviewStyle = values().firstOrNull { it.toString() == string } ?: GRID_3X3

        fun entries(): List<ListPreferenceEntry<FolderPreviewStyle>> = values().map {
            ListPreferenceEntry(value = it) { stringResource(id = it.labelResourceId) }
        }
    }
}
