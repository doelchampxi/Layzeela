package app.lawnchair.data.order.service

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Transaction
import androidx.sqlite.db.SupportSQLiteQuery
import app.lawnchair.data.order.DrawerOrderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrawerOrderDao {
    @Query("SELECT * FROM DrawerAppOrder ORDER BY userHandle ASC, rank ASC")
    fun getAllOrders(): Flow<List<DrawerOrderEntity>>

    @Query("DELETE FROM DrawerAppOrder WHERE userHandle = :userHandle")
    suspend fun deleteOrderForUser(userHandle: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(items: List<DrawerOrderEntity>)

    // Saving an order always writes the profile's complete key list, so a
    // stale row for an uninstalled app can never survive a save.
    @Transaction
    suspend fun replaceOrder(userHandle: Int, items: List<DrawerOrderEntity>) {
        deleteOrderForUser(userHandle)
        insertOrders(items)
    }

    @RawQuery
    suspend fun checkpoint(supportSQLiteQuery: SupportSQLiteQuery): Int
}
