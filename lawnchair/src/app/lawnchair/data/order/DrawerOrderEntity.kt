package app.lawnchair.data.order

import androidx.compose.runtime.Immutable
import androidx.room.Entity

// One row of the custom app drawer order: the app identified by
// componentKey sits at position rank within its profile's drawer list.
// The userHandle (UserHandle.hashCode(), 0 = personal profile) keeps each
// profile's order separate, mirroring per-profile drawer folders.
@Entity(tableName = "DrawerAppOrder", primaryKeys = ["componentKey", "userHandle"])
data class DrawerOrderEntity(
    val componentKey: String,
    val userHandle: Int,
    val rank: Int,
)

@Immutable
data class DrawerOrderEntry(
    val componentKey: String,
    val userHandle: Int,
    val rank: Int,
)
