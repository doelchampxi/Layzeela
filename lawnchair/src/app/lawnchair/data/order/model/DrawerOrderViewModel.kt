package app.lawnchair.data.order.model

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.lawnchair.data.AppDatabase
import app.lawnchair.data.order.DrawerOrderEntity
import app.lawnchair.data.order.DrawerOrderEntry
import app.lawnchair.preferences2.ReloadHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrawerOrderViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val dao = AppDatabase.INSTANCE.get(application).drawerOrderDao()
    private val reloadHelper = ReloadHelper(application)

    val orders: StateFlow<List<DrawerOrderEntry>?> = dao.getAllOrders()
        .map { list ->
            list.map { DrawerOrderEntry(it.componentKey, it.userHandle, it.rank) }
        }
        .distinctUntilChanged()
        .catch { exception ->
            Log.e("DrawerOrderViewModel", "Error in orders flow", exception)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null,
        )

    fun saveOrder(userHandle: Int, componentKeys: List<String>) {
        viewModelScope.launch {
            dao.replaceOrder(
                userHandle,
                componentKeys.mapIndexed { index, componentKey ->
                    DrawerOrderEntity(
                        componentKey = componentKey,
                        userHandle = userHandle,
                        rank = index,
                    )
                },
            )
            reloadHelper.reloadGrid()
        }
    }
}
