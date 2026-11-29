package app.lawnchair.allapps

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import app.lawnchair.data.folder.FolderEntry
import app.lawnchair.data.folder.model.FolderViewModel
import app.lawnchair.data.order.DrawerOrderEntry
import app.lawnchair.data.order.model.DrawerOrderViewModel
import app.lawnchair.launcher
import app.lawnchair.preferences.PreferenceManager
import app.lawnchair.preferences2.PreferenceManager2
import app.lawnchair.util.categorizeAppsWithSystemAndGoogle
import app.lawnchair.util.observeOnce
import com.android.launcher3.InvariantDeviceProfile.OnIDPChangeListener
import com.android.launcher3.allapps.AllAppsStore
import com.android.launcher3.allapps.AlphabeticalAppsList
import com.android.launcher3.allapps.BaseAllAppsAdapter.AdapterItem
import com.android.launcher3.allapps.PrivateProfileManager
import com.android.launcher3.allapps.WorkProfileManager
import com.android.launcher3.model.data.AppInfo
import com.android.launcher3.model.data.FolderInfo
import com.android.launcher3.model.data.ItemInfo
import com.android.launcher3.util.ComponentKey
import com.android.launcher3.views.ActivityContext
import com.patrykmichalik.opto.core.onEach
import java.util.function.Predicate

@Suppress("SYNTHETIC_PROPERTY_WITHOUT_JAVA_ORIGIN")
class LawnchairAlphabeticalAppsList<T>(
    private val context: T,
    private val appsStore: AllAppsStore<T>,
    workProfileManager: WorkProfileManager?,
    privateProfileManager: PrivateProfileManager?,
) : AlphabeticalAppsList<T>(context, appsStore, workProfileManager, privateProfileManager),
    OnIDPChangeListener,
    DefaultLifecycleObserver
    where T : Context, T : ActivityContext {

    private var hiddenApps: Set<String> = setOf()
    private val prefs2 = PreferenceManager2.getInstance(context)
    private val prefs = PreferenceManager.getInstance(context)

    private val viewModel = FolderViewModel(
        (context as? ComponentActivity)?.application ?: context.launcher.application,
    )
    private val folderList = mutableListOf<FolderEntry>()
    private val filteredList = mutableListOf<AppInfo>()

    private val orderViewModel = DrawerOrderViewModel(
        (context as? ComponentActivity)?.application ?: context.launcher.application,
    )
    private val orderList = mutableListOf<DrawerOrderEntry>()

    init {
        context.launcher.deviceProfile.inv.addOnChangeListener(this)
        (context as? LifecycleOwner)?.lifecycle?.addObserver(this)
        try {
            prefs2.hiddenApps.onEach(launchIn = context.launcher.lifecycleScope) {
                hiddenApps = it
                onAppsUpdated()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to initialize hidden apps", t)
        }
        observeFolders()
        observeOrders()
    }

    override fun onDestroy(owner: LifecycleOwner) {
        context.launcher.deviceProfile.inv.removeOnChangeListener(this)
    }

    private fun observeFolders() {
        viewModel.folders.observeOnce(context as LifecycleOwner) { folders ->
            if (folders != null) {
                folderList.clear()
                folderList.addAll(folders)
                updateAdapterItems()
            }
        }
    }

    private fun observeOrders() {
        orderViewModel.orders.observeOnce(context as LifecycleOwner) { orders ->
            if (orders != null) {
                orderList.clear()
                orderList.addAll(orders)
                updateAdapterItems()
            }
        }
    }

    override fun updateItemFilter(itemFilter: Predicate<ItemInfo>?) {
        mItemFilter = Predicate { info ->
            require(info is AppInfo) { "`info` must be an instance of `AppInfo`." }
            val componentKey = info.toComponentKey().toString()
            (itemFilter?.test(info) != false) && !hiddenApps.contains(componentKey)
        }
        onAppsUpdated()
    }

    override fun addAppsWithSections(appList: List<AppInfo?>?, startPosition: Int): Int {
        if (appList.isNullOrEmpty()) return startPosition
        val drawerListDefault = prefs.drawerList.get()
        filteredList.clear()
        var position = startPosition

        if (!drawerListDefault) {
            // Auto-categorised folders stay a main-profile feature: work and
            // private profile lists keep the plain upstream layout.
            if (isWorkOrPrivateSpace(appList)) return super.addAppsWithSections(appList, position)
            val validApps = appList.mapNotNull { it }
            val finalCategorizedApps = categorizeAppsWithSystemAndGoogle(validApps, context)

            finalCategorizedApps.forEach { (category, apps) ->
                if (apps.size == 1) {
                    mAdapterItems.add(AdapterItem.asApp(apps.first()))
                } else {
                    val folderInfo = FolderInfo().apply {
                        title = category
                        apps.forEach { add(it) }
                    }
                    mAdapterItems.add(AdapterItem.asFolder(folderInfo))
                }
                position++
            }
        } else {
            // Per-profile drawer folders: a list only merges folders owned by
            // its own profile, and a folder only resolves apps of that same
            // profile, so nothing leaks across profiles. (Upstream hid drawer
            // folders on work/private profiles entirely after bugs #5234 and
            // #5963, which the profile-blind shared folder list caused.)
            val listUserId = appList.firstNotNullOfOrNull { it?.user }?.hashCode() ?: 0
            folderList.filter { it.userHandle == listUserId }.forEach { folderEntry ->
                val resolvedApps = folderEntry.itemComponentKeys.mapNotNull { keyString ->
                    val componentKey = ComponentKey.fromString(keyString) ?: return@mapNotNull null
                    (appsStore.getApp(componentKey) as? AppInfo)
                        ?.takeIf { it.user.hashCode() == listUserId }
                }

                if (resolvedApps.size > 1) {
                    val folderInfo = FolderInfo().apply {
                        id = folderEntry.id
                        title = folderEntry.title
                        resolvedApps.forEach { add(it) }
                    }
                    mAdapterItems.add(AdapterItem.asFolder(folderInfo))
                    position++

                    if (prefs.folderApps.get()) {
                        filteredList.addAll(resolvedApps)
                    }
                }
            }
            val remainingApps = appList.filterNot { app -> filteredList.contains(app) && prefs.folderApps.get() }
            position = if (prefs2.isDrawerCustomOrder) {
                addAppsInCustomOrder(remainingApps, listUserId, position)
            } else {
                super.addAppsWithSections(remainingApps, position)
            }
        }

        return position
    }

    // Custom drawer order: apps with a saved rank for this profile come
    // first in saved order, apps without one (new installs) follow in the
    // alphabetical order they arrived in. Items are added without section
    // headers; letter sections only make sense in alphabetical order.
    private fun addAppsInCustomOrder(
        remainingApps: List<AppInfo?>,
        listUserId: Int,
        startPosition: Int,
    ): Int {
        var position = startPosition
        val apps = remainingApps.filterNotNull()
        val byKey = apps.associateBy { it.toComponentKey().toString() }
        val orderedApps = orderList
            .filter { it.userHandle == listUserId }
            .sortedBy { it.rank }
            .mapNotNull { byKey[it.componentKey] }
        val orderedSet = orderedApps.toSet()
        (orderedApps + apps.filter { it !in orderedSet }).forEach { app ->
            mAdapterItems.add(AdapterItem.asApp(app))
            position++
        }
        return position
    }

    override fun onIdpChanged(modelPropertiesChanged: Boolean) {
        onAppsUpdated()
    }
}
