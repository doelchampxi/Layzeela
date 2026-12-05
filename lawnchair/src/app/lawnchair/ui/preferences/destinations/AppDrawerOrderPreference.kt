package app.lawnchair.ui.preferences.destinations

import android.os.Process
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.lawnchair.data.folder.model.FolderViewModel
import app.lawnchair.data.order.model.DrawerOrderViewModel
import app.lawnchair.preferences.getAdapter
import app.lawnchair.preferences.preferenceManager
import app.lawnchair.preferences2.preferenceManager2
import app.lawnchair.ui.preferences.components.AppItem
import app.lawnchair.ui.preferences.components.layout.LoadingScreen
import app.lawnchair.ui.preferences.components.layout.PreferenceLayout
import app.lawnchair.ui.preferences.components.reorderable.ReorderableDragHandle
import app.lawnchair.ui.preferences.components.reorderable.ReorderablePreferenceGroup
import app.lawnchair.util.App
import app.lawnchair.util.appsState
import com.android.launcher3.R
import com.android.launcher3.pm.UserCache
import java.util.Locale

@Composable
fun AppDrawerOrderPreference(
    modifier: Modifier = Modifier,
    orderViewModel: DrawerOrderViewModel = viewModel(),
    folderViewModel: FolderViewModel = viewModel(),
) {
    val context = LocalContext.current
    val prefs = preferenceManager()
    val prefs2 = preferenceManager2()

    val apps by appsState()
    val orders by orderViewModel.orders.collectAsStateWithLifecycle()
    val folders by folderViewModel.folders.collectAsStateWithLifecycle()
    val hiddenApps = prefs2.hiddenApps.getAdapter().state.value
    val folderAppsOn = prefs.folderApps.getAdapter().state.value

    val myUserId = remember { Process.myUserHandle().hashCode() }
    val workUserId = remember(context) {
        UserCache.INSTANCE.get(context).userProfiles
            .firstOrNull { it.hashCode() != myUserId }?.hashCode()
    }

    val loading = orders == null || folders == null || apps.isEmpty()

    // The arrange list mirrors the drawer's main list for a profile: hidden
    // apps and, while "apps in folders" is on, folder members are not part
    // of it, exactly like in LawnchairAlphabeticalAppsList. Saved ranks come
    // first, everything else follows alphabetically.
    fun effectiveApps(userHandle: Int): List<App> {
        val folderKeys = if (folderAppsOn) {
            folders.orEmpty()
                .filter { it.userHandle == userHandle }
                .flatMap { it.itemComponentKeys }
                .toSet()
        } else {
            emptySet()
        }
        val visible = apps.filter { app ->
            app.key.user.hashCode() == userHandle &&
                app.key.toString() !in hiddenApps &&
                app.key.toString() !in folderKeys
        }
        val rankByKey = orders.orEmpty()
            .filter { it.userHandle == userHandle }
            .associate { it.componentKey to it.rank }
        val (ranked, unranked) = visible.partition { it.key.toString() in rankByKey }
        return ranked.sortedBy { rankByKey[it.key.toString()] } + unranked
    }

    LoadingScreen(
        isLoading = loading,
        modifier = modifier.fillMaxWidth(),
    ) {
        PreferenceLayout(
            label = stringResource(id = R.string.arrange_apps_label),
            backArrowVisible = true,
        ) {
            AppProfileOrderSection(
                heading = stringResource(R.string.folder_profile_personal),
                apps = effectiveApps(myUserId),
                onOrderChange = { newList ->
                    orderViewModel.saveOrder(myUserId, newList.map { it.key.toString() })
                },
            )
            if (workUserId != null) {
                AppProfileOrderSection(
                    heading = stringResource(R.string.folder_profile_work),
                    apps = effectiveApps(workUserId),
                    onOrderChange = { newList ->
                        orderViewModel.saveOrder(workUserId, newList.map { it.key.toString() })
                    },
                )
            }
        }
    }
}

@Composable
private fun AppProfileOrderSection(
    heading: String,
    apps: List<App>,
    onOrderChange: (List<App>) -> Unit,
) {
    val alphabetical = remember(apps) {
        apps.sortedBy { it.label.lowercase(Locale.getDefault()) }
    }
    ReorderablePreferenceGroup(
        label = heading,
        items = apps,
        defaultList = alphabetical,
        onOrderChange = onOrderChange,
    ) { app, _, isDragging ->
        val interactionSource = remember { MutableInteractionSource() }
        AppItem(
            app = app,
            onClick = {},
            // Layzee: the drag handle sits on the right end of the row,
            // and turns the accent colour while the item is being dragged.
            endWidget = {
                ReorderableDragHandle(
                    interactionSource = interactionSource,
                    scope = this,
                    isDragging = isDragging,
                )
            },
        )
    }
}
