package app.lawnchair.ui.preferences.about

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import app.lawnchair.preferences.PreferenceManager
import com.android.launcher3.BuildConfig
import com.android.launcher3.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class AboutViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val prefs: PreferenceManager = PreferenceManager.getInstance(application)

    val uiState: StateFlow<AboutUiState>
        field = MutableStateFlow(AboutUiState())

    init {
        uiState.update {
            it.copy(
                versionName = if (prefs.hideVersionInfo.get()) {
                    prefs.pseudonymVersion.get() + " (pseudonym)"
                } else {
                    BuildConfig.VERSION_NAME
                },
                commitHash = BuildConfig.COMMIT_HASH,
                coreTeam = team,
                supportAndPr = supportAndPr,
                topLinks = topLinks,
                bottomLinks = bottomLinks,
            )
        }
    }

    companion object {
        // Layzee is a personal fork: no upstream team or community lists.
        // Upstream is credited on the About screen itself ("Based on
        // Lawnchair (GPL-3.0)") and in the LICENSE/NOTICE files.
        private val team = emptyList<TeamMember>()

        private val topLinks = listOf(
            Link(
                iconResId = R.drawable.ic_github,
                labelResId = R.string.github,
                url = "https://github.com/doelchampxi/Layzeela",
            ),
        )

        private val bottomLinks = emptyList<Link>()

        private val supportAndPr = emptyList<TeamMember>()
    }
}
