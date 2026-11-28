package app.lawnchair.data.folder

import androidx.compose.runtime.Immutable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "Folders")
data class FolderInfoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val hide: Boolean = false,
    val rank: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    // User id (UserHandle.hashCode()) of the profile this folder belongs to.
    // 0 = main (personal) profile. Added in DB v4 so drawer folders can exist
    // per profile instead of leaking across profiles.
    @ColumnInfo(defaultValue = "0")
    val userHandle: Int = 0,
)

@Entity(
    tableName = "FolderItems",
    foreignKeys = [
        ForeignKey(
            entity = FolderInfoEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE,
            onUpdate = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["folderId"])],
)
data class FolderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val folderId: Int,
    val rank: Int = 0,
    @ColumnInfo(name = "item_info") val componentKey: String?,
    val timestamp: Long = System.currentTimeMillis(),
)

@Immutable
data class FolderEntry(
    val id: Int,
    val title: String,
    val hide: Boolean = false,
    val rank: Int = 0,
    val itemComponentKeys: List<String> = emptyList(),
    val userHandle: Int = 0,
)
